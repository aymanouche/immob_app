import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { VisiteService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Page, StatutVisite, Visite } from '../core/models';
import { STATUT_VISITE, quand } from '../core/labels';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-visites',
  imports: [FormsModule],
  templateUrl: './visites.component.html'
})
export class VisitesComponent implements OnInit {
  readonly page = signal<Page<Visite> | null>(null);
  readonly erreur = signal('');
  readonly statuts = Object.entries(STATUT_VISITE);
  readonly libelle = STATUT_VISITE;
  readonly quand = quand;
  statut = '';
  pageIndex = 0;
  compteRendu = '';
  motif = '';
  cible: number | null = null;

  constructor(private readonly visites: VisiteService, readonly auth: AuthService, private readonly toast: ToastService) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.visites.lister({ statut: this.statut, page: this.pageIndex, taille: 10, tri: 'dateHeure', sens: 'desc' }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  filtrer(): void { this.pageIndex = 0; this.charger(); }

  agir(action: 'confirmer' | 'realiser' | 'absence' | 'annuler', v: Visite): void {
    const suite = {
      next: () => { this.toast.montrer('Visite mise à jour.'); this.cible = null; this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    };
    if (action === 'confirmer') this.visites.confirmer(v.id).subscribe(suite);
    if (action === 'realiser') this.visites.realiser(v.id, this.compteRendu).subscribe(suite);
    if (action === 'absence') this.visites.absence(v.id, this.motif).subscribe(suite);
    if (action === 'annuler') this.visites.annuler(v.id, this.motif).subscribe(suite);
  }
}
