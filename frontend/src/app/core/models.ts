export type Role = 'ADMIN' | 'AGENT' | 'CLIENT';
export type TypeBien = 'APPARTEMENT' | 'MAISON' | 'STUDIO' | 'LOFT' | 'LOCAL' | 'TERRAIN';
export type StatutBien = 'BROUILLON' | 'PUBLIE' | 'SOUS_OFFRE' | 'COMPROMIS' | 'VENDU' | 'RETIRE';
export type StatutVisite = 'DEMANDEE' | 'CONFIRMEE' | 'REALISEE' | 'ANNULEE' | 'NON_PRESENTEE';
export type StatutOffre = 'SOUMISE' | 'EN_ETUDE' | 'CONTRE_PROPOSITION' | 'ACCEPTEE' | 'REFUSEE';
export type StatutContrat = 'BROUILLON' | 'EN_SIGNATURE' | 'SIGNE' | 'ANNULE';
export type TypeClient = 'ACHETEUR' | 'VENDEUR';

export interface Page<T> {
  contenu: T[];
  page: number;
  taille: number;
  totalElements: number;
  totalPages: number;
}

export interface Profil {
  id: number;
  email: string;
  prenom: string;
  nom: string;
  telephone: string | null;
  role: Role;
  actif: boolean;
  creeLe: string;
}

export interface Session {
  jeton: string;
  profil: Profil;
}

export interface Bien {
  id: number;
  reference: string;
  titre: string;
  description: string;
  type: TypeBien;
  statut: StatutBien;
  adresse: string;
  codePostal: string;
  ville: string;
  surface: number;
  pieces: number;
  chambres: number;
  prix: number;
  dpe: string | null;
  anneeConstruction: number | null;
  agentId: number;
  agentNom: string;
  creeLe: string;
  modifieLe: string;
}

export interface DossierClient {
  id: number;
  prenom: string;
  nom: string;
  email: string;
  telephone: string | null;
  type: TypeClient;
  notes: string | null;
  compteId: number | null;
  agentId: number | null;
  agentNom: string | null;
  creeLe: string;
}

export interface Visite {
  id: number;
  bienId: number;
  bienReference: string;
  bienTitre: string;
  clientId: number;
  clientNom: string;
  agentId: number;
  agentNom: string;
  dateHeure: string;
  statut: StatutVisite;
  commentaire: string | null;
  compteRendu: string | null;
  motif: string | null;
  creeLe: string;
}

export interface Offre {
  id: number;
  bienId: number;
  bienReference: string;
  bienTitre: string;
  prixAffiche: number;
  clientId: number;
  clientNom: string;
  montant: number;
  montantContre: number | null;
  statut: StatutOffre;
  message: string | null;
  motif: string | null;
  dateExpiration: string;
  creeLe: string;
}

export interface Contrat {
  id: number;
  reference: string;
  offreId: number;
  bienId: number;
  bienReference: string;
  bienTitre: string;
  clientId: number;
  clientNom: string;
  agentId: number;
  agentNom: string;
  statut: StatutContrat;
  prixFinal: number;
  conditions: string | null;
  dateSignature: string | null;
  motif: string | null;
  creeLe: string;
}

export interface NotificationAgence {
  id: number;
  type: string;
  titre: string;
  message: string;
  lue: boolean;
  creeLe: string;
}

export interface LigneJournal {
  id: number;
  action: string;
  cibleType: string;
  cibleId: number | null;
  detail: string;
  auteurNom: string;
  creeLe: string;
}

export interface Dashboard {
  prenom: string;
  role: Role;
  indicateurs: { libelle: string; valeur: string }[];
  graphique: { titre: string; points: { label: string; valeur: number }[] };
  raccourcis: { libelle: string; route: string }[];
}

export interface ErreurApi {
  message?: string;
  champs?: Record<string, string>;
}
