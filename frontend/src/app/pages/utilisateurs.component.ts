import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { UtilisateurService } from '../core/agence.service';
import { messageErreur } from '../core/auth.service';
import { Page, Profil, Role } from '../core/models';
import { ROLE } from '../core/labels';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-utilisateurs',
  imports: [ReactiveFormsModule, FormsModule],
  templateUrl: './utilisateurs.component.html'
})
export class UtilisateursComponent implements OnInit {
  readonly page = signal<Page<Profil> | null>(null);
  readonly erreur = signal('');
  readonly roles = Object.entries(ROLE);
  readonly libelle = ROLE;
  q = '';
  role = '';
  pageIndex = 0;
  edition: number | null = null;
  readonly form;

  constructor(private readonly fb: FormBuilder, private readonly utilisateurs: UtilisateurService, private readonly toast: ToastService) {
    this.form = this.fb.nonNullable.group({
      prenom: ['', Validators.required],
      nom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      role: ['AGENT' as Role, Validators.required],
      motDePasse: [''],
      actif: [true]
    });
  }

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.utilisateurs.lister({ q: this.q, role: this.role, page: this.pageIndex, taille: 10 }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  enregistrer(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const corps = this.form.getRawValue();
    const appel = this.edition ? this.utilisateurs.modifier(this.edition, corps) : this.utilisateurs.creer(corps);
    appel.subscribe({
      next: () => {
        this.toast.montrer(this.edition ? 'Compte mis à jour.' : 'Compte créé.');
        this.edition = null;
        this.form.reset({ prenom: '', nom: '', email: '', telephone: '', role: 'AGENT', motDePasse: '', actif: true });
        this.charger();
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  editer(u: Profil): void {
    this.edition = u.id;
    this.form.patchValue({
      ...u,
      telephone: u.telephone ?? '',
      motDePasse: ''
    });
  }

  basculer(u: Profil): void {
    this.utilisateurs.actif(u.id, !u.actif).subscribe({
      next: () => { this.toast.montrer(u.actif ? 'Compte désactivé.' : 'Compte réactivé.'); this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
