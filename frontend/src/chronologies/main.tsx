import { StrictMode } from "react";
import { createRoot } from "react-dom/client";
import { DeplacementsApp } from "./DeplacementsApp";
import "../styles.css";
import "./chronologies.css";

createRoot(document.getElementById("root")!).render(
  <StrictMode>
    <DeplacementsApp />
  </StrictMode>
);
