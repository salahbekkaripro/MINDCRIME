import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { EnqueteApp } from './enquete/EnqueteApp';
import './styles.css';
import './enquete/jeu.css';

createRoot(document.getElementById('root')!).render(<StrictMode><EnqueteApp/></StrictMode>);
