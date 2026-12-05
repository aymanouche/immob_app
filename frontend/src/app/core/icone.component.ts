import { Component, computed, input } from '@angular/core';

const TRACES: Record<string, string[]> = {
  tableau: ['M3 3h7v9H3z', 'M14 3h7v5h-7z', 'M14 12h7v9h-7z', 'M3 16h7v5H3z'],
  maison: ['M3 11l9-8 9 8', 'M5 10v10h14V10', 'M10 20v-6h4v6'],
  clients: ['M16 19v-1a4 4 0 0 0-4-4H7a4 4 0 0 0-4 4v1', 'M9.5 10a3.5 3.5 0 1 0 0-7 3.5 3.5 0 0 0 0 7', 'M21 19v-1a4 4 0 0 0-3-3.9', 'M16 3.1a3.5 3.5 0 0 1 0 6.8'],
  agent: ['M3 8h18v12H3z', 'M8 8V5h8v3', 'M3 13h18'],
  calendrier: ['M4 5h16v16H4z', 'M4 10h16', 'M8 3v4', 'M16 3v4'],
  offre: ['M3 12V3h9l9 9-9 9z', 'M7.5 7.5h.01'],
  contrat: ['M6 2h9l5 5v15H6z', 'M14 2v6h6', 'M9 13h8', 'M9 17h8'],
  cloche: ['M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9', 'M10 21a2 2 0 0 0 4 0'],
  journal: ['M8 6h13', 'M8 12h13', 'M8 18h13', 'M3 6h.01', 'M3 12h.01', 'M3 18h.01'],
  comptes: ['M12 3l8 3v6c0 5-3.5 8-8 9-4.5-1-8-4-8-9V6z', 'M9 12l2 2 4-4'],
  recherche: ['M11 4a7 7 0 1 0 0 14 7 7 0 0 0 0-14', 'M21 21l-4.3-4.3'],
  plus: ['M12 5v14', 'M5 12h14'],
  sortie: ['M9 21H5V3h4', 'M16 17l5-5-5-5', 'M21 12H9'],
  fleche: ['M5 12h14', 'M13 6l6 6-6 6'],
  surface: ['M4 9V4h5', 'M20 9V4h-5', 'M4 15v5h5', 'M20 15v5h-5'],
  lit: ['M3 18V8', 'M3 14h18v4', 'M21 14v-3a3 3 0 0 0-3-3h-7v6'],
  pin: ['M12 21s7-6.2 7-12a7 7 0 0 0-14 0c0 5.8 7 12 7 12z', 'M12 11.5a2.5 2.5 0 1 0 0-5 2.5 2.5 0 0 0 0 5'],
  pieces: ['M12 3l9 5-9 5-9-5z', 'M3 13l9 5 9-5'],
  crayon: ['M4 20h4L19 9l-4-4L4 16z', 'M13 7l4 4'],
  corbeille: ['M4 7h16', 'M9 7V4h6v3', 'M6 7l1 14h10l1-14'],
  check: ['M5 12l5 5 9-10'],
  croix: ['M6 6l12 12', 'M18 6L6 18'],
  horloge: ['M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18', 'M12 7v5l3 2'],
  tel: ['M5 4h4l2 5-2.5 1.5a11 11 0 0 0 5 5L15 13l5 2v4a2 2 0 0 1-2 2A16 16 0 0 1 3 6a2 2 0 0 1 2-2'],
  mail: ['M3 5h18v14H3z', 'M3 7l9 6 9-6'],
  menu: ['M4 6h16', 'M4 12h16', 'M4 18h16'],
  tendance: ['M3 17l6-6 4 4 8-8', 'M15 7h6v6'],
  argent: ['M12 3a9 9 0 1 0 0 18 9 9 0 0 0 0-18', 'M9 9.5c0-1 1.3-1.8 3-1.8s3 .8 3 1.8-1.3 1.7-3 2.2-3 1.2-3 2.3 1.3 1.8 3 1.8 3-.8 3-1.8', 'M12 6v1.7', 'M12 16.3V18'],
  utilisateur: ['M12 12a4 4 0 1 0 0-8 4 4 0 0 0 0 8', 'M4 21v-1a6 6 0 0 1 6-6h4a6 6 0 0 1 6 6v1'],
  gauche: ['M15 6l-6 6 6 6'],
  droite: ['M9 6l6 6-6 6']
};

@Component({
  selector: 'app-icone',
  standalone: true,
  template: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8"
      stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
      @for (d of traces(); track $index) { <path [attr.d]="d" /> }
    </svg>`,
  styles: [`:host { display: inline-flex; width: 1.25em; height: 1.25em; flex: none } svg { width: 100%; height: 100% }`]
})
export class IconeComponent {
  readonly nom = input.required<string>();
  readonly traces = computed(() => TRACES[this.nom()] ?? []);
}
