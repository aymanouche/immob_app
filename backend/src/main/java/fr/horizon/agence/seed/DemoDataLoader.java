package fr.horizon.agence.seed;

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
import fr.horizon.agence.repo.BienRepository;
import fr.horizon.agence.repo.ClientRepository;
import fr.horizon.agence.repo.ContratRepository;
import fr.horizon.agence.repo.JournalRepository;
import fr.horizon.agence.repo.NotificationRepository;
import fr.horizon.agence.repo.OffreRepository;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.repo.VisiteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!test")
public class DemoDataLoader implements CommandLineRunner {

    private final UtilisateurRepository utilisateurs;
    private final ClientRepository clients;
    private final BienRepository biens;
    private final VisiteRepository visites;
    private final OffreRepository offres;
    private final ContratRepository contrats;
    private final NotificationRepository notifications;
    private final JournalRepository journaux;
    private final PasswordEncoder encoder;

    public DemoDataLoader(UtilisateurRepository utilisateurs, ClientRepository clients, BienRepository biens,
                          VisiteRepository visites, OffreRepository offres, ContratRepository contrats,
                          NotificationRepository notifications, JournalRepository journaux, PasswordEncoder encoder) {
        this.utilisateurs = utilisateurs;
        this.clients = clients;
        this.biens = biens;
        this.visites = visites;
        this.offres = offres;
        this.contrats = contrats;
        this.notifications = notifications;
        this.journaux = journaux;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (utilisateurs.count() > 0) {
            return;
        }
        Utilisateur helene = compte("helene.caron@horizon-lyon.fr", "Horizon#2026", "Hélène", "Caron", "04 78 00 14 14", Role.ADMIN);
        Utilisateur camille = compte("camille.martin@horizon-lyon.fr", "Agent#2026", "Camille", "Martin", "06 18 44 20 11", Role.AGENT);
        Utilisateur julien = compte("julien.bernard@horizon-lyon.fr", "Agent#2026", "Julien", "Bernard", "06 22 90 17 43", Role.AGENT);
        Utilisateur inesCompte = compte("ines.dupont@horizon-lyon.fr", "Client#2026", "Inès", "Dupont", "06 11 28 40 55", Role.CLIENT);
        Utilisateur marcCompte = compte("marc.morel@horizon-lyon.fr", "Client#2026", "Marc", "Morel", "06 73 02 19 88", Role.CLIENT);

        Client ines = dossier("Inès", "Dupont", inesCompte.getEmail(), "06 11 28 40 55", TypeClient.ACHETEUR, camille, inesCompte,
                "Cherche un 3 pièces lumineux, Croix-Rousse ou 6e. Budget autour de 400 000 €.");
        Client marc = dossier("Marc", "Morel", marcCompte.getEmail(), "06 73 02 19 88", TypeClient.ACHETEUR, julien, marcCompte,
                "Vient de Villeurbanne. Veut une maison avec jardin, peut aller jusqu'à Caluire.");
        Client sophie = dossier("Sophie", "Lambert", "sophie.lambert@mail.fr", "06 45 77 01 29", TypeClient.VENDEUR, camille, null,
                "Vend la maison de famille à Sainte-Foy. Pas de compte sur l'application.");

        Bien croix = bien("HZ-2026-1001", "Appartement traversant, pentes de la Croix-Rousse",
                "Troisième étage sans vis-à-vis, parquet d'origine et cuisine refaite en 2022. Cave en sous-sol. Proche métro Croix-Rousse.",
                TypeBien.APPARTEMENT, StatutBien.PUBLIE, "18 montée de la Grande Côte", "69001", "Lyon",
                "68.00", 3, 2, "385000", "C", 1890, camille);
        Bien caluire = bien("HZ-2026-1002", "Maison de ville avec jardin, Caluire",
                "Séjour ouvrant sur un jardin arboré, quatre chambres et garage double. Toiture revue en 2019, chaudière gaz récente.",
                TypeBien.MAISON, StatutBien.PUBLIE, "7 chemin de la Caille", "69300", "Caluire-et-Cuire",
                "140.00", 6, 4, "890000", "D", 1934, julien);
        Bien studio = bien("HZ-2026-1003", "Studio meublé, Guillotière",
                "Idéal premier achat ou locatif. Immeuble calme côté cour, à huit minutes à pied de la place Gabriel-Péri.",
                TypeBien.STUDIO, StatutBien.PUBLIE, "42 rue de Marseille", "69007", "Lyon",
                "24.50", 1, 1, "179000", "E", 1968, camille);
        Bien loft = bien("HZ-2026-1004", "Loft en étage, Confluence",
                "Ancien atelier repris en 2016, hauteur sous plafond de 3,40 m, terrasse plein sud. Une offre est déjà retenue.",
                TypeBien.LOFT, StatutBien.SOUS_OFFRE, "5 cours Charlemagne", "69002", "Lyon",
                "92.00", 3, 2, "620000", "B", 2016, julien);
        Bien sainteFoy = bien("HZ-2026-1005", "Maison familiale, Sainte-Foy-lès-Lyon",
                "Bien de Sophie Lambert. Jardin clos, cheminée et dépendances. Compromis en cours de signature.",
                TypeBien.MAISON, StatutBien.COMPROMIS, "11 rue des Fossés", "69110", "Sainte-Foy-lès-Lyon",
                "112.00", 5, 3, "540000", "D", 1924, camille);
        bien("HZ-2026-1006", "Deux pièces à finir, Part-Dieu",
                "Brouillon : photos à reprendre, diagnostics en attente. Ne pas publier avant le DPE définitif.",
                TypeBien.APPARTEMENT, StatutBien.BROUILLON, "8 rue de la Villette", "69003", "Lyon",
                "45.00", 2, 1, "265000", null, 1972, camille);
        bien("HZ-2026-1007", "Local commercial, Gratte-Ciel",
                "Rez-de-chaussée avec vitrine sur la rue, réserve à l'arrière. Bail commercial non repris, murs libres.",
                TypeBien.LOCAL, StatutBien.PUBLIE, "27 avenue Henri-Barbusse", "69100", "Villeurbanne",
                "80.00", 2, 0, "310000", "C", 1955, julien);
        Bien vieuxLyon = bien("HZ-2026-1008", "Appartement Renaissance, Vieux-Lyon",
                "Deuxième étage d'un immeuble classé, tomettes et moulures. Vente signée, conservé au catalogue comme référence.",
                TypeBien.APPARTEMENT, StatutBien.VENDU, "4 rue Saint-Jean", "69005", "Lyon",
                "58.00", 3, 2, "475000", "E", 1510, camille);
        bien("HZ-2026-1009", "Terrain constructible, Monts d'Or",
                "Parcelle retirée de la vente à la demande du propriétaire. Viabilisation en bordure de voie.",
                TypeBien.TERRAIN, StatutBien.RETIRE, "chemin du Mont-Thou", "69270", "Saint-Romain-au-Mont-d'Or",
                "800.00", 0, 0, "250000", null, null, julien);
        Bien tassin = bien("HZ-2026-1010", "Maison années 30, Tassin",
                "Toiture refaite, trois chambres à l'étage et bureau au rez-de-chaussée. Offre de Marc Morel en cours d'étude.",
                TypeBien.MAISON, StatutBien.PUBLIE, "22 rue de la République", "69160", "Tassin-la-Demi-Lune",
                "128.00", 5, 3, "720000", "C", 1932, camille);

        visite(croix, ines, camille, LocalDateTime.now().plusDays(3).withHour(10).withMinute(30),
                StatutVisite.DEMANDEE, "Disponible en fin de matinée.", null, null);
        visite(caluire, marc, julien, LocalDateTime.now().plusDays(5).withHour(14).withMinute(0),
                StatutVisite.CONFIRMEE, "Le client vient avec son conjoint.", null, null);
        visite(studio, ines, camille, LocalDateTime.now().minusDays(12).withHour(11).withMinute(0),
                StatutVisite.REALISEE, null, "Bien correspondant au budget. Inès hésite à cause de la cour peu lumineuse.", null);
        visite(sainteFoy, ines, camille, LocalDateTime.now().minusDays(40).withHour(16).withMinute(0),
                StatutVisite.REALISEE, null, "Visite concluante. Offre déposée le lendemain.", null);

        for (int mois = 5; mois >= 1; mois--) {
            visite(studio, marc, camille, LocalDateTime.now().minusMonths(mois).withDayOfMonth(8).withHour(9).withMinute(30),
                    StatutVisite.REALISEE, null, "Visite de suivi locatif, sans suite.", null);
            visite(caluire, ines, julien, LocalDateTime.now().minusMonths(mois).withDayOfMonth(18).withHour(15).withMinute(0),
                    StatutVisite.REALISEE, null, "Créneau tenu. Le jardin a plu, le prix a freiné.", null);
        }

        Offre offreLoft = offre(loft, marc, new BigDecimal("595000"), null, StatutOffre.ACCEPTEE,
                "Apport de 180 000 €, prêt déjà accordé de principe.", null, LocalDate.now().plusDays(20));
        Offre offreSainteFoy = offre(sainteFoy, ines, new BigDecimal("525000"), null, StatutOffre.ACCEPTEE,
                "Offre après visite. Clause suspensive de prêt.", null, LocalDate.now().plusDays(15));
        Offre offreVieux = offre(vieuxLyon, ines, new BigDecimal("468000"), null, StatutOffre.ACCEPTEE,
                "Acquisition signée.", null, LocalDate.now().minusDays(5));
        offre(tassin, marc, new BigDecimal("690000"), null, StatutOffre.EN_ETUDE,
                "On peut monter un peu si la chaudière est récente.", null, LocalDate.now().plusDays(25));
        offre(croix, ines, new BigDecimal("360000"), new BigDecimal("375000"), StatutOffre.CONTRE_PROPOSITION,
                "Premier budget, négociable.", null, LocalDate.now().plusDays(18));

        contrat("CT-2026-1004", offreLoft, loft, marc, julien, StatutContrat.BROUILLON, new BigDecimal("595000"), null, null);
        contrat("CT-2026-1005", offreSainteFoy, sainteFoy, ines, camille, StatutContrat.EN_SIGNATURE, new BigDecimal("525000"), null, null);
        contrat("CT-2026-1008", offreVieux, vieuxLyon, ines, camille, StatutContrat.SIGNE, new BigDecimal("468000"),
                LocalDate.now().minusDays(20), null);

        notifier(camille, TypeNotification.VISITE, "Visite demandée",
                "Inès Dupont souhaite visiter HZ-2026-1001, Croix-Rousse.");
        notifier(inesCompte, TypeNotification.OFFRE, "Contre-proposition",
                "Camille Martin propose 375 000 € pour l'appartement de la Croix-Rousse.");
        notifier(inesCompte, TypeNotification.CONTRAT, "Compromis à signer",
                "CT-2026-1005 est prêt pour la maison de Sainte-Foy-lès-Lyon.");
        notifier(marcCompte, TypeNotification.OFFRE, "Offre acceptée",
                "Votre offre sur le loft Confluence est retenue. Le compromis CT-2026-1004 est en préparation.");

        journal(camille, "PUBLICATION_BIEN", "BIEN", croix.getId(), "HZ-2026-1001 est publié");
        journal(julien, "ACCEPTATION_OFFRE", "OFFRE", offreLoft.getId(), "HZ-2026-1004 retenu à 595000 €");
        journal(helene, "CREATION_COMPTE", "UTILISATEUR", inesCompte.getId(), "Compte CLIENT créé pour ines.dupont@horizon-lyon.fr");
    }

    private Utilisateur compte(String email, String motDePasse, String prenom, String nom, String telephone, Role role) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setEmail(email);
        utilisateur.setMotDePasse(encoder.encode(motDePasse));
        utilisateur.setPrenom(prenom);
        utilisateur.setNom(nom);
        utilisateur.setTelephone(telephone);
        utilisateur.setRole(role);
        utilisateur.setActif(true);
        return utilisateurs.save(utilisateur);
    }

    private Client dossier(String prenom, String nom, String email, String telephone, TypeClient type,
                           Utilisateur agent, Utilisateur compte, String notes) {
        Client client = new Client();
        client.setPrenom(prenom);
        client.setNom(nom);
        client.setEmail(email);
        client.setTelephone(telephone);
        client.setType(type);
        client.setAgentReferent(agent);
        client.setCompte(compte);
        client.setNotes(notes);
        return clients.save(client);
    }

    private Bien bien(String reference, String titre, String description, TypeBien type, StatutBien statut,
                      String adresse, String codePostal, String ville, String surface, int pieces, int chambres,
                      String prix, String dpe, Integer annee, Utilisateur agent) {
        Bien bien = new Bien();
        bien.setReference(reference);
        bien.setTitre(titre);
        bien.setDescription(description);
        bien.setType(type);
        bien.setStatut(statut);
        bien.setAdresse(adresse);
        bien.setCodePostal(codePostal);
        bien.setVille(ville);
        bien.setSurface(new BigDecimal(surface));
        bien.setPieces(pieces);
        bien.setChambres(chambres);
        bien.setPrix(new BigDecimal(prix));
        bien.setDpe(dpe);
        bien.setAnneeConstruction(annee);
        bien.setAgent(agent);
        return biens.save(bien);
    }

    private void visite(Bien bien, Client client, Utilisateur agent, LocalDateTime date, StatutVisite statut,
                        String commentaire, String compteRendu, String motif) {
        Visite visite = new Visite();
        visite.setBien(bien);
        visite.setClient(client);
        visite.setAgent(agent);
        visite.setDateHeure(date);
        visite.setStatut(statut);
        visite.setCommentaire(commentaire);
        visite.setCompteRendu(compteRendu);
        visite.setMotif(motif);
        visites.save(visite);
    }

    private Offre offre(Bien bien, Client client, BigDecimal montant, BigDecimal contre, StatutOffre statut,
                        String message, String motif, LocalDate expiration) {
        Offre offre = new Offre();
        offre.setBien(bien);
        offre.setClient(client);
        offre.setMontant(montant);
        offre.setMontantContre(contre);
        offre.setStatut(statut);
        offre.setMessage(message);
        offre.setMotif(motif);
        offre.setDateExpiration(expiration);
        return offres.save(offre);
    }

    private void contrat(String reference, Offre offre, Bien bien, Client client, Utilisateur agent,
                         StatutContrat statut, BigDecimal prix, LocalDate signature, String motif) {
        Contrat contrat = new Contrat();
        contrat.setReference(reference);
        contrat.setOffre(offre);
        contrat.setBien(bien);
        contrat.setClient(client);
        contrat.setAgent(agent);
        contrat.setStatut(statut);
        contrat.setPrixFinal(prix);
        contrat.setDateSignature(signature);
        contrat.setMotif(motif);
        contrat.setConditions("Compromis de vente. Obtention du financement sous 45 jours. Dépôt de garantie de 5 % à la signature.");
        contrats.save(contrat);
    }

    private void notifier(Utilisateur destinataire, TypeNotification type, String titre, String message) {
        Notification notification = new Notification();
        notification.setDestinataire(destinataire);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);
        notifications.save(notification);
    }

    private void journal(Utilisateur auteur, String action, String cible, Long id, String detail) {
        Journal journal = new Journal();
        journal.setAuteur(auteur);
        journal.setAction(action);
        journal.setCibleType(cible);
        journal.setCibleId(id);
        journal.setDetail(detail);
        journaux.save(journal);
    }
}
