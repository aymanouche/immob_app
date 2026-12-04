import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { OffreService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Offre, Page, StatutOffre } from '../core/models';
import { STATUT_OFFRE, euros, quand } from '../core/labels';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-offres',
  imports: [FormsModule],
  templateUrl: './offres.component.html'
})
export class OffresComponent implements OnInit {
  readonly page = signal<Page<Offre> | null>(null);
  readonly erreur = signal('');
  readonly statuts = Object.entries(STATUT_OFFRE);
  readonly libelle = STATUT_OFFRE;
  readonly euros = euros;
  readonly quand = quand;
  statut = '';
  pageIndex = 0;
  montant = 0;
  motif = '';

  constructor(readonly offres: OffreService, readonly auth: AuthService, private readonly toast: ToastService) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.offres.lister({ statut: this.statut, page: this.pageIndex, taille: 10 }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  filtrer(): void { this.pageIndex = 0; this.charger(); }

  faire(appel: { subscribe: (o: { next: () => void; error: (e: HttpErrorResponse) => void }) => void }): void {
    appel.subscribe({
      next: () => { this.toast.montrer('Offre mise à jour.'); this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
