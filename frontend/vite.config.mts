import react from "@vitejs/plugin-react";
import { defineConfig, loadEnv } from "vite";

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), "PUBLIC_URL");
  const base = (env.PUBLIC_URL || "/").replace(/\/+$/, "") + "/";

  return {
    base,
    envPrefix: "REACT_APP_",
    plugins: [react()],
    server: { port: 3000, strictPort: true, host: "0.0.0.0", allowedHosts: ["ui"] },
    build: { outDir: "build" },
  };
});
