import { Component } from '@angular/core';
import { AuthService } from '../core/auth.service';
import { ROLE, initiales, quand } from '../core/labels';
import { IconeComponent } from '../core/icone.component';

const DROITS: Record<string, string[]> = {
  ADMIN: [
    'Créer, modifier et désactiver les comptes',
    'Consulter et gérer tous les biens, clients, visites, offres et contrats',
    'Consulter le journal d’activité complet',
    'Suivre les performances des agents'
  ],
  AGENT: [
    'Gérer ses propres biens : mandat, publication, retrait',
    'Suivre les dossiers clients',
    'Confirmer et clôturer les visites',
    'Étudier, contre-proposer, accepter ou refuser les offres',
    'Conduire les compromis jusqu’à la signature'
  ],
  CLIENT: [
    'Parcourir les annonces publiées',
    'Demander une visite',
    'Déposer, retirer une offre et accepter une contre-proposition',
    'Suivre ses visites, offres, contrats et notifications'
  ]
};

@Component({
  selector: 'app-profil',
  imports: [IconeComponent],
  templateUrl: './profil.component.html'
})
export class ProfilComponent {
  readonly role = ROLE;
  readonly initiales = initiales;
  readonly quand = quand;

  constructor(readonly auth: AuthService) {}

  droits(): string[] {
    return DROITS[this.auth.profil()?.role ?? ''] ?? [];
  }

  sortir(): void {
    this.auth.deconnecter();
  }
}
