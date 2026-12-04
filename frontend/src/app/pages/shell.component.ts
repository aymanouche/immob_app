import { Component, OnInit, signal } from '@angular/core';
import { Router, RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';
import { AuthService } from '../core/auth.service';
import { DiversService } from '../core/agence.service';
import { ROLE } from '../core/labels';

@Component({
  selector: 'app-shell',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  templateUrl: './shell.component.html'
})
export class ShellComponent implements OnInit {
  readonly nonLues = signal(0);
  readonly roleLibelle = ROLE;

  constructor(
    readonly auth: AuthService,
    private readonly divers: DiversService,
    private readonly router: Router
  ) {}

  ngOnInit(): void {
    this.rafraichir();
    this.router.events.subscribe(() => this.rafraichir());
  }

  rafraichir(): void {
    this.divers.compteur().subscribe({
      next: (rep) => this.nonLues.set(rep.nonLues),
      error: () => undefined
    });
  }

  sortir(): void {
    this.auth.deconnecter();
  }
}
