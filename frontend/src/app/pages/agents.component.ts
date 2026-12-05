import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { BienService, ClientService, ContratService, UtilisateurService, VisiteService } from '../core/agence.service';
import { Bien, Contrat, DossierClient, Profil, Visite } from '../core/models';
import { euros, initiales } from '../core/labels';
import { IconeComponent } from '../core/icone.component';

interface FicheAgent {
  profil: Profil;
  biens: number;
  disponibles: number;
  visites: number;
  realisees: number;
  clients: number;
  ventes: number;
  chiffre: number;
  part: number;
}

@Component({
  selector: 'app-agents',
  imports: [RouterLink, IconeComponent],
  templateUrl: './agents.component.html'
})
export class AgentsComponent implements OnInit {
  readonly fiches = signal<FicheAgent[]>([]);
  readonly chargement = signal(true);
  readonly erreur = signal('');
  readonly euros = euros;
  readonly initiales = initiales;

  constructor(
    private readonly utilisateurs: UtilisateurService,
    private readonly biens: BienService,
    private readonly visites: VisiteService,
    private readonly contrats: ContratService,
    private readonly clients: ClientService
  ) {}

  ngOnInit(): void {
    forkJoin({
      agents: this.utilisateurs.lister({ role: 'AGENT', taille: 40 }),
      biens: this.biens.lister({ taille: 40 }).pipe(catchError(() => of(null))),
      visites: this.visites.lister({ taille: 40 }).pipe(catchError(() => of(null))),
      contrats: this.contrats.lister({ taille: 40 }).pipe(catchError(() => of(null))),
      clients: this.clients.lister({ taille: 40 }).pipe(catchError(() => of(null)))
    }).subscribe({
      next: (r) => {
        const biens: Bien[] = r.biens?.contenu ?? [];
        const visites: Visite[] = r.visites?.contenu ?? [];
        const contrats: Contrat[] = r.contrats?.contenu ?? [];
        const clients: DossierClient[] = r.clients?.contenu ?? [];
        const fiches = r.agents.contenu.map((p) => {
          const signes = contrats.filter((c) => c.agentId === p.id && c.statut === 'SIGNE');
          return {
            profil: p,
            biens: biens.filter((b) => b.agentId === p.id).length,
            disponibles: biens.filter((b) => b.agentId === p.id && b.statut === 'PUBLIE').length,
            visites: visites.filter((v) => v.agentId === p.id).length,
            realisees: visites.filter((v) => v.agentId === p.id && v.statut === 'REALISEE').length,
            clients: clients.filter((c) => c.agentId === p.id).length,
            ventes: signes.length,
            chiffre: signes.reduce((s, c) => s + c.prixFinal, 0),
            part: 0
          };
        });
        const meilleur = Math.max(1, ...fiches.map((f) => f.chiffre));
        this.fiches.set(fiches.map((f) => ({ ...f, part: Math.round((f.chiffre / meilleur) * 100) })));
        this.chargement.set(false);
      },
      error: () => {
        this.erreur.set('La liste des agents n’a pas pu être chargée.');
        this.chargement.set(false);
      }
    });
  }
}
