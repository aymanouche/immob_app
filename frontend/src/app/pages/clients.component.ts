import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { forkJoin, of, catchError } from 'rxjs';
import { ClientService, OffreService, VisiteService } from '../core/agence.service';
import { messageErreur } from '../core/auth.service';
import { DossierClient, Offre, Page, TypeClient, Visite } from '../core/models';
import { STATUT_OFFRE, STATUT_VISITE, euros, initiales, quand } from '../core/labels';
import { IconeComponent } from '../core/icone.component';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-clients',
  imports: [ReactiveFormsModule, FormsModule, IconeComponent],
  templateUrl: './clients.component.html'
})
export class ClientsComponent implements OnInit {
  readonly page = signal<Page<DossierClient> | null>(null);
  readonly visites = signal<Visite[]>([]);
  readonly offres = signal<Offre[]>([]);
  readonly erreur = signal('');
  readonly formulaireOuvert = signal(false);
  readonly ouvert = signal<number | null>(null);
  readonly euros = euros;
  readonly quand = quand;
  readonly initiales = initiales;
  readonly statutVisite = STATUT_VISITE;
  readonly statutOffre = STATUT_OFFRE;
  q = '';
  type = '';
  pageIndex = 0;
  edition: number | null = null;
  readonly form;

  constructor(
    private readonly fb: FormBuilder,
    private readonly clients: ClientService,
    private readonly visitesService: VisiteService,
    private readonly offresService: OffreService,
    private readonly toast: ToastService
  ) {
    this.form = this.fb.nonNullable.group({
      prenom: ['', Validators.required],
      nom: ['', Validators.required],
      email: ['', [Validators.required, Validators.email]],
      telephone: [''],
      type: ['ACHETEUR' as TypeClient, Validators.required],
      notes: ['']
    });
  }

  ngOnInit(): void {
    this.charger();
    forkJoin({
      v: this.visitesService.lister({ taille: 40 }).pipe(catchError(() => of(null))),
      o: this.offresService.lister({ taille: 40 }).pipe(catchError(() => of(null)))
    }).subscribe((r) => {
      this.visites.set(r.v?.contenu ?? []);
      this.offres.set(r.o?.contenu ?? []);
    });
  }

  charger(): void {
    this.clients.lister({ q: this.q, type: this.type, page: this.pageIndex, taille: 9 }).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  filtrer(): void {
    this.pageIndex = 0;
    this.charger();
  }

  visitesDe(c: DossierClient): Visite[] {
    return this.visites().filter((v) => v.clientId === c.id);
  }

  offresDe(c: DossierClient): Offre[] {
    return this.offres().filter((o) => o.clientId === c.id);
  }

  basculer(c: DossierClient): void {
    this.ouvert.set(this.ouvert() === c.id ? null : c.id);
  }

  nouveau(): void {
    this.edition = null;
    this.form.reset({ prenom: '', nom: '', email: '', telephone: '', type: 'ACHETEUR', notes: '' });
    this.formulaireOuvert.set(true);
  }

  fermer(): void {
    this.edition = null;
    this.formulaireOuvert.set(false);
  }

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const corps = this.form.getRawValue();
    const appel = this.edition ? this.clients.modifier(this.edition, corps) : this.clients.creer(corps);
    appel.subscribe({
      next: () => {
        this.toast.montrer(this.edition ? 'Dossier mis à jour.' : 'Client ajouté.');
        this.fermer();
        this.erreur.set('');
        this.charger();
      },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  editer(c: DossierClient): void {
    if (c.compteId) {
      this.erreur.set('Ce dossier est lié à un compte : passez par la page Comptes et rôles.');
      return;
    }
    this.edition = c.id;
    this.form.patchValue({
      prenom: c.prenom,
      nom: c.nom,
      email: c.email,
      telephone: c.telephone ?? '',
      type: c.type,
      notes: c.notes ?? ''
    });
    this.formulaireOuvert.set(true);
  }

  supprimer(c: DossierClient): void {
    if (!confirm(`Supprimer le dossier de ${c.prenom} ${c.nom} ?`)) return;
    this.clients.supprimer(c.id).subscribe({
      next: () => { this.toast.montrer('Dossier supprimé.'); this.charger(); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
