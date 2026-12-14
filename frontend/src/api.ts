import type { Session, Referentiel, Liste, Analyse, Nature } from './types';
import { ClientApi } from './http/ClientApi';
import type { DeclarationContrainte, InstantaneContraintes, NoyauMinimal } from './d2b/types';

export class DossierApi extends ClientApi {
  contraintes(id: string) { return this.requete<InstantaneContraintes>(`/api/v1/parties/${id}/contraintes`); }
  presenceParmi(session: Session, corps: { suspectConcerneId: string; instant: string; lieuIds: string[] }) {
    return this.poster<DeclarationContrainte>(`/api/v1/parties/${session.partieId}/presences-parmi`, corps);
  }
  expliquer(session: Session, revisionAttendue: string) {
    return this.poster<NoyauMinimal>(`/api/v1/parties/${session.partieId}/explications/noyau-minimal`, { revisionAttendue });
  }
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
