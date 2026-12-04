import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API } from './auth.service';
import {
  Bien, Contrat, Dashboard, DossierClient, LigneJournal, NotificationAgence, Offre, Page, Profil, Visite
} from './models';

export function versParams(valeurs: Record<string, string | number | boolean | null | undefined>): HttpParams {
  let params = new HttpParams();
  for (const [cle, valeur] of Object.entries(valeurs)) {
    if (valeur !== undefined && valeur !== null && valeur !== '') {
      params = params.set(cle, String(valeur));
    }
  }
  return params;
}

@Injectable({ providedIn: 'root' })
export class BienService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | null | undefined>): Observable<Page<Bien>> {
    return this.http.get<Page<Bien>>(`${API}/biens`, { params: versParams(filtres) });
  }

  villes(): Observable<string[]> {
    return this.http.get<string[]>(`${API}/biens/villes`);
  }

  lire(id: number): Observable<Bien> {
    return this.http.get<Bien>(`${API}/biens/${id}`);
  }

  creer(corps: unknown): Observable<Bien> {
    return this.http.post<Bien>(`${API}/biens`, corps);
  }

  modifier(id: number, corps: unknown): Observable<Bien> {
    return this.http.put<Bien>(`${API}/biens/${id}`, corps);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/biens/${id}`);
  }

  publier(id: number): Observable<Bien> {
    return this.http.post<Bien>(`${API}/biens/${id}/publier`, {});
  }

  retirer(id: number): Observable<Bien> {
    return this.http.post<Bien>(`${API}/biens/${id}/retirer`, {});
  }
}

@Injectable({ providedIn: 'root' })
export class ClientService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | null | undefined>): Observable<Page<DossierClient>> {
    return this.http.get<Page<DossierClient>>(`${API}/clients`, { params: versParams(filtres) });
  }

  creer(corps: unknown): Observable<DossierClient> {
    return this.http.post<DossierClient>(`${API}/clients`, corps);
  }

  modifier(id: number, corps: unknown): Observable<DossierClient> {
    return this.http.put<DossierClient>(`${API}/clients/${id}`, corps);
  }

  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${API}/clients/${id}`);
  }
}

@Injectable({ providedIn: 'root' })
export class VisiteService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | null | undefined>): Observable<Page<Visite>> {
    return this.http.get<Page<Visite>>(`${API}/visites`, { params: versParams(filtres) });
  }

  creer(corps: unknown): Observable<Visite> {
    return this.http.post<Visite>(`${API}/visites`, corps);
  }

  confirmer(id: number): Observable<Visite> {
    return this.http.post<Visite>(`${API}/visites/${id}/confirmer`, {});
  }

  realiser(id: number, compteRendu: string): Observable<Visite> {
    return this.http.post<Visite>(`${API}/visites/${id}/realiser`, { compteRendu });
  }

  absence(id: number, motif: string): Observable<Visite> {
    return this.http.post<Visite>(`${API}/visites/${id}/absence`, { motif });
  }

  annuler(id: number, motif: string): Observable<Visite> {
    return this.http.post<Visite>(`${API}/visites/${id}/annuler`, { motif });
  }
}

@Injectable({ providedIn: 'root' })
export class OffreService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | null | undefined>): Observable<Page<Offre>> {
    return this.http.get<Page<Offre>>(`${API}/offres`, { params: versParams(filtres) });
  }

  creer(corps: unknown): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres`, corps);
  }

  etudier(id: number): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/etudier`, {});
  }

  contre(id: number, montant: number): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/contre-proposition`, { montant });
  }

  accepter(id: number): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/accepter`, {});
  }

  accepterContre(id: number): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/accepter-contre`, {});
  }

  refuser(id: number, motif: string): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/refuser`, { motif });
  }

  retirer(id: number, motif: string): Observable<Offre> {
    return this.http.post<Offre>(`${API}/offres/${id}/retirer`, { motif });
  }
}

@Injectable({ providedIn: 'root' })
export class ContratService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | null | undefined>): Observable<Page<Contrat>> {
    return this.http.get<Page<Contrat>>(`${API}/contrats`, { params: versParams(filtres) });
  }

  signature(id: number): Observable<Contrat> {
    return this.http.post<Contrat>(`${API}/contrats/${id}/signature`, {});
  }

  signer(id: number): Observable<Contrat> {
    return this.http.post<Contrat>(`${API}/contrats/${id}/signer`, {});
  }

  annuler(id: number, motif: string): Observable<Contrat> {
    return this.http.post<Contrat>(`${API}/contrats/${id}/annuler`, { motif });
  }
}

@Injectable({ providedIn: 'root' })
export class UtilisateurService {
  constructor(private readonly http: HttpClient) {}

  lister(filtres: Record<string, string | number | boolean | null | undefined>): Observable<Page<Profil>> {
    return this.http.get<Page<Profil>>(`${API}/utilisateurs`, { params: versParams(filtres) });
  }

  creer(corps: unknown): Observable<Profil> {
    return this.http.post<Profil>(`${API}/utilisateurs`, corps);
  }

  modifier(id: number, corps: unknown): Observable<Profil> {
    return this.http.put<Profil>(`${API}/utilisateurs/${id}`, corps);
  }

  actif(id: number, actif: boolean): Observable<Profil> {
    return this.http.patch<Profil>(`${API}/utilisateurs/${id}/actif`, { actif });
  }
}

@Injectable({ providedIn: 'root' })
export class DiversService {
  constructor(private readonly http: HttpClient) {}

  dashboard(): Observable<Dashboard> {
    return this.http.get<Dashboard>(`${API}/dashboard`);
  }

  notifications(page = 0): Observable<Page<NotificationAgence>> {
    return this.http.get<Page<NotificationAgence>>(`${API}/notifications`, { params: versParams({ page, taille: 12 }) });
  }

  compteur(): Observable<{ nonLues: number }> {
    return this.http.get<{ nonLues: number }>(`${API}/notifications/compteur`);
  }

  lireNotification(id: number): Observable<NotificationAgence> {
    return this.http.patch<NotificationAgence>(`${API}/notifications/${id}/lue`, {});
  }

  toutLire(): Observable<void> {
    return this.http.post<void>(`${API}/notifications/tout-lire`, {});
  }

  journal(q: string, page: number): Observable<Page<LigneJournal>> {
    return this.http.get<Page<LigneJournal>>(`${API}/journal`, { params: versParams({ q, page, taille: 15 }) });
  }
}
