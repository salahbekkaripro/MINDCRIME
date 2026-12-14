import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  build: {
    rollupOptions: {
      input: {
        jeu: 'index.html',
        temoignages: 'temoignages.html',
        generation: 'generation.html',
        chronologies: 'chronologies.html',
        emploisDuTemps: 'emplois-du-temps.html',
        enqueteADeux: 'enquete-a-deux.html',
        deductions: 'deductions.html',
        alibi: 'alibi.html',
      },
    },
  },
  server: { port: 5173, proxy: { '/api': 'http://127.0.0.1:8080' } },
});
