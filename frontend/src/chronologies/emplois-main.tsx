import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { EmploisDuTempsApp } from "./EmploisDuTempsApp";
import { NavigationModules } from "./NavigationModules";
import "../styles.css";
import "./chronologies.css";
import "../modules.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <NavigationModules courant="emplois" />
    <EmploisDuTempsApp />
  </StrictMode>
);
