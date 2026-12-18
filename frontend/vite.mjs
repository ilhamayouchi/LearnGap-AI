import { build, preview } from "vite";
import config from "./vite.config.js";

const options = { ...config, configFile: false };

if (process.argv[2] === "build") {
  await build(options);
} else {
  const watcher = await build({ ...options, build: { watch: {} } });
  await new Promise((resolve, reject) => {
    watcher.on("event", ({ code, error }) => {
      if (code === "END") resolve();
      if (code === "ERROR") reject(error);
    });
  });
  const server = await preview(options);
  server.printUrls();
}
