import { Injectable, computed, signal } from '@angular/core';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { Observable, tap } from 'rxjs';
import { ErreurApi, Profil, Session } from './models';

const CLE = 'horizon.session';
export const API = 'http://localhost:8080/api';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly session = signal<Session | null>(this.lire());
  readonly profil = computed(() => this.session()?.profil ?? null);
  readonly jeton = computed(() => this.session()?.jeton ?? null);

  constructor(private readonly http: HttpClient, private readonly router: Router) {}

  connecter(email: string, motDePasse: string): Observable<Session> {
    return this.http.post<Session>(`${API}/auth/login`, { email, motDePasse }).pipe(
      tap((session) => {
        localStorage.setItem(CLE, JSON.stringify(session));
        this.session.set(session);
      })
    );
  }

  deconnecter(): void {
    const jeton = this.jeton();
    this.oublier();
    if (jeton) {
      this.http.post(`${API}/auth/logout`, {}, { headers: { Authorization: `Bearer ${jeton}` } }).subscribe({ error: () => undefined });
    }
    void this.router.navigate(['/connexion']);
  }

  oublier(): void {
    localStorage.removeItem(CLE);
    this.session.set(null);
  }

  aLeRole(...roles: string[]): boolean {
    const role = this.profil()?.role;
    return !!role && roles.includes(role);
  }

  private lire(): Session | null {
    const brut = localStorage.getItem(CLE);
    if (!brut) {
      return null;
    }
    try {
      return JSON.parse(brut) as Session;
    } catch {
      return null;
    }
  }
}

export function messageErreur(err: HttpErrorResponse): string {
  const corps = err.error as ErreurApi | null;
  if (corps?.champs && Object.keys(corps.champs).length) {
    return Object.values(corps.champs).join(' ');
  }
  return corps?.message || 'La requête n’a pas abouti.';
}

export type { Profil };
