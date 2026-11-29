import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  build: {
    rollupOptions: {
      // Une page par parcours : D1 (index.html) et D3 (chronologies.html)
      input: {
        main: "index.html",
        chronologies: "chronologies.html"
      }
    }
  },
  server: {
    port: 5173
  }
});
