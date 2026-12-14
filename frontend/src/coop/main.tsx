import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { CoopApp } from "./CoopApp";
import { NavigationModules } from "../chronologies/NavigationModules";
import "../styles.css";
import "../chronologies/chronologies.css";
import "../modules.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <NavigationModules courant="coop" />
    <CoopApp />
  </StrictMode>
);
