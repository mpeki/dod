"""Export SonarCloud results as a self-contained HTML file using Python 3."""
import argparse
import json
import os
import time
from html import escape
from pathlib import Path
from urllib.parse import parse_qs, urlencode, urlsplit
from urllib.request import Request, urlopen

HOST = "https://sonarcloud.io"
METRICS = {"alert_status": "Quality gate", "coverage": "Coverage (%)",
           "duplicated_lines_density": "Duplication (%)", "bugs": "Bugs",
           "vulnerabilities": "Vulnerabilities", "code_smells": "Code smells"}


def api(endpoint, **params):
    request = Request(f"{HOST}/api/{endpoint}?{urlencode(params)}")
    if os.getenv("SONAR_TOKEN"):
        request.add_header("Authorization", "Bearer " + os.environ["SONAR_TOKEN"])
    with urlopen(request, timeout=30) as response:
        return json.load(response)


def wait_for_scan(path, project):
    metadata = dict(line.split("=", 1) for line in path.read_text().splitlines() if "=" in line)
    if metadata["projectKey"] != project:
        raise ValueError("Unexpected project in scanner metadata")
    deadline = time.monotonic() + 600
    while time.monotonic() < deadline:
        status = api("ce/task", id=metadata["ceTaskId"])["task"]["status"]
        if status == "SUCCESS":
            query = parse_qs(urlsplit(metadata["dashboardUrl"]).query)
            return {k: query[k][0] for k in ("branch", "pullRequest") if k in query}
        if status not in ("PENDING", "IN_PROGRESS"):
            raise ValueError(f"SonarCloud processing ended with {status}")
        time.sleep(3)
    raise TimeoutError("SonarCloud still processing after 10 minutes")


def export(project, scope, output):
    component = api("measures/component", component=project,
                    metricKeys=",".join(METRICS), **scope)["component"]
    values = {m["metric"]: m.get("value", "—") for m in component["measures"]}
    rows = []
    page = 1
    while True:
        result = api("issues/search", componentKeys=project, resolved="false", ps=500, p=page, **scope)
        total = result["paging"]["total"]
        for issue in result["issues"]:
            location = issue["component"].split(":", 1)[-1]
            if "line" in issue:
                location += f':{issue["line"]}'
            cells = (issue.get("severity", "—"), issue["rule"], location, issue["message"])
            rows.append("<tr>" + "".join(f"<td>{escape(v)}</td>" for v in cells) + "</tr>")
        if len(rows) >= min(total, 10000):
            break
        if not result["issues"]:
            raise ValueError("Incomplete SonarCloud issue listing")
        page += 1

    label = project + " · " + (urlencode(scope) if scope else "main branch")
    summary = "".join(f"<li>{name} <b>{escape(values.get(key, '—'))}</b></li>"
                      for key, name in METRICS.items())
    html = f"""<!doctype html><html lang="en"><meta charset="utf-8">
<title>SonarCloud · {escape(label)}</title>
<style>body{{font:16px system-ui;margin:3%;color:#18334a}}ul{{display:flex;flex-wrap:wrap;
gap:1em;list-style:none;padding:0}}li,th{{background:#e8f2f7}}table{{border-collapse:collapse}}
td,th,li{{text-align:left;padding:.6em;overflow-wrap:anywhere}}tr{{border-bottom:1px solid #ccc}}</style>
<h1>SonarCloud · {escape(label)}</h1><p>Exported {time.strftime('%Y-%m-%d %H:%M %Z')}</p>
<ul>{summary}</ul><h2>Open issues ({len(rows)} of {total})</h2>
<table><thead><tr><th>Severity</th><th>Rule</th><th>Location</th><th>Message</th></tr></thead>
<tbody>{''.join(rows)}</tbody></table></html>"""
    output.parent.mkdir(parents=True, exist_ok=True)
    output.write_text(html, encoding="utf-8")
    print("SonarCloud report:", output.resolve().as_uri())


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("project")
    parser.add_argument("output", type=Path)
    parser.add_argument("--task", type=Path)
    target = parser.add_mutually_exclusive_group()
    target.add_argument("--branch")
    target.add_argument("--pr")
    args = parser.parse_args()
    scope = {"branch": args.branch} if args.branch else {"pullRequest": args.pr} if args.pr else {}
    try:
        if args.task:
            scope = wait_for_scan(args.task, args.project) or scope
        export(args.project, scope, args.output)
    except (OSError, ValueError, KeyError) as error:
        parser.exit(1, f"SonarCloud export failed: {error}. Check connectivity, SONAR_TOKEN and project access.\n")
