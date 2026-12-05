import { TestBed } from '@angular/core/testing';
import { HttpErrorResponse, provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideRouter } from '@angular/router';
import { API, AuthService, messageErreur } from './auth.service';
import { Session } from './models';

const SESSION: Session = {
  jeton: 'abc.def.ghi',
  profil: {
    id: 1, email: 'camille@horizon.fr', prenom: 'Camille', nom: 'Martin', telephone: null,
    role: 'AGENT', actif: true, creeLe: '2026-01-01T10:00:00'
  }
};

describe('AuthService', () => {
  let service: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    localStorage.clear();
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting(), provideRouter([])]
    });
    service = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('garde la session après une connexion réussie', () => {
    service.connecter('camille@horizon.fr', 'Agent#2026').subscribe();
    const requete = http.expectOne(`${API}/auth/login`);
    expect(requete.request.method).toBe('POST');
    requete.flush(SESSION);

    expect(service.jeton()).toBe('abc.def.ghi');
    expect(service.profil()?.prenom).toBe('Camille');
    expect(service.aLeRole('AGENT', 'ADMIN')).toBeTrue();
    expect(service.aLeRole('CLIENT')).toBeFalse();
  });

  it('oublie la session', () => {
    service.connecter('camille@horizon.fr', 'Agent#2026').subscribe();
    http.expectOne(`${API}/auth/login`).flush(SESSION);
    service.oublier();
    expect(service.profil()).toBeNull();
    expect(localStorage.getItem('horizon.session')).toBeNull();
  });

  it('rend un message lisible pour une erreur de validation', () => {
    const erreur = new HttpErrorResponse({
      status: 400,
      error: { message: 'Certains champs sont invalides.', champs: { email: 'L\'email n\'est pas valide' } }
    });
    expect(messageErreur(erreur)).toContain('email');
  });

  it('rend un message par défaut quand le serveur ne répond pas', () => {
    expect(messageErreur(new HttpErrorResponse({ status: 0 }))).toContain('n’a pas abouti');
  });
});
