import { ClientApi } from '../http/ClientApi';
import type { EnqueteVisibleDto } from '../types/enquete';
import type { Analyse as Deduction } from '../Deductions';
import type { Analyse, Declaration } from '../types';

export type Reference = { id: string; nom: string; reference: string };
export type Etat = {
  partieId: string; jour: string; enquete: EnqueteVisibleDto;
  suspects: Reference[]; lieux: Reference[]; horaires: { minutes: number; libelle: string }[];
  temoignages: Declaration[]; contradictions: Analyse;
  reponses: { suspectId: string; instant: number; lieuId: string | null; texte: string; declarationId: string | null }[];
  reseau: { nom: string; liaisons: { lieuA: string; lieuB: string; dureeMinutes: number | null }[] };
  deplacements: { id: number; suspect: string; statut: string; motif: string }[];
  deduction: Deduction | null;
};
export class ClientEnquete extends ClientApi {
  etat(id: string) { return this.requete<Etat>(`/api/v1/enquetes-jeu/${encodeURIComponent(id)}`); }
  creer(seed: number, nombreSuspects: number) { return this.poster<Etat>('/api/v1/enquetes-jeu', { seed, nombreSuspects }); }
  interroger(id: string, suspectId: string, instant: number) {
    return this.poster<Etat>(`/api/v1/enquetes-jeu/${id}/questions`, { suspectId, instant });
  }
  declarer(id: string, suspectConcerneId: string, lieuId: string, instant: string, nature: string) {
    return this.poster(`/api/v1/parties/${id}/temoignages`, { suspectConcerneId, lieuId, instant, nature });
  }
  deplacement(id: string, suspectId: string, lieuDepart: string, heureDepart: string, lieuArrivee: string, heureArrivee: string) {
    return this.poster(`/api/v1/enquetes-jeu/${id}/deplacements`, { suspectId, lieuDepart, heureDepart, lieuArrivee, heureArrivee });
  }
  analyser(id: string) { return this.poster<Deduction>(`/api/v1/enquetes-jeu/${id}/deduction`); }
}
