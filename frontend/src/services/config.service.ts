import axios, { AxiosResponse } from "axios";
import { template, templateSettings } from "lodash";

export interface UIOptions {
  contextPath: string;
  gameApiUri: string;
  authRedirectUri: string;
  authority: string;
}

export let config: UIOptions = {
  contextPath: "",
  gameApiUri: "",
  authRedirectUri: "",
  authority: ""
};

/**
 * Will register configurable env variables and make them available by importing the config object from this file
 * From here variables can be requested as config.variableName
 *
 * In production:
 *    Will fetch variables from public/env/environment.json
 *    The json should be compliant with the UIOptions interface definition above
 *
 * In development:
 *    Will read from .env.development file and attach the associated variables
 *
 * NB: register() is asynchronous, and will have to be
 * awaited before mounting the root component to the DOM
 */
export const registerConfig = async (developmentConfig?: UIOptions): Promise<void> => {
  console.log("Registering configuration...")
  if (developmentConfig) {
    config = developmentConfig;
  } else {
    const url = new URL("env/environment.json", document.baseURI);
    console.log(`Reading production configuration from ${url} ...`);
    const optionsJson: AxiosResponse = await axios.get(url.href);
    config = await interpolate(optionsJson);
    console.log("Production configuration loaded.");
  }
  console.log(`Application configuration: ${JSON.stringify(config)}`);
};

async function interpolate(optionsJson: AxiosResponse): Promise<UIOptions> {
  const data = optionsJson.data;
  let optionsInterpolated;

  templateSettings.interpolate = /\${([\s\S]+?)}/g;
  try {
    const compiled = template(JSON.stringify(data));

    optionsInterpolated = JSON.parse(compiled(data));
  } catch (error) {
    console.error("Interpolation of environment.json file failed, check file syntax. " + error);
  }

  return optionsInterpolated;
}
