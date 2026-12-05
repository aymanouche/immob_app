import { Routes } from '@angular/router';
import { authGuard, inviteGuard, roleGuard } from './core/guards';
import { LoginComponent } from './pages/login.component';
import { ShellComponent } from './pages/shell.component';
import { DashboardComponent } from './pages/dashboard.component';
import { BiensComponent } from './pages/biens.component';
import { BienFormComponent } from './pages/bien-form.component';
import { BienDetailComponent } from './pages/bien-detail.component';
import { ClientsComponent } from './pages/clients.component';
import { VisitesComponent } from './pages/visites.component';
import { OffresComponent } from './pages/offres.component';
import { ContratsComponent } from './pages/contrats.component';
import { UtilisateursComponent } from './pages/utilisateurs.component';
import { NotificationsComponent } from './pages/notifications.component';
import { JournalComponent } from './pages/journal.component';
import { AgentsComponent } from './pages/agents.component';
import { ProfilComponent } from './pages/profil.component';

export const routes: Routes = [
  { path: 'connexion', component: LoginComponent, canActivate: [inviteGuard] },
  {
    path: '',
    component: ShellComponent,
    canActivate: [authGuard],
    children: [
      { path: '', component: DashboardComponent },
      { path: 'biens/nouveau', component: BienFormComponent, canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT'] } },
      { path: 'biens/:id/modifier', component: BienFormComponent, canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT'] } },
      { path: 'biens/:id', component: BienDetailComponent },
      { path: 'biens', component: BiensComponent },
      { path: 'clients', component: ClientsComponent, canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT'] } },
      { path: 'agents', component: AgentsComponent, canActivate: [roleGuard], data: { roles: ['ADMIN'] } },
      { path: 'profil', component: ProfilComponent },
      { path: 'visites', component: VisitesComponent },
      { path: 'offres', component: OffresComponent },
      { path: 'contrats', component: ContratsComponent },
      { path: 'notifications', component: NotificationsComponent },
      { path: 'journal', component: JournalComponent, canActivate: [roleGuard], data: { roles: ['ADMIN', 'AGENT'] } },
      { path: 'utilisateurs', component: UtilisateursComponent, canActivate: [roleGuard], data: { roles: ['ADMIN'] } }
    ]
  },
  { path: '**', redirectTo: '' }
];
