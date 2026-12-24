import tailwindcss from "@tailwindcss/vite";
import react from "@vitejs/plugin-react";
import path from "path";
import { defineConfig } from "vitest/config";

export default defineConfig({
  plugins: [react(), tailwindcss()],
  resolve: {
    alias: {
      "@": path.resolve(import.meta.dirname, "./src"),
    },
  },
  test: {
    include: ["./src/**/*.test.{ts,tsx}"],
    environment: "jsdom",
    globals: true,
    watch: false,
    setupFiles: "./src/test/setup.ts",
    env: { VITE_BASE_API_URL: "http://api.test/api/v1" },
  },
});
