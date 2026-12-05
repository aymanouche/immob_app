import { Component, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { DiversService } from '../core/agence.service';
import { messageErreur } from '../core/auth.service';
import { LigneJournal, Page } from '../core/models';
import { quand } from '../core/labels';
import { IconeComponent } from '../core/icone.component';

@Component({
  selector: 'app-journal',
  imports: [FormsModule, IconeComponent],
  templateUrl: './journal.component.html'
})
export class JournalComponent implements OnInit {
  readonly page = signal<Page<LigneJournal> | null>(null);
  readonly erreur = signal('');
  readonly quand = quand;
  q = '';
  pageIndex = 0;

  constructor(private readonly divers: DiversService) {}

  ngOnInit(): void { this.charger(); }

  charger(): void {
    this.divers.journal(this.q, this.pageIndex).subscribe({
      next: (p) => { this.page.set(p); this.erreur.set(''); },
      error: (err: HttpErrorResponse) => this.erreur.set(messageErreur(err))
    });
  }
}
