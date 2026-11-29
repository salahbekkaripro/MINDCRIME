import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { App } from "./App";
import { Interrogatoire } from "./components/Interrogatoire";
import "./styles.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <App />
    <Interrogatoire />
  </StrictMode>
);