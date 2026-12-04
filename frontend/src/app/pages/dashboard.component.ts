import { Component, OnInit, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { HttpErrorResponse } from '@angular/common/http';
import { DiversService } from '../core/agence.service';
import { Dashboard } from '../core/models';
import { messageErreur } from '../core/auth.service';

@Component({
  selector: 'app-dashboard',
  imports: [RouterLink],
  templateUrl: './dashboard.component.html'
})
export class DashboardComponent implements OnInit {
  readonly data = signal<Dashboard | null>(null);
  readonly erreur = signal('');

  constructor(private readonly divers: DiversService) {}

  ngOnInit(): void {
    this.divers.dashboard().subscribe({
      next: (d) => this.data.set(d),
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  max(points: { valeur: number }[]): number {
    return Math.max(1, ...points.map((p) => p.valeur));
  }

  aujourd(): string {
    return new Intl.DateTimeFormat('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' }).format(new Date());
  }
}
