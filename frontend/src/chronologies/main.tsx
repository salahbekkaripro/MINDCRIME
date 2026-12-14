import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { DeplacementsApp } from "./DeplacementsApp";
import { NavigationModules } from "./NavigationModules";
import "../styles.css";
import "./chronologies.css";
import "../modules.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <NavigationModules courant="deplacements" />
    <DeplacementsApp />
  </StrictMode>
);
