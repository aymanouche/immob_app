import { Component, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { AuthService, messageErreur } from '../core/auth.service';

@Component({
  selector: 'app-login',
  imports: [ReactiveFormsModule],
  templateUrl: './login.component.html'
})
export class LoginComponent {
  readonly erreur = signal('');
  readonly enCours = signal(false);
  readonly form;
  readonly comptes = [
    { email: 'admin@horizon.ma', motDePasse: 'Horizon#2026', nom: 'Ahmed Amine', role: 'Administrateur', etat: 'ACCEPTEE' },
    { email: 'ayman@horizon.ma', motDePasse: 'Agent#2026', nom: 'Ayman Lebbar', role: 'Agent', etat: 'CONFIRMEE' },
    { email: 'yassine@horizon.ma', motDePasse: 'Agent#2026', nom: 'Yassine Alaoui', role: 'Agent', etat: 'CONFIRMEE' },
    { email: 'salma@horizon.ma', motDePasse: 'Client#2026', nom: 'Salma Idrissi', role: 'Cliente', etat: 'SOUMISE' },
    { email: 'amine@horizon.ma', motDePasse: 'Client#2026', nom: 'Amine Benali', role: 'Client', etat: 'SOUMISE' }
  ];
  readonly voirMotDePasse = signal(false);

  constructor(private readonly fb: FormBuilder, private readonly auth: AuthService, private readonly router: Router) {
    this.form = this.fb.nonNullable.group({
      email: ['', [Validators.required, Validators.email]],
      motDePasse: ['', Validators.required]
    });
  }

  remplir(c: { email: string; motDePasse: string }): void {
    this.form.setValue({ email: c.email, motDePasse: c.motDePasse });
    this.erreur.set('');
  }

  envoyer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.enCours.set(true);
    this.erreur.set('');
    const { email, motDePasse } = this.form.getRawValue();
    this.auth.connecter(email.trim(), motDePasse).subscribe({
      next: () => void this.router.navigate(['/']),
      error: (err: HttpErrorResponse) => {
        this.erreur.set(messageErreur(err));
        this.enCours.set(false);
      }
    });
  }
}
