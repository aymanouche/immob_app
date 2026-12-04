export const TYPE_BIEN: Record<string, string> = {
  APPARTEMENT: 'Appartement',
  MAISON: 'Maison',
  STUDIO: 'Studio',
  LOFT: 'Loft',
  LOCAL: 'Local',
  TERRAIN: 'Terrain'
};

export const STATUT_BIEN: Record<string, string> = {
  BROUILLON: 'Brouillon',
  PUBLIE: 'Publié',
  SOUS_OFFRE: 'Sous offre',
  COMPROMIS: 'Compromis',
  VENDU: 'Vendu',
  RETIRE: 'Retiré'
};

export const STATUT_VISITE: Record<string, string> = {
  DEMANDEE: 'Demandée',
  CONFIRMEE: 'Confirmée',
  REALISEE: 'Réalisée',
  ANNULEE: 'Annulée',
  NON_PRESENTEE: 'Non présentée'
};

export const STATUT_OFFRE: Record<string, string> = {
  SOUMISE: 'Soumise',
  EN_ETUDE: 'En étude',
  CONTRE_PROPOSITION: 'Contre-proposition',
  ACCEPTEE: 'Acceptée',
  REFUSEE: 'Refusée'
};

export const STATUT_CONTRAT: Record<string, string> = {
  BROUILLON: 'Brouillon',
  EN_SIGNATURE: 'En signature',
  SIGNE: 'Signé',
  ANNULE: 'Annulé'
};

export const ROLE: Record<string, string> = {
  ADMIN: 'Administrateur',
  AGENT: 'Agent',
  CLIENT: 'Client'
};

export function euros(valeur: number | null | undefined): string {
  if (valeur === null || valeur === undefined) {
    return '—';
  }
  return new Intl.NumberFormat('fr-FR', { style: 'currency', currency: 'EUR', maximumFractionDigits: 0 }).format(valeur);
}

export function quand(iso: string | null | undefined): string {
  if (!iso) {
    return '—';
  }
  const date = new Date(iso);
  return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: iso.includes('T') ? 'short' : undefined }).format(date);
}
