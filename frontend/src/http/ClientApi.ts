import type { Session } from '../types/session';

/** Le statut reste disponible pour gérer une révision obsolète, sans changer les messages existants. */
export class ErreurApi extends Error {
  constructor(message: string, public readonly statut: number) { super(message); }
}

/** Transport commun aux parcours ; ne dépend d'aucun calcul D1 ou D2. */
export class ClientApi {
  private jetonCsrf = '';
  constructor(private authorization: string) {}

  protected async requete<T>(url: string, options: RequestInit = {}): Promise<T> {
    const reponse = await fetch(url, {
      ...options, credentials: 'same-origin', cache: 'no-store',
      headers: { Authorization: this.authorization, ...options.headers },
    });
    let corps;
    try { corps = await reponse.json(); }
    catch { throw new ErreurApi('La réponse du serveur est illisible. Actualisez le dossier puis réessayez.', reponse.status); }
    if (!reponse.ok) throw new ErreurApi(reponse.status === 401
      ? 'Identifiant ou mot de passe incorrect.'
      : corps.detail ?? corps.title ?? 'Le service est momentanément indisponible.', reponse.status);
    return corps as T;
  }

  async session(): Promise<Session> {
    const session = await this.requete<Session>('/api/v1/session');
    this.jetonCsrf = session.csrfToken;
    return session;
  }

  protected poster<T>(url: string, corps?: unknown): Promise<T> {
    if (!this.jetonCsrf) throw new Error('Ouvrez une session avant d’enregistrer des données.');
    return this.requete<T>(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-XSRF-TOKEN': this.jetonCsrf },
      body: corps === undefined ? undefined : JSON.stringify(corps),
    });
  }
}
