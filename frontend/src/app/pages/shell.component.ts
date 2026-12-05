import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { NavigationEnd, Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { filter } from 'rxjs';
import { AuthService } from '../core/auth.service';
import { DiversService } from '../core/agence.service';
import { ROLE, initiales } from '../core/labels';
import { IconeComponent } from '../core/icone.component';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, IconeComponent],
  templateUrl: './shell.component.html'
})
export class ShellComponent implements OnInit {
  readonly nonLues = signal(0);
  readonly menuOuvert = signal(false);
  readonly roleLibelle = ROLE;
  readonly initiales = initiales;
  private readonly destruction = inject(DestroyRef);

  constructor(
    readonly auth: AuthService,
    private readonly divers: DiversService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.rafraichir();
    this.router.events
      .pipe(filter((e) => e instanceof NavigationEnd), takeUntilDestroyed(this.destruction))
      .subscribe(() => {
        this.menuOuvert.set(false);
        this.rafraichir();
      });
  }

  rafraichir(): void {
    this.divers.compteur().subscribe({
      next: (rep) => this.nonLues.set(rep.nonLues),
      error: () => undefined
    });
  }

  chercher(mot: string): void {
    this.router.navigate(['/biens'], { queryParams: { q: mot.trim() || null } });
  }

  nomComplet(): string {
    const p = this.auth.profil();
    return p ? `${p.prenom} ${p.nom}` : '';
  }

  sortir(): void {
    this.auth.deconnecter();
  }
}
