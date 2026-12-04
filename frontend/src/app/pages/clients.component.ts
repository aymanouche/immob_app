import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { ClientService } from '../core/agence.service';
import { messageErreur } from '../core/auth.service';
import { DossierClient, Page, TypeClient } from '../core/models';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-clients',
  imports: [ReactiveFormsModule, FormsModule],
  templateUrl: './clients.component.html'
})
export class ClientsComponent implements OnInit {
  readonly page = signal<Page<DossierClient> | null>(null);
  readonly erreur = signal('');
  q = '';
  type = '';
  pageIndex = 0;
  edition: number | null = null;
  readonly form;

  constructor(private readonly fb: FormBuilder, private readonly clients: ClientService, private readonly toast: ToastService) {
    this.form = this.fb.nonNullable.group({
      prenom: ['', Validators.required],
      nom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      type: ['ACHETEUR' as TypeClient, Validators.required],
      notes: ['']
    });
  }

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.clients.lister({ q: this.q, type: this.type, page: this.pageIndex, taille: 10 }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  enregistrer(): void {
    if (this.form.invalid) { this.form.markAllAsTouched(); return; }
    const corps = this.form.getRawValue();
    const appel = this.edition ? this.clients.modifier(this.edition, corps) : this.clients.creer(corps);
    appel.subscribe({
      next: () => {
        this.toast.montrer(this.edition ? 'Dossier mis à jour.' : 'Client ajouté.');
        this.edition = null;
        this.form.reset({ prenom: '', nom: '', email: '', telephone: '', type: 'ACHETEUR', notes: '' });
        this.charger();
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  editer(c: DossierClient): void {
    if (c.compteId) {
      this.erreur.set('Ce dossier est lié à un compte : passez par les comptes.');
      return;
    }
    this.edition = c.id;
    this.form.patchValue(c);
  }

  supprimer(c: DossierClient): void {
    if (!confirm(`Supprimer le dossier de ${c.prenom} ${c.nom} ?`)) return;
    this.clients.supprimer(c.id).subscribe({
      next: () => { this.toast.montrer('Dossier supprimé.'); this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
