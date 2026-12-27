import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

import sonar_report


class SonarReportTest(unittest.TestCase):
    @patch("sonar_report.api")
    def test_paginated_pr_report_escapes_issue_text(self, api):
        issue = dict(component="project:src/Test.java", line=4, rule="java:S1", message="<script>")
        api.side_effect = [
            {"component": {"measures": [{"metric": "alert_status", "value": "OK"}]}},
            {"paging": {"total": 2}, "issues": [issue]},
            {"paging": {"total": 2}, "issues": [dict(issue, message="Second")]},
        ]
        with tempfile.TemporaryDirectory() as directory:
            output = Path(directory) / "reports/index.html"
            sonar_report.export("project", {"pullRequest": "753"}, output)
            html = output.read_text(encoding="utf-8")
        self.assertIn("Quality gate <b>OK", html)
        self.assertIn("src/Test.java:4", html)
        self.assertIn("&lt;script&gt;", html)
        self.assertIn("Second", html)
        self.assertEqual(api.call_args.kwargs["p"], 2)
        for call in api.call_args_list:
            self.assertEqual(call.kwargs["pullRequest"], "753")

    @patch("sonar_report.time.sleep")
    @patch("sonar_report.api")
    def test_waits_for_exact_scan_and_rejects_failure(self, api, sleep):
        api.side_effect = [{"task": {"status": state}} for state in ("PENDING", "SUCCESS", "FAILED")]
        with tempfile.TemporaryDirectory() as directory:
            path = Path(directory) / "report-task.txt"
            path.write_text("projectKey=project\nceTaskId=task42\ndashboardUrl=https://sonarcloud.io/dashboard?id=project&branch=a%2Fb\n")
            self.assertEqual(sonar_report.wait_for_scan(path, "project"), {"branch": "a/b"})
            sleep.assert_called_once()
            api.assert_called_with("ce/task", id="task42")
            with self.assertRaisesRegex(ValueError, "FAILED"):
                sonar_report.wait_for_scan(path, "project")
