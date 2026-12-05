import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { ContratService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Contrat, Page } from '../core/models';
import { STATUT_CONTRAT, euros, quand } from '../core/labels';
import { IconeComponent } from '../core/icone.component';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-contrats',
  imports: [FormsModule, IconeComponent],
  templateUrl: './contrats.component.html'
})
export class ContratsComponent implements OnInit {
  readonly page = signal<Page<Contrat> | null>(null);
  readonly erreur = signal('');
  readonly statuts = Object.entries(STATUT_CONTRAT);
  readonly libelle = STATUT_CONTRAT;
  readonly euros = euros;
  readonly quand = quand;
  statut = '';
  motif = '';
  annulation: number | null = null;
  pageIndex = 0;

  constructor(readonly contrats: ContratService, readonly auth: AuthService, private readonly toast: ToastService) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.contrats.lister({ statut: this.statut, page: this.pageIndex, taille: 10 }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  faire(appel: Observable<unknown>): void {
    appel.subscribe({
      next: () => { this.toast.montrer('Contrat mis à jour.'); this.annulation = null; this.motif = ''; this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
