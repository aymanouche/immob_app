import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { BienService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Bien, Page, StatutBien, TypeBien } from '../core/models';
import { QUARTIERS, STATUT_BIEN, TYPE_BIEN, euros, initiales } from '../core/labels';
import { photoDeSecours, visuelBien } from '../core/photos';
import { IconeComponent } from '../core/icone.component';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-biens',
  imports: [ReactiveFormsModule, RouterLink, IconeComponent],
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
  readonly initiales = initiales;
  readonly visuel = visuelBien;
  readonly secours = photoDeSecours;
  readonly tris = [
    { valeur: 'creeLe|desc', libelle: 'Plus récents' },
    { valeur: 'prix|asc', libelle: 'Prix croissant' },
    { valeur: 'prix|desc', libelle: 'Prix décroissant' },
    { valeur: 'surface|desc', libelle: 'Plus grande surface' },
    { valeur: 'ville|asc', libelle: 'Ville (A → Z)' }
  ];
  pageIndex = 0;
  ordre = 'creeLe|desc';
  readonly filtres;

  constructor(
    private readonly fb: FormBuilder,
    private readonly biens: BienService,
    private readonly route: ActivatedRoute,
    private readonly toast: ToastService,
    readonly auth: AuthService
  ) {
    this.filtres = this.fb.nonNullable.group({
      q: '', quartier: '', statut: '' as '' | StatutBien, type: '' as '' | TypeBien,
      ville: '', prixMin: '', prixMax: '', surfaceMin: ''
    });
  }

  ngOnInit(): void {
    this.biens.villes().subscribe({ next: (v) => this.villes.set(v) });
    this.route.queryParamMap.subscribe((params) => {
      this.filtres.patchValue({ q: params.get('q') ?? '' });
      this.pageIndex = 0;
      this.charger();
    });
  }

  quartiers(): string[] {
    const ville = this.filtres.controls.ville.value;
    if (ville) {
      return QUARTIERS[ville] ?? [];
    }
    return [...new Set(Object.values(QUARTIERS).flat())].sort((a, b) => a.localeCompare(b, 'fr'));
  }

  peutGerer(b: Bien): boolean {
    return this.auth.aLeRole('ADMIN') || (this.auth.aLeRole('AGENT') && b.agentId === this.auth.profil()?.id);
  }

  chercher(): void {
    this.pageIndex = 0;
    this.charger();
  }

  reinitialiser(): void {
    this.filtres.reset();
    this.chercher();
  }

  aller(delta: number): void {
    this.pageIndex += delta;
    this.charger();
  }

  supprimer(b: Bien): void {
    if (!confirm(`Supprimer définitivement le brouillon « ${b.titre} » ?`)) {
      return;
    }
    this.biens.supprimer(b.id).subscribe({
      next: () => {
        this.toast.montrer('Brouillon supprimé.');
        this.charger();
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  charger(): void {
    this.chargement.set(true);
    const { quartier, ...f } = this.filtres.getRawValue();
    const [tri, sens] = this.ordre.split('|');
    this.biens.lister({ ...f, q: quartier || f.q, page: this.pageIndex, taille: 8, tri, sens }).subscribe({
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
