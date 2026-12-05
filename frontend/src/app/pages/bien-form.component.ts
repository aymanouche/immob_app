import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { BienService, UtilisateurService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { IconeComponent } from '../core/icone.component';
import { Profil, TypeBien } from '../core/models';
import { QUARTIERS, TYPE_BIEN } from '../core/labels';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-bien-form',
  imports: [ReactiveFormsModule, FormsModule, RouterLink, IconeComponent],
  templateUrl: './bien-form.component.html'
})
export class BienFormComponent implements OnInit {
  readonly types = Object.entries(TYPE_BIEN);
  readonly villes = Object.keys(QUARTIERS);
  readonly agents = signal<Profil[]>([]);
  readonly erreur = signal('');
  readonly titre = signal('Nouveau mandat');
  id: number | null = null;
  readonly form;

  constructor(
    private readonly fb: FormBuilder,
    private readonly biens: BienService,
    private readonly utilisateurs: UtilisateurService,
    readonly auth: AuthService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly toast: ToastService
  ) {
    this.form = this.fb.nonNullable.group({
      titre: ['', [Validators.required, Validators.maxLength(140)]],
      description: ['', [Validators.required, Validators.maxLength(4000)]],
      type: ['APPARTEMENT' as TypeBien, Validators.required],
      adresse: ['', Validators.required],
      codePostal: ['', [Validators.required, Validators.pattern(/^\d{5}$/)]],
      ville: ['Fès', Validators.required],
      surface: [0, [Validators.required, Validators.min(1)]],
      pieces: [1, [Validators.required, Validators.min(0)]],
      chambres: [0, [Validators.required, Validators.min(0)]],
      prix: [0, [Validators.required, Validators.min(1)]],
      dpe: [''],
      anneeConstruction: [null as number | null],
      agentId: [null as number | null]
    });
  }

  ngOnInit(): void {
    if (this.auth.aLeRole('ADMIN')) {
      this.utilisateurs.lister({ role: 'AGENT', actif: true, taille: 40 }).subscribe({
        next: (p) => this.agents.set(p.contenu)
      });
    }
    const brut = this.route.snapshot.paramMap.get('id');
    if (!brut) {
      return;
    }
    this.id = Number(brut);
    this.titre.set('Modifier le bien');
    this.biens.lire(this.id).subscribe({
      next: (b) => this.form.patchValue({
        ...b,
        dpe: b.dpe ?? ''
      }),
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  quartiers(): string[] {
    return QUARTIERS[this.form.controls.ville.value] ?? [];
  }

  envoyer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      this.erreur.set('Complétez les champs indiqués.');
      return;
    }
    const brut = this.form.getRawValue();
    const corps = { ...brut, dpe: brut.dpe || null, anneeConstruction: brut.anneeConstruction || null };
    const appel = this.id ? this.biens.modifier(this.id, corps) : this.biens.creer(corps);
    appel.subscribe({
      next: (b) => {
        this.toast.montrer(this.id ? 'Bien mis à jour.' : 'Brouillon enregistré.');
        void this.router.navigate(['/biens', b.id]);
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
