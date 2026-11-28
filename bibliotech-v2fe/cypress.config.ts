import { defineConfig } from "cypress";

export default defineConfig({
  e2e: {
    baseUrl: "http://localhost:4200",
    expose: { apiUrl: "http://localhost:8080/api" },
  },
});
