import { TypeBien } from './models';

/**
 * Photos des annonces de démonstration (références du jeu de données).
 * Pour une vraie annonce, mettre l'URL de la photo ici : si elle est absente ou ne se charge pas
 * (hors ligne, lien cassé), une illustration cohérente avec le type de bien est affichée à la place.
 */
const PHOTOS: Record<string, string> = {
  'HZ-2026-1001': 'photo-1600607687939-ce8a6c25118c',
  'HZ-2026-1002': 'photo-1613977257363-707ba9348227',
  'HZ-2026-1003': 'photo-1522708323590-d24dbb6b0267',
  'HZ-2026-1004': 'photo-1600210492486-724fe5c67fb0',
  'HZ-2026-1005': 'photo-1600585154340-be6161a56a0c',
  'HZ-2026-1006': 'photo-1600566753086-00f18fb6b3ea',
  'HZ-2026-1007': 'photo-1497366754035-f200968a6e72',
  'HZ-2026-1008': 'photo-1600607687920-4e2a09cf159d',
  'HZ-2026-1009': 'photo-1500382017468-9049fed747ef',
  'HZ-2026-1010': 'photo-1600047509807-ba8f99d2cdde'
};

const FOND = '#e9efe6';

function enveloppe(corps: string, ciel1: string, ciel2: string): string {
  const svg =
    `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 600 400"><defs>` +
    `<linearGradient id="c" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="${ciel1}"/><stop offset="1" stop-color="${ciel2}"/></linearGradient></defs>` +
    `<rect width="600" height="400" fill="url(#c)"/>` +
    `<circle cx="508" cy="82" r="34" fill="#f4e6b8" opacity=".9"/>` +
    `<rect y="312" width="600" height="88" fill="#b9c8b2"/><rect y="312" width="600" height="6" fill="#a7b89f"/>` +
    corps +
    `</svg>`;
  return 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(svg);
}

function fenetres(x: number, y: number, lignes: number, colonnes: number, l: number, h: number, ecart: number): string {
  let sortie = '';
  for (let r = 0; r < lignes; r++) {
    for (let c = 0; c < colonnes; c++) {
      sortie += `<rect x="${x + c * (l + ecart)}" y="${y + r * (h + ecart)}" width="${l}" height="${h}" rx="3" fill="#dbe6f2"/>`;
    }
  }
  return sortie;
}

export function illustration(type: TypeBien | string): string {
  switch (type) {
    case 'MAISON':
      return enveloppe(
        `<polygon points="150,200 300,100 450,200" fill="#0e1b33"/><rect x="170" y="200" width="260" height="112" fill="#f6f3ec"/>` +
          `<rect x="275" y="238" width="52" height="74" rx="4" fill="#5f7d5c"/>` +
          fenetres(194, 226, 1, 1, 52, 44, 0) + fenetres(354, 226, 1, 1, 52, 44, 0) +
          `<circle cx="96" cy="262" r="38" fill="#7d9a7a"/><rect x="92" y="290" width="8" height="24" fill="#6b5b4a"/>`,
        '#cfe0ee', '#eef3f0');
    case 'STUDIO':
      return enveloppe(
        `<rect x="190" y="150" width="220" height="162" fill="#f6f3ec"/><rect x="190" y="136" width="220" height="14" fill="#0e1b33"/>` +
          `<rect x="214" y="176" width="110" height="82" rx="4" fill="#dbe6f2"/><rect x="342" y="176" width="44" height="136" rx="4" fill="#5f7d5c"/>` +
          `<rect x="206" y="268" width="128" height="8" rx="3" fill="#8fa98b"/>`,
        '#d9e6ee', '#f0f3ef');
    case 'LOFT':
      return enveloppe(
        `<rect x="110" y="130" width="380" height="182" fill="#16294a"/><rect x="110" y="116" width="380" height="14" fill="#0e1b33"/>` +
          [0, 1, 2].map((i) => `<path d="M${142 + i * 112} 290 v-80 a34 34 0 0 1 68 0 v80z" fill="#dbe6f2"/>`).join('') +
          `<rect x="110" y="296" width="380" height="16" fill="#0e1b33"/>`,
        '#c9d9e8', '#eef2f1');
    case 'LOCAL':
      return enveloppe(
        `<rect x="120" y="150" width="360" height="162" fill="#f6f3ec"/>` +
          [0, 1, 2, 3, 4, 5].map((i) => `<rect x="${120 + i * 60}" y="150" width="60" height="38" fill="${i % 2 ? '#8fa98b' : '#0e1b33'}"/>`).join('') +
          `<rect x="146" y="210" width="190" height="102" rx="4" fill="#dbe6f2"/><rect x="368" y="210" width="78" height="102" rx="4" fill="#5f7d5c"/>`,
        '#d4e2ec', '#f1f3ee');
    case 'TERRAIN':
      return enveloppe(
        `<path d="M0 312 Q150 262 300 296 T600 270 V400 H0z" fill="#a9bd9f"/>` +
          [60, 150, 240, 330, 420, 510].map((x) => `<rect x="${x}" y="290" width="6" height="44" fill="#8b7a63"/>`).join('') +
          `<rect x="40" y="300" width="520" height="5" fill="#8b7a63"/><rect x="40" y="318" width="520" height="5" fill="#8b7a63"/>`,
        '#d6e5ee', '#f3f4ee');
    default:
      return enveloppe(
        `<rect x="200" y="96" width="200" height="216" fill="#f6f3ec"/><rect x="200" y="84" width="200" height="12" fill="#0e1b33"/>` +
          fenetres(220, 116, 4, 3, 36, 30, 14) + `<rect x="282" y="262" width="36" height="50" fill="#5f7d5c"/>` +
          `<rect x="120" y="190" width="70" height="122" fill="#e1e7dd"/><rect x="410" y="170" width="70" height="142" fill="#e1e7dd"/>`,
        '#cfdeea', '#eff2ee');
  }
}

export function visuelBien(reference: string, type: TypeBien | string): string {
  const id = PHOTOS[reference];
  return id ? `https://images.unsplash.com/${id}?auto=format&fit=crop&w=1000&q=80` : illustration(type);
}

/** À brancher sur (error) : remplace une photo introuvable par l'illustration du type. */
export function photoDeSecours(evenement: Event, type: TypeBien | string): void {
  const image = evenement.target as HTMLImageElement;
  if (image.dataset['secours'] !== '1') {
    image.dataset['secours'] = '1';
    image.src = illustration(type);
  }
}

export const FOND_PHOTO = FOND;
