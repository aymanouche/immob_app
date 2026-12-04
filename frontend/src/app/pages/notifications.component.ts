import { Component, OnInit, signal } from '@angular/core';
import { HttpErrorResponse } from '@angular/common/http';
import { DiversService } from '../core/agence.service';
import { messageErreur } from '../core/auth.service';
import { NotificationAgence, Page } from '../core/models';
import { quand } from '../core/labels';
import { ToastService } from '../core/toast.service';

@Component({
  selector: 'app-notifications',
  templateUrl: './notifications.component.html'
})
export class NotificationsComponent implements OnInit {
  readonly page = signal<Page<NotificationAgence> | null>(null);
  readonly erreur = signal('');
  readonly quand = quand;

  constructor(private readonly divers: DiversService, private readonly toast: ToastService) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.divers.notifications().subscribe({
      next: (p) => this.page.set(p),
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }

  lire(n: NotificationAgence): void {
    if (n.lue) return;
    this.divers.lireNotification(n.id).subscribe({ next: () => this.charger() });
  }

  tout(): void {
    this.divers.toutLire().subscribe({
      next: () => { this.toast.montrer('Messages marqués comme lus.'); this.charger(); }
    });
  }
}
