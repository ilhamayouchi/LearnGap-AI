import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  preview: {
    port: 5173,
    strictPort: true,
    proxy: {
      "/api": process.env.LEARNGAP_API_URL || "http://127.0.0.1:8080",
    },
  },
});
