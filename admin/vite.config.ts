/// <reference types="vitest" />

import react from "@vitejs/plugin-react";
import path from "path";
import { defineConfig } from "vite";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  test: {
    reporters: ["default", "html"],
    watch: false,
    include: ["./src/**/*.test.ts", "./src/**/*.test.tsx"],
    environment: "jsdom",
    globals: true,
    setupFiles: "./src/test/setup.ts",
    coverage: {
      provider: "v8",
      exclude: ["src/components/ui/**"],
      include: [
        "src/components/**",
        "src/api/**",
        "src/helpers/**",
        "src/hooks/**",
        "src/pages/**",
      ],
      lines: 80,
      functions: 80,
      branches: 80,
      statements: 80,
    },
  },
});
