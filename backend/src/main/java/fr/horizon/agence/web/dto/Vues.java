package fr.horizon.agence.web.dto;

import fr.horizon.agence.domain.Bien;
import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Contrat;
import fr.horizon.agence.domain.Journal;
import fr.horizon.agence.domain.Notification;
import fr.horizon.agence.domain.Offre;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.domain.StatutVisite;
import fr.horizon.agence.domain.TypeBien;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.domain.Visite;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public final class Vues {

    private Vues() {
    }

    public record UtilisateurResume(Long id, String email, String prenom, String nom, String telephone,
                                    Role role, boolean actif, LocalDateTime creeLe) {
        public static UtilisateurResume de(Utilisateur u) {
            return new UtilisateurResume(u.getId(), u.getEmail(), u.getPrenom(), u.getNom(), u.getTelephone(),
                    u.getRole(), u.isActif(), u.getCreeLe());
        }
    }

    public record SessionReponse(String jeton, UtilisateurResume profil) {
    }

    public record BienReponse(Long id, String reference, String titre, String description, TypeBien type,
                              StatutBien statut, String adresse, String codePostal, String ville,
                              BigDecimal surface, int pieces, int chambres, BigDecimal prix, String dpe,
                              Integer anneeConstruction, Long agentId, String agentNom,
                              LocalDateTime creeLe, LocalDateTime modifieLe) {
        public static BienReponse de(Bien b) {
            return new BienReponse(b.getId(), b.getReference(), b.getTitre(), b.getDescription(), b.getType(),
                    b.getStatut(), b.getAdresse(), b.getCodePostal(), b.getVille(), b.getSurface(), b.getPieces(),
                    b.getChambres(), b.getPrix(), b.getDpe(), b.getAnneeConstruction(), b.getAgent().getId(),
                    b.getAgent().nomComplet(), b.getCreeLe(), b.getModifieLe());
        }
    }

    public record ClientReponse(Long id, String prenom, String nom, String email, String telephone, TypeClient type,
                                String notes, Long compteId, Long agentId, String agentNom, LocalDateTime creeLe) {
        public static ClientReponse de(Client c) {
            return new ClientReponse(c.getId(), c.getPrenom(), c.getNom(), c.getEmail(), c.getTelephone(), c.getType(),
                    c.getNotes(), c.getCompte() == null ? null : c.getCompte().getId(),
                    c.getAgentReferent() == null ? null : c.getAgentReferent().getId(),
                    c.getAgentReferent() == null ? null : c.getAgentReferent().nomComplet(), c.getCreeLe());
        }
    }

    public record VisiteReponse(Long id, Long bienId, String bienReference, String bienTitre, Long clientId,
                                String clientNom, Long agentId, String agentNom, LocalDateTime dateHeure,
                                StatutVisite statut, String commentaire, String compteRendu, String motif,
                                LocalDateTime creeLe) {
        public static VisiteReponse de(Visite v) {
            return new VisiteReponse(v.getId(), v.getBien().getId(), v.getBien().getReference(), v.getBien().getTitre(),
                    v.getClient().getId(), v.getClient().nomComplet(), v.getAgent().getId(), v.getAgent().nomComplet(),
                    v.getDateHeure(), v.getStatut(), v.getCommentaire(), v.getCompteRendu(), v.getMotif(), v.getCreeLe());
        }
    }

    public record OffreReponse(Long id, Long bienId, String bienReference, String bienTitre, BigDecimal prixAffiche,
                               Long clientId, String clientNom, BigDecimal montant, BigDecimal montantContre,
                               StatutOffre statut, String message, String motif, LocalDate dateExpiration,
                               LocalDateTime creeLe) {
        public static OffreReponse de(Offre o) {
            return new OffreReponse(o.getId(), o.getBien().getId(), o.getBien().getReference(), o.getBien().getTitre(),
                    o.getBien().getPrix(), o.getClient().getId(), o.getClient().nomComplet(), o.getMontant(),
                    o.getMontantContre(), o.getStatut(), o.getMessage(), o.getMotif(), o.getDateExpiration(),
                    o.getCreeLe());
        }
    }

    public record ContratReponse(Long id, String reference, Long offreId, Long bienId, String bienReference,
                                 String bienTitre, Long clientId, String clientNom, Long agentId, String agentNom,
                                 StatutContrat statut, BigDecimal prixFinal, String conditions,
                                 LocalDate dateSignature, String motif, LocalDateTime creeLe) {
        public static ContratReponse de(Contrat c) {
            return new ContratReponse(c.getId(), c.getReference(), c.getOffre().getId(), c.getBien().getId(),
                    c.getBien().getReference(), c.getBien().getTitre(), c.getClient().getId(), c.getClient().nomComplet(),
                    c.getAgent().getId(), c.getAgent().nomComplet(), c.getStatut(), c.getPrixFinal(), c.getConditions(),
                    c.getDateSignature(), c.getMotif(), c.getCreeLe());
        }
    }

    public record NotificationReponse(Long id, TypeNotification type, String titre, String message, boolean lue,
                                      LocalDateTime creeLe) {
        public static NotificationReponse de(Notification n) {
            return new NotificationReponse(n.getId(), n.getType(), n.getTitre(), n.getMessage(), n.isLue(), n.getCreeLe());
        }
    }

    public record JournalReponse(Long id, String action, String cibleType, Long cibleId, String detail,
                                 String auteurNom, LocalDateTime creeLe) {
        public static JournalReponse de(Journal j) {
            return new JournalReponse(j.getId(), j.getAction(), j.getCibleType(), j.getCibleId(), j.getDetail(),
                    j.getAuteur() == null ? "Système" : j.getAuteur().nomComplet(), j.getCreeLe());
        }
    }

    public record Indicateur(String libelle, String valeur) {
    }

    public record Point(String label, long valeur) {
    }

    public record Graphique(String titre, List<Point> points) {
    }

    public record Raccourci(String libelle, String route) {
    }

    public record DashboardReponse(String prenom, Role role, List<Indicateur> indicateurs, Graphique graphique,
                                   List<Raccourci> raccourcis) {
    }
}
