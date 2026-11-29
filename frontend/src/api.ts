import type { Session, Referentiel, Liste, Analyse, Nature } from './types';
import { ClientApi } from './http/ClientApi';

export class DossierApi extends ClientApi {
  referentiel(id: string) { return this.requete<Referentiel>(`/api/v1/parties/${id}/referentiel`); }
  async etat(id: string) {
    for (let tentative = 0; tentative < 3; tentative++) {
      const [liste, analyse] = await Promise.all([
        this.requete<Liste>(`/api/v1/parties/${id}/temoignages`),
        this.requete<Analyse>(`/api/v1/parties/${id}/contradictions`),
      ]);
      if (liste.revision === analyse.revision) return { liste, analyse };
    }
    throw new Error('Le dossier a changé pendant la lecture. Actualisez pour consulter sa dernière version.');
  }
  soumettre(session: Session, corps: { suspectConcerneId: string; lieuId: string; instant: string; nature: Nature }) {
    return this.requete(`/api/v1/parties/${session.partieId}/temoignages`, {
      method: 'POST', headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': session.csrfToken },
      body: JSON.stringify(corps),
    });
  }
}
