import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { BienService, ClientService, ContratService, DiversService, UtilisateurService, VisiteService } from '../core/agence.service';
import { Bien, Contrat, Dashboard, LigneJournal, NotificationAgence, Visite } from '../core/models';
import { STATUT_VISITE, TYPE_BIEN, euros, initiales, quand } from '../core/labels';
import { visuelBien, photoDeSecours } from '../core/photos';
import { IconeComponent } from '../core/icone.component';
import { GraphiqueComponent, PointGraphique } from '../core/graphique.component';

interface Chiffres {
  total: number;
  disponibles: number;
  vendus: number;
  sousOffre: number;
  clients: number | null;
  agents: number | null;
  chiffreAffaires: number;
  ventes: PointGraphique[];
  revenus: PointGraphique[];
  recents: Bien[];
  visites: Visite[];
  activites: LigneJournal[];
}

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink, IconeComponent, GraphiqueComponent],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  readonly chargement = signal(true);
  readonly erreur = signal<string | null>(null);
  readonly vue = signal<Dashboard | null>(null);
  readonly chiffres = signal<Chiffres | null>(null);
  readonly messages = signal<NotificationAgence[]>([]);

  readonly euros = euros;
  readonly quand = quand;
  readonly initiales = initiales;
  readonly typeLibelle = TYPE_BIEN;
  readonly statutVisite = STATUT_VISITE;
  readonly visuel = visuelBien;
  readonly secours = photoDeSecours;
  readonly enMillions = (n: number): string => (n >= 1_000_000 ? `${(n / 1_000_000).toLocaleString('fr-FR', { maximumFractionDigits: 1 })} M` : n >= 1000 ? `${Math.round(n / 1000)} k` : String(Math.round(n)));
  readonly entier = (n: number): string => String(Math.round(n));

  constructor(
    readonly auth: AuthService,
    private readonly biens: BienService,
    private readonly clients: ClientService,
    private readonly contrats: ContratService,
    private readonly visites: VisiteService,
    private readonly utilisateurs: UtilisateurService,
    private readonly divers: DiversService
  ) {}

  get gestion(): boolean {
    return this.auth.aLeRole('ADMIN', 'AGENT');
  }

  ngOnInit(): void {
    const securise = <T>(flux: import('rxjs').Observable<T>) => flux.pipe(catchError(() => of(null)));
    this.divers.dashboard().subscribe({
      next: (d) => {
        this.vue.set(d);
        if (!this.gestion) {
          this.chargerClient();
        } else {
          this.chargerGestion(securise);
        }
      },
      error: () => {
        this.erreur.set('Le tableau de bord n’a pas pu être chargé. Vérifiez que le serveur est démarré.');
        this.chargement.set(false);
      }
    });
  }

  private chargerClient(): void {
    forkJoin({
      recents: this.biens.lister({ taille: 4, tri: 'creeLe', sens: 'desc' }).pipe(catchError(() => of(null))),
      visites: this.visites.lister({ taille: 5 }).pipe(catchError(() => of(null))),
      messages: this.divers.notifications(0).pipe(catchError(() => of(null)))
    }).subscribe((r) => {
      this.chiffres.set({
        total: 0, disponibles: 0, vendus: 0, sousOffre: 0, clients: null, agents: null, chiffreAffaires: 0,
        ventes: [], revenus: [], recents: r.recents?.contenu ?? [], visites: r.visites?.contenu ?? [], activites: []
      });
      this.messages.set((r.messages?.contenu ?? []).slice(0, 5));
      this.chargement.set(false);
    });
  }

  private chargerGestion(securise: <T>(f: import('rxjs').Observable<T>) => import('rxjs').Observable<T | null>): void {
    forkJoin({
      total: securise(this.biens.lister({ taille: 1 })),
      disponibles: securise(this.biens.lister({ statut: 'PUBLIE', taille: 1 })),
      vendus: securise(this.biens.lister({ statut: 'VENDU', taille: 1 })),
      sousOffre: securise(this.biens.lister({ statut: 'SOUS_OFFRE', taille: 1 })),
      recents: securise(this.biens.lister({ taille: 4, tri: 'creeLe', sens: 'desc' })),
      clients: securise(this.clients.lister({ taille: 1 })),
      agents: this.auth.aLeRole('ADMIN') ? securise(this.utilisateurs.lister({ role: 'AGENT', taille: 1 })) : of(null),
      contrats: securise(this.contrats.lister({ taille: 40, tri: 'creeLe', sens: 'desc' })),
      visites: securise(this.visites.lister({ taille: 5, tri: 'dateHeure', sens: 'desc' })),
      activites: securise(this.divers.journal('', 0))
    }).subscribe((r) => {
      const signes = (r.contrats?.contenu ?? []).filter((c) => c.statut === 'SIGNE');
      const mois = this.sixDerniersMois();
      const ventes = mois.map((m) => ({ label: m.label, valeur: signes.filter((c) => this.cle(c) === m.cle).length }));
      const revenus = mois.map((m) => ({
        label: m.label,
        valeur: signes.filter((c) => this.cle(c) === m.cle).reduce((s, c) => s + c.prixFinal, 0)
      }));
      this.chiffres.set({
        total: r.total?.totalElements ?? 0,
        disponibles: r.disponibles?.totalElements ?? 0,
        vendus: r.vendus?.totalElements ?? 0,
        sousOffre: r.sousOffre?.totalElements ?? 0,
        clients: r.clients ? r.clients.totalElements : null,
        agents: r.agents ? r.agents.totalElements : null,
        chiffreAffaires: signes.reduce((s, c) => s + c.prixFinal, 0),
        ventes,
        revenus,
        recents: r.recents?.contenu ?? [],
        visites: r.visites?.contenu ?? [],
        activites: (r.activites?.contenu ?? []).slice(0, 6)
      });
      this.chargement.set(false);
    });
  }

  private cle(c: Contrat): string {
    return (c.dateSignature ?? c.creeLe).substring(0, 7);
  }

  private sixDerniersMois(): { cle: string; label: string }[] {
    const sortie: { cle: string; label: string }[] = [];
    const maintenant = new Date();
    for (let i = 5; i >= 0; i--) {
      const d = new Date(maintenant.getFullYear(), maintenant.getMonth() - i, 1);
      const cle = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}`;
      sortie.push({ cle, label: d.toLocaleDateString('fr-FR', { month: 'short' }).replace('.', '') });
    }
    return sortie;
  }

  jour(iso: string): string {
    return String(new Date(iso).getDate());
  }

  moisCourt(iso: string): string {
    return new Date(iso).toLocaleDateString('fr-FR', { month: 'short' }).replace('.', '');
  }

  iconeRaccourci(route: string): string {
    if (route.includes('bien')) return 'maison';
    if (route.includes('visite')) return 'calendrier';
    if (route.includes('offre')) return 'offre';
    if (route.includes('contrat')) return 'contrat';
    if (route.includes('client')) return 'clients';
    if (route.includes('journal')) return 'journal';
    return 'comptes';
  }

  iconeIndicateur(i: number): string {
    return ['calendrier', 'offre', 'maison', 'argent'][i % 4];
  }
}
