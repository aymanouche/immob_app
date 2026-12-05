import { Component, computed, input } from '@angular/core';

export interface PointGraphique {
  label: string;
  valeur: number;
}

/** Graphique SVG sans dépendance : barres ou courbe avec aire. */
@Component({
  selector: 'app-graphique',
  standalone: true,
  template: `
    <svg [attr.viewBox]="'0 0 ' + L + ' ' + H" class="graphique" role="img" [attr.aria-label]="titre()">
      @for (g of grille(); track g.y) {
        <line [attr.x1]="gauche" [attr.x2]="L - 8" [attr.y1]="g.y" [attr.y2]="g.y" class="g-trait" />
        <text [attr.x]="gauche - 8" [attr.y]="g.y + 4" text-anchor="end" class="g-axe">{{ g.texte }}</text>
      }
      @if (type() === 'barres') {
        @for (b of barres(); track b.label) {
          <rect [attr.x]="b.x" [attr.y]="b.y" [attr.width]="b.l" [attr.height]="b.h" rx="6" class="g-barre" />
        }
      } @else {
        @if (courbe().ligne) {
          <path [attr.d]="courbe().aire" class="g-aire" />
          <path [attr.d]="courbe().ligne" class="g-ligne" />
          @for (p of courbe().points; track p.label) {
            <circle [attr.cx]="p.x" [attr.cy]="p.y" r="4" class="g-point" />
          }
        }
      }
      @for (e of etiquettes(); track e.label) {
        <text [attr.x]="e.x" [attr.y]="H - 8" text-anchor="middle" class="g-axe">{{ e.label }}</text>
      }
    </svg>
    @if (!aDesDonnees()) {
      <p class="g-vide">Pas encore assez de données pour ce graphique.</p>
    }
  `,
  styles: [`
    :host { display: block }
    .graphique { width: 100%; height: auto; display: block }
    .g-trait { stroke: var(--trait); stroke-dasharray: 3 5 }
    .g-axe { fill: var(--discret); font-size: 11px; font-family: inherit }
    .g-barre { fill: var(--sauge) }
    .g-barre:hover { fill: var(--sauge-fonce) }
    .g-ligne { fill: none; stroke: var(--nuit-clair); stroke-width: 3; stroke-linejoin: round; stroke-linecap: round }
    .g-aire { fill: var(--nuit-clair); opacity: .09 }
    .g-point { fill: #fff; stroke: var(--nuit-clair); stroke-width: 2.5 }
    .g-vide { margin: .4rem 0 0; color: var(--discret); font-size: .85rem; text-align: center }
  `]
})
export class GraphiqueComponent {
  readonly donnees = input.required<PointGraphique[]>();
  readonly type = input<'barres' | 'courbe'>('barres');
  readonly titre = input('Graphique');
  readonly format = input<(n: number) => string>((n) => String(n));

  readonly L = 560;
  readonly H = 230;
  readonly gauche = 64;
  private readonly haut = 16;
  private readonly bas = 34;

  readonly aDesDonnees = computed(() => this.donnees().some((d) => d.valeur > 0));

  private readonly max = computed(() => {
    const plus = Math.max(0, ...this.donnees().map((d) => d.valeur));
    if (plus <= 0) {
      return 1;
    }
    const echelle = Math.pow(10, Math.floor(Math.log10(plus)));
    return Math.ceil(plus / echelle) * echelle;
  });

  private y(valeur: number): number {
    const zone = this.H - this.haut - this.bas;
    return this.haut + zone - (valeur / this.max()) * zone;
  }

  readonly grille = computed(() =>
    [0, 0.25, 0.5, 0.75, 1].map((f) => ({ y: this.y(this.max() * f), texte: this.format()(this.max() * f) }))
  );

  private pas = computed(() => (this.L - this.gauche - 8) / Math.max(1, this.donnees().length));

  readonly barres = computed(() => {
    const pas = this.pas();
    const largeur = Math.min(46, pas * 0.56);
    return this.donnees().map((d, i) => {
      const y = this.y(d.valeur);
      return { label: d.label, x: this.gauche + pas * i + (pas - largeur) / 2, l: largeur, y, h: Math.max(this.y(0) - y, d.valeur > 0 ? 3 : 0) };
    });
  });

  readonly etiquettes = computed(() => {
    const pas = this.pas();
    return this.donnees().map((d, i) => ({ label: d.label, x: this.gauche + pas * i + pas / 2 }));
  });

  readonly courbe = computed(() => {
    const pas = this.pas();
    const points = this.donnees().map((d, i) => ({ label: d.label, x: this.gauche + pas * i + pas / 2, y: this.y(d.valeur) }));
    if (points.length < 2) {
      return { ligne: '', aire: '', points };
    }
    const ligne = points.map((p, i) => `${i === 0 ? 'M' : 'L'}${p.x.toFixed(1)} ${p.y.toFixed(1)}`).join(' ');
    const base = this.y(0);
    const aire = `${ligne} L${points[points.length - 1].x.toFixed(1)} ${base} L${points[0].x.toFixed(1)} ${base} Z`;
    return { ligne, aire, points };
  });
}
