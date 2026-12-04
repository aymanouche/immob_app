import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { BienService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Bien, Page, StatutBien, TypeBien } from '../core/models';
import { STATUT_BIEN, TYPE_BIEN, euros } from '../core/labels';

@Component({
  selector: 'app-biens',
  imports: [ReactiveFormsModule, RouterLink],
  templateUrl: './biens.component.html'
})
export class BiensComponent implements OnInit {
  readonly page = signal<Page<Bien> | null>(null);
  readonly villes = signal<string[]>([]);
  readonly erreur = signal('');
  readonly chargement = signal(false);
  readonly types = Object.entries(TYPE_BIEN);
  readonly statuts = Object.entries(STATUT_BIEN);
  readonly libelleType = TYPE_BIEN;
  readonly libelleStatut = STATUT_BIEN;
  readonly euros = euros;
  pageIndex = 0;
  tri = 'creeLe';
  sens = 'desc';
  readonly filtres;

  constructor(private readonly fb: FormBuilder, private readonly biens: BienService, readonly auth: AuthService) {
    this.filtres = this.fb.nonNullable.group({
      q: '', statut: '' as '' | StatutBien, type: '' as '' | TypeBien, ville: '', prixMin: '', prixMax: '', surfaceMin: ''
    });
  }

  ngOnInit(): void {
    this.biens.villes().subscribe({ next: (v) => this.villes.set(v) });
    this.charger();
  }

  chercher(): void {
    this.pageIndex = 0;
    this.charger();
  }

  changerTri(champ: string): void {
    if (this.tri === champ) {
      this.sens = this.sens === 'asc' ? 'desc' : 'asc';
    } else {
      this.tri = champ;
      this.sens = 'asc';
    }
    this.charger();
  }

  aller(delta: number): void {
    this.pageIndex += delta;
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    const f = this.filtres.getRawValue();
    this.biens.lister({ ...f, page: this.pageIndex, taille: 8, tri: this.tri, sens: this.sens }).subscribe({
      next: (p) => {
        this.page.set(p);
        this.chargement.set(false);
        this.erreur.set('');
      },
      error: (err: HttpErrorResponse) => {
        this.erreur.set(messageErreur(err));
        this.chargement.set(false);
      }
    });
  }
}
