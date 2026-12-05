import { Component, OnInit, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { BienService, ClientService, OffreService, VisiteService } from '../core/agence.service';
import { AuthService, messageErreur } from '../core/auth.service';
import { Bien, DossierClient } from '../core/models';
import { STATUT_BIEN, TYPE_BIEN, euros, initiales, quand, versChampDate } from '../core/labels';
import { photoDeSecours, visuelBien } from '../core/photos';
import { IconeComponent } from '../core/icone.component';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-bien-detail',
  imports: [RouterLink, ReactiveFormsModule, FormsModule, IconeComponent],
  templateUrl: './bien-detail.component.html'
})
export class BienDetailComponent implements OnInit {
  readonly bien = signal<Bien | null>(null);
  readonly clients = signal<DossierClient[]>([]);
  readonly erreur = signal('');
  readonly libelleType = TYPE_BIEN;
  readonly libelleStatut = STATUT_BIEN;
  readonly euros = euros;
  readonly quand = quand;
  readonly initiales = initiales;
  readonly visuel = visuelBien;
  readonly secours = photoDeSecours;
  readonly visiteForm;
  readonly offreForm;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly biens: BienService,
    private readonly visites: VisiteService,
    private readonly offres: OffreService,
    private readonly dossiers: ClientService,
    readonly auth: AuthService,
    private readonly fb: FormBuilder,
    private readonly toast: ToastService
  ) {
    const plusTard = new Date(Date.now() + 86400000 * 2);
    plusTard.setMinutes(0, 0, 0);
    const local = versChampDate(plusTard, true);
    this.visiteForm = this.fb.nonNullable.group({
      dateHeure: [local, Validators.required],
      commentaire: [''],
      clientId: [null as number | null]
    });
    const expiration = versChampDate(new Date(Date.now() + 86400000 * 21), false);
    this.offreForm = this.fb.nonNullable.group({
      montant: [0, [Validators.required, Validators.min(1)]],
      dateExpiration: [expiration, Validators.required],
      message: [''],
      clientId: [null as number | null]
    });
  }

  ngOnInit(): void {
    this.charger();
    if (this.auth.aLeRole('ADMIN', 'AGENT')) {
      this.dossiers.lister({ type: 'ACHETEUR', taille: 40 }).subscribe({ next: (p) => this.clients.set(p.contenu) });
    }
  }

  peutGerer(): boolean {
    const b = this.bien();
    if (!b) return false;
    if (this.auth.aLeRole('ADMIN')) return true;
    return this.auth.aLeRole('AGENT') && b.agentId === this.auth.profil()?.id;
  }

  charger(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    this.biens.lire(id).subscribe({
      next: (b) => this.bien.set(b),
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  publier(): void {
    const b = this.bien();
    if (!b) return;
    this.biens.publier(b.id).subscribe({
      next: (maj) => { this.bien.set(maj); this.toast.montrer('Le bien est publié.'); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  retirer(): void {
    const b = this.bien();
    if (!b || !confirm('Retirer ce bien du catalogue ?')) return;
    this.biens.retirer(b.id).subscribe({
      next: (maj) => { this.bien.set(maj); this.toast.montrer('Bien retiré.'); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  supprimer(): void {
    const b = this.bien();
    if (!b || !confirm('Supprimer ce brouillon ?')) return;
    this.biens.supprimer(b.id).subscribe({
      next: () => { this.toast.montrer('Brouillon supprimé.'); void this.router.navigate(['/biens']); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  demanderVisite(): void {
    const b = this.bien();
    if (!b || this.visiteForm.invalid) return;
    const f = this.visiteForm.getRawValue();
    this.visites.creer({
      bienId: b.id,
      dateHeure: f.dateHeure.length === 16 ? f.dateHeure + ':00' : f.dateHeure,
      commentaire: f.commentaire,
      clientId: f.clientId
    }).subscribe({
      next: () => { this.toast.montrer('Visite enregistrée.'); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  deposerOffre(): void {
    const b = this.bien();
    if (!b || this.offreForm.invalid) return;
    const f = this.offreForm.getRawValue();
    this.offres.creer({ bienId: b.id, ...f }).subscribe({
      next: () => { this.toast.montrer('Offre transmise.'); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
