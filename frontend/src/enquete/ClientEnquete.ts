import type { EtapeEmploiDuTempsDto, VerificationEmploiDuTempsDto } from '../chronologies/types';
import { ClientApi } from '../http/ClientApi';
import type { EnqueteVisibleDto } from '../types/enquete';
import type { Analyse as Deduction } from '../Deductions';
import type { Analyse, Declaration } from '../types';
import type { NoyauMinimal } from '../d2b/types';

export type Reference = { id: string; nom: string; reference: string };
export type Etat = {
  partieId: string; jour: string; enquete: EnqueteVisibleDto;
  suspects: Reference[]; lieux: Reference[]; horaires: { minutes: number; libelle: string }[];
  temoignages: Declaration[]; contradictions: Analyse;
  reponses: { suspectId: string; instant: number; lieuId: string | null; texte: string; declarationId: string | null }[];
  reseau: { nom: string; liaisons: { lieuA: string; lieuB: string; dureeMinutes: number | null }[] };
  emploisDuTemps: VerificationEmploiDuTempsDto[];
  deplacements: { id: number; suspect: string; statut: string; motif: string }[];
  deduction: Deduction | null;
  mode: 'ENQUETE'|'ALIBI'; difficulte: string; budgetIndicesMax: number; scoreDifficulte: number; budgetRestant:number;
  contraintes: {revision:string;declarations:{id:string;suspectConcerneId:string;lieuIds:string[];instant:string;nature:string}[]};
  pieces:{id:string;titre:string;revelee:boolean}[];
  examens:{suspect:string;instant:number;lieu:string;declaration:string}[];
  conseil:Conseil|null;
  alibi:{statut:string;questionsRestantes:number;questionInstant:number|null;questionLibelle:string|null;verdict:string|null;reponses:{instant:number;lieuId:string}[]}|null;
  scenarioAlibi:{suspectNom:string;lieuCrime:string;instantCrimeLibelle:string;emploiDuTemps:{instant:number;instantLibelle:string;lieuId:string}[]}|null;
};
export type Conseil = {revision:string;statut:string;recommande:string|null;explication:string;methode:string;
  scores:{id:string;suspect:string;instant:number;gainBits:number;probabilites:Record<string,number>}[]};
const base='/api/v1/enquetes-jeu-r3';
export class ClientEnquete extends ClientApi {
  private async adapter(resultat:Promise<Etat & {dossier:Etat}>) { const r=await resultat;return {...r.dossier,...r}; }
  etat(id: string) { return this.adapter(this.requete<Etat & {dossier:Etat}>(`${base}/${encodeURIComponent(id)}`)); }
  creer(seed:number,nombreSuspects:number,difficulte='MOYEN',budgetIndicesMax?:number,mode='ENQUETE') { return this.adapter(this.poster<Etat & {dossier:Etat}>(base,{generation:{seed,nombreSuspects,difficulte,budgetIndicesMax},mode})); }
  interroger(id: string, suspectId: string, instant: number) {
    return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/questions`, { suspectId, instant }));
  }
  declarer(id: string, suspectConcerneId: string, lieuId: string, instant: string, nature: string) {
    return this.poster(`/api/v1/parties/${id}/temoignages`, { suspectConcerneId, lieuId, instant, nature });
  }
  deplacement(id: string, suspectId: string, lieuDepart: string, heureDepart: string, lieuArrivee: string, heureArrivee: string) {
    return this.poster(`${base}/${id}/deplacements`, { suspectId, lieuDepart, heureDepart, lieuArrivee, heureArrivee });
  }
  verifierHoraires(id: string, suspectId: string, etapes: EtapeEmploiDuTempsDto[]) {
    return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/emplois-du-temps`, { suspectId, etapes }));
  }
  analyser(id:string) {return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/deduction`));}
  recommander(id:string) {return this.poster<Conseil>(`${base}/${id}/recommandations`);}
  examiner(id:string,suspectId:string,instant:number) {return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/examens`,{suspectId,instant}));}
  reveler(id:string,piece:string) {return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/pieces/${piece}`));}
  expliquer(id:string,revision:string) {return this.poster<NoyauMinimal>(`${base}/${id}/noyau-minimal`,{revision});}
  repondreAlibi(id:string,lieu:string,questionInstant:number) {return this.adapter(this.poster<Etat & {dossier:Etat}>(`${base}/${id}/alibi/reponses`,{lieu,questionInstant}));}
  accuser(id:string,suspectId:string) {return this.poster<{correct:boolean;message:string}>(`${base}/${id}/accusations`,{suspectId});}
  parmi(id:string,suspectConcerneId:string,lieuIds:string[],instant:string) {return this.poster(`/api/v1/parties/${id}/presences-parmi`,{suspectConcerneId,lieuIds,instant});}
}
