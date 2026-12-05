import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Observable } from 'rxjs';
import { VisiteService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Visite } from '../core/models';
import { STATUT_VISITE, quand } from '../core/labels';
import { IconeComponent } from '../core/icone.component';
import { ToastService } from '../core/toast.service';

interface CaseJour {
  date: Date;
  dansLeMois: boolean;
  aujourdhui: boolean;
  visites: Visite[];
}

@Component({
  selector: 'app-visites',
  imports: [FormsModule, IconeComponent],
  templateUrl: './visites.component.html'
})
export class VisitesComponent implements OnInit {
  readonly toutes = signal<Visite[]>([]);
  readonly total = signal(0);
  readonly mois = signal(new Date(new Date().getFullYear(), new Date().getMonth(), 1));
  readonly erreur = signal('');
  readonly chargement = signal(true);
  readonly statuts = Object.entries(STATUT_VISITE);
  readonly libelle = STATUT_VISITE;
  readonly quand = quand;
  readonly joursSemaine = ['Lun', 'Mar', 'Mer', 'Jeu', 'Ven', 'Sam', 'Dim'];
  statut = '';
  compteRendu = '';
  motif = '';
  cible: number | null = null;

  constructor(private readonly visites: VisiteService, readonly auth: AuthService, private readonly toast: ToastService) {}

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.visites.lister({ statut: this.statut, page: 0, taille: 40, tri: 'dateHeure', sens: 'asc' }).subscribe({
      next: (p) => {
        this.toutes.set(p.contenu);
        this.total.set(p.totalElements);
        this.erreur.set('');
        this.chargement.set(false);
      },
      error: (err: HttpErrorResponse) => {
        this.erreur.set(messageErreur(err));
        this.chargement.set(false);
      }
    });
  }

  titreMois(): string {
    return this.mois().toLocaleDateString('fr-FR', { month: 'long', year: 'numeric' });
  }

  changerMois(delta: number): void {
    const m = this.mois();
    this.mois.set(new Date(m.getFullYear(), m.getMonth() + delta, 1));
    this.cible = null;
  }

  aujourdHui(): void {
    const n = new Date();
    this.mois.set(new Date(n.getFullYear(), n.getMonth(), 1));
  }

  private memeJour(a: Date, b: Date): boolean {
    return a.getFullYear() === b.getFullYear() && a.getMonth() === b.getMonth() && a.getDate() === b.getDate();
  }

  cases(): CaseJour[] {
    const m = this.mois();
    const decalage = (m.getDay() + 6) % 7;
    const debut = new Date(m.getFullYear(), m.getMonth(), 1 - decalage);
    const maintenant = new Date();
    const sortie: CaseJour[] = [];
    for (let i = 0; i < 42; i++) {
      const date = new Date(debut.getFullYear(), debut.getMonth(), debut.getDate() + i);
      sortie.push({
        date,
        dansLeMois: date.getMonth() === m.getMonth(),
        aujourdhui: this.memeJour(date, maintenant),
        visites: this.toutes().filter((v) => this.memeJour(new Date(v.dateHeure), date))
      });
    }
    return sortie.length && !sortie.slice(35).some((c) => c.dansLeMois) ? sortie.slice(0, 35) : sortie;
  }

  duMois(): Visite[] {
    const m = this.mois();
    return this.toutes().filter((v) => {
      const d = new Date(v.dateHeure);
      return d.getFullYear() === m.getFullYear() && d.getMonth() === m.getMonth();
    });
  }

  heure(iso: string): string {
    return new Date(iso).toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
  }

  jour(iso: string): string {
    return String(new Date(iso).getDate());
  }

  moisCourt(iso: string): string {
    return new Date(iso).toLocaleDateString('fr-FR', { month: 'short' }).replace('.', '');
  }

  choisir(v: Visite): void {
    const d = new Date(v.dateHeure);
    this.mois.set(new Date(d.getFullYear(), d.getMonth(), 1));
  }

  agir(action: 'confirmer' | 'realiser' | 'absence' | 'annuler', v: Visite): void {
    let appel: Observable<Visite>;
    switch (action) {
      case 'confirmer': appel = this.visites.confirmer(v.id); break;
      case 'realiser': appel = this.visites.realiser(v.id, this.compteRendu); break;
      case 'absence': appel = this.visites.absence(v.id, this.motif); break;
      default: appel = this.visites.annuler(v.id, this.motif);
    }
    appel.subscribe({
      next: () => {
        this.toast.montrer('Visite mise à jour.');
        this.cible = null;
        this.compteRendu = '';
        this.motif = '';
        this.charger();
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
