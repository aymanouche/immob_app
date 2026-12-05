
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

    public DemoDataLoader(
            UtilisateurRepository utilisateurs,
            ClientRepository clients,
            BienRepository biens,
            VisiteRepository visites,
            OffreRepository offres,
            ContratRepository contrats,
            NotificationRepository notifications,
            JournalRepository journaux,
            PasswordEncoder encoder) {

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

        // ---------------------------------------------------------------
        // 1. Comptes de démonstration (chaque compte est vérifié seul :
        //    un compte existant n'est ni recréé ni modifié)
        // ---------------------------------------------------------------
        Utilisateur admin = compte("admin@horizon.ma", "Horizon#2026", "Ahmed", "Amine", "06 61 11 22 33", Role.ADMIN);
        Utilisateur ayman = compte("ayman@horizon.ma", "Agent#2026", "Ayman", "Lebbar", "06 62 22 33 44", Role.AGENT);
        Utilisateur yassine = compte("yassine@horizon.ma", "Agent#2026", "Yassine", "Alaoui", "06 63 33 44 55", Role.AGENT);
        Utilisateur salmaCompte = compte("salma@horizon.ma", "Client#2026", "Salma", "Idrissi", "06 64 44 55 66", Role.CLIENT);
        Utilisateur amineCompte = compte("amine@horizon.ma", "Client#2026", "Amine", "Benali", "06 65 55 66 77", Role.CLIENT);

        // Les biens existent déjà : on ne recrée pas le reste des données.
        if (biens.count() > 0) {
            return;
        }

        // ---------------------------------------------------------------
        // 2. Dossiers clients
        // ---------------------------------------------------------------
        Client salma = dossier("Salma", "Idrissi", salmaCompte.getEmail(), "06 64 44 55 66", TypeClient.ACHETEUR, ayman, salmaCompte,
                "Cherche un appartement de trois chambres à Fès, secteur Route Immouzer ou Agdal. Budget autour de 1 000 000 DH.");
        Client amine = dossier("Amine", "Benali", amineCompte.getEmail(), "06 65 55 66 77", TypeClient.ACHETEUR, yassine, amineCompte,
                "Vit à Rabat. Souhaite une maison avec jardin ou un loft à Marrakech. Financement bancaire accordé.");
        Client khadija = dossier("Khadija", "Bennani", "khadija.bennani@mail.ma", "06 66 77 88 99", TypeClient.VENDEUR, yassine, null,
                "Met en vente une villa à Casablanca. Pas de compte sur l'application.");
        Client omar = dossier("Omar", "Tazi", "omar.tazi@mail.ma", "06 67 12 34 56", TypeClient.ACHETEUR, ayman, null,
                "Investisseur, cherche un bien locatif à Fès ou Meknès.");
        Client nadia = dossier("Nadia", "El Fassi", "nadia.elfassi@mail.ma", "06 68 23 45 67", TypeClient.VENDEUR, ayman, null,
                "Vend un appartement hérité à Rabat, quartier Hay Riad.");
        Client hamza = dossier("Hamza", "Chraibi", "hamza.chraibi@mail.ma", "06 69 34 56 78", TypeClient.ACHETEUR, ayman, null,
                "Premier achat dans la médina de Fès, petit budget.");
        Client imane = dossier("Imane", "Berrada", "imane.berrada@mail.ma", "06 70 45 67 89", TypeClient.ACHETEUR, yassine, null,
                "Cadre à Casablanca, cherche un trois-chambres à Racine ou Maârif.");
        Client soufiane = dossier("Soufiane", "Kabbaj", "soufiane.kabbaj@mail.ma", "06 71 56 78 90", TypeClient.ACHETEUR, yassine, null,
                "Recherche un appartement avec vue sur la mer à Tanger.");

        // ---------------------------------------------------------------
        // 3. Biens (prix en dirhams marocains, données fictives)
        // ---------------------------------------------------------------
        Bien immouzer = bien("HZ-2026-1001", "Appartement lumineux, Route Immouzer",
                "Appartement de trois chambres avec balcon, cuisine équipée et place de parking en sous-sol. Résidence sécurisée, commerces et écoles à proximité de la Route Immouzer.",
                TypeBien.APPARTEMENT, StatutBien.PUBLIE, "Résidence Al Wifaq, Route Immouzer", "30000", "Fès", "95.00", 4, 3, "960000", null, 2015, ayman);
        Bien villaHayRiad = bien("HZ-2026-1002", "Villa avec jardin, Hay Riad",
                "Villa familiale sur deux niveaux avec jardin arboré, cinq chambres, grand salon marocain et garage pour deux voitures. Quartier résidentiel calme.",
                TypeBien.MAISON, StatutBien.PUBLIE, "Lotissement Al Massira, Hay Riad", "30000", "Fès", "320.00", 8, 5, "3500000", null, 2008, ayman);
        Bien studioAgdal = bien("HZ-2026-1003", "Studio meublé, Agdal",
                "Studio rénové et meublé, idéal pour un premier achat ou un investissement locatif étudiant. Immeuble calme, proche des commerces et du tramway.",
                TypeBien.STUDIO, StatutBien.PUBLIE, "Avenue de France, Agdal", "10000", "Rabat", "35.00", 1, 1, "780000", null, 2012, ayman);
        Bien loftGueliz = bien("HZ-2026-1004", "Loft avec terrasse, Guéliz",
                "Loft contemporain avec terrasse ensoleillée, deux chambres et grandes baies vitrées. Résidence sécurisée à deux pas des commerces de Guéliz.",
                TypeBien.LOFT, StatutBien.SOUS_OFFRE, "Rue de la Liberté, Guéliz", "40000", "Marrakech", "92.00", 3, 2, "1800000", null, 2018, yassine);
        Bien villaRacine = bien("HZ-2026-1005", "Villa familiale, Californie",
                "Villa avec jardin privatif, salon spacieux, cinq chambres et dépendance. Le compromis est en cours de signature.",
                TypeBien.MAISON, StatutBien.COMPROMIS, "Rue des Orangers, Californie", "20000", "Casablanca", "320.00", 7, 5, "4200000", null, 2005, yassine);
        bien("HZ-2026-1006", "Appartement deux chambres à finir, Maârif",
                "Bien en préparation : photos et informations complémentaires à valider avant la publication de l'annonce.",
                TypeBien.APPARTEMENT, StatutBien.BROUILLON, "Boulevard Zerktouni, Maârif", "20000", "Casablanca", "72.00", 3, 2, "1250000", null, 1998, yassine);
        Bien localMalabata = bien("HZ-2026-1007", "Local commercial, Malabata",
                "Local commercial lumineux avec grande vitrine sur avenue passante et espace de réserve à l'arrière.",
                TypeBien.LOCAL, StatutBien.PUBLIE, "Avenue Mohammed VI, Malabata", "90000", "Tanger", "80.00", 2, 0, "1900000", null, 2010, yassine);
        Bien medina = bien("HZ-2026-1008", "Appartement rénové, Médina de Fès",
                "Appartement dans une maison traditionnelle entièrement rénovée, avec patio partagé et zelliges d'origine. Vendu.",
                TypeBien.APPARTEMENT, StatutBien.VENDU, "Derb El Miter, Médina", "30000", "Fès", "62.00", 3, 2, "640000", null, 1985, ayman);
        bien("HZ-2026-1009", "Terrain résidentiel, Targa",
                "Parcelle résidentielle dans un secteur en développement. Informations cadastrales à confirmer ; annonce retirée du catalogue.",
                TypeBien.TERRAIN, StatutBien.RETIRE, "Route de Casablanca, Targa", "40000", "Marrakech", "800.00", 0, 0, "1400000", null, null, yassine);
        Bien sefrou = bien("HZ-2026-1010", "Maison familiale, Route de Sefrou",
                "Maison de quatre chambres avec séjour familial, cour intérieure et terrasse. Proche des axes principaux de Fès.",
                TypeBien.MAISON, StatutBien.PUBLIE, "Route de Sefrou", "30000", "Fès", "180.00", 6, 4, "1850000", null, 2001, ayman);
        Bien hayRiadRabat = bien("HZ-2026-1011", "Appartement de standing, Hay Riad",
                "Appartement de quatre pièces dans une résidence récente avec ascenseur, parking et conciergerie, à Hay Riad.",
                TypeBien.APPARTEMENT, StatutBien.PUBLIE, "Avenue Mohammed Ben Abdallah, Hay Riad", "10000", "Rabat", "88.00", 4, 2, "1450000", null, 2019, ayman);
        Bien hamria = bien("HZ-2026-1012", "Maison avec patio, Hamria",
                "Maison de trois chambres organisée autour d'un patio, rénovée récemment, dans le quartier Hamria de Meknès.",
                TypeBien.MAISON, StatutBien.PUBLIE, "Rue Ibn Khaldoun, Hamria", "50000", "Meknès", "150.00", 5, 3, "1350000", null, 1995, yassine);
        Bien studioGueliz = bien("HZ-2026-1013", "Studio moderne, Guéliz",
                "Studio récent et lumineux avec cuisine ouverte, à proximité de l'avenue Mohammed V.",
                TypeBien.STUDIO, StatutBien.PUBLIE, "Rue Yougoslavie, Guéliz", "40000", "Marrakech", "34.00", 1, 1, "650000", null, 2020, yassine);
        Bien racine = bien("HZ-2026-1014", "Appartement trois chambres, Racine",
                "Grand appartement familial avec deux salles de bains et parking, au cœur du quartier Racine. Vendu.",
                TypeBien.APPARTEMENT, StatutBien.VENDU, "Rue Abou Kacem Chabbi, Racine", "20000", "Casablanca", "120.00", 5, 3, "2450000", null, 2007, yassine);
        Bien toulal = bien("HZ-2026-1015", "Terrain constructible, Toulal",
                "Terrain plat de 500 m², viabilisé, titré, dans un lotissement en développement à Toulal.",
                TypeBien.TERRAIN, StatutBien.PUBLIE, "Lotissement Al Qods, Toulal", "50000", "Meknès", "500.00", 0, 0, "900000", null, null, yassine);
        Bien agdalFes = bien("HZ-2026-1016", "Appartement trois chambres, Agdal",
                "Appartement traversant au troisième étage avec balcon et cave, à Agdal (Fès). Vendu.",
                TypeBien.APPARTEMENT, StatutBien.VENDU, "Rue des Mérinides, Agdal", "30000", "Fès", "110.00", 4, 3, "1150000", null, 2010, ayman);
        Bien iberia = bien("HZ-2026-1017", "Appartement vue mer, Iberia",
                "Appartement de deux chambres avec grande terrasse et vue sur la baie, quartier Iberia. Vendu.",
                TypeBien.APPARTEMENT, StatutBien.VENDU, "Boulevard Pasteur, Iberia", "90000", "Tanger", "98.00", 4, 2, "1750000", null, 2014, yassine);
        Bien palmeraie = bien("HZ-2026-1018", "Villa avec piscine, Palmeraie",
                "Villa d'architecture marocaine avec piscine, jardin paysager de 1 000 m², cinq chambres et riad d'invités.",
                TypeBien.MAISON, StatutBien.PUBLIE, "Route de Fès, Palmeraie", "40000", "Marrakech", "450.00", 8, 5, "6800000", null, 2012, yassine);

        // ---------------------------------------------------------------
        // 4. Visites
        // ---------------------------------------------------------------
        LocalDateTime maintenant = LocalDateTime.now();
        visite(immouzer, salma, ayman, maintenant.plusDays(3).withHour(10).withMinute(30), StatutVisite.DEMANDEE, "Disponible en fin de matinée.", null, null);
        visite(villaHayRiad, amine, ayman, maintenant.plusDays(5).withHour(14).withMinute(0), StatutVisite.CONFIRMEE, "Le client vient avec son épouse.", null, null);
        visite(hamria, hamza, yassine, maintenant.plusDays(1).withHour(11).withMinute(0), StatutVisite.CONFIRMEE, null, null, null);
        visite(studioGueliz, imane, yassine, maintenant.plusDays(2).withHour(16).withMinute(30), StatutVisite.DEMANDEE, "Préfère un créneau après le travail.", null, null);
        visite(palmeraie, soufiane, yassine, maintenant.plusDays(8).withHour(15).withMinute(0), StatutVisite.CONFIRMEE, null, null, null);
        visite(hayRiadRabat, salma, ayman, maintenant.plusDays(10).withHour(9).withMinute(30), StatutVisite.DEMANDEE, null, null, null);
        visite(localMalabata, omar, yassine, maintenant.minusDays(2).withHour(10).withMinute(0), StatutVisite.REALISEE, null,
                "Local bien situé mais loyer potentiel jugé trop bas par le client.", null);
        visite(studioAgdal, salma, ayman, maintenant.minusDays(12).withHour(11).withMinute(0), StatutVisite.REALISEE, null,
                "Bien correspondant au budget. Salma hésite à cause de la taille.", null);
        visite(villaRacine, salma, yassine, maintenant.minusDays(40).withHour(16).withMinute(0), StatutVisite.REALISEE, null,
                "Visite concluante. Offre déposée le lendemain.", null);
        visite(sefrou, omar, ayman, maintenant.minusDays(6).withHour(15).withMinute(0), StatutVisite.ANNULEE, null, null, "Le client a reporté son déplacement.");
        for (int mois = 5; mois >= 1; mois--) {
            visite(studioAgdal, amine, ayman, maintenant.minusMonths(mois).withDayOfMonth(8).withHour(9).withMinute(30),
                    StatutVisite.REALISEE, null, "Visite de suivi, sans suite pour le moment.", null);
            visite(sefrou, salma, ayman, maintenant.minusMonths(mois).withDayOfMonth(18).withHour(15).withMinute(0),
                    StatutVisite.REALISEE, null, "Le jardin a plu, le prix a freiné la décision.", null);
        }

        // ---------------------------------------------------------------
        // 5. Offres
        // ---------------------------------------------------------------
        Offre offreLoft = offre(loftGueliz, amine, new BigDecimal("1650000"), null, StatutOffre.ACCEPTEE,
                "Apport de 330 000 DH, accord de financement de la banque déjà obtenu.", null, LocalDate.now().plusDays(20));
        Offre offreVilla = offre(villaRacine, salma, new BigDecimal("4000000"), null, StatutOffre.ACCEPTEE,
                "Offre après visite, sous réserve de l'accord de financement.", null, LocalDate.now().plusDays(15));
        Offre offreMedina = offre(medina, hamza, new BigDecimal("620000"), null, StatutOffre.ACCEPTEE, "Premier achat, paiement comptant.", null, LocalDate.now().minusDays(30));
        Offre offreRacine = offre(racine, imane, new BigDecimal("2380000"), null, StatutOffre.ACCEPTEE, "Financement bancaire accordé.", null, LocalDate.now().minusDays(70));
        Offre offreAgdal = offre(agdalFes, omar, new BigDecimal("1120000"), null, StatutOffre.ACCEPTEE, "Achat locatif, paiement en deux versements.", null, LocalDate.now().minusDays(110));
        Offre offreIberia = offre(iberia, soufiane, new BigDecimal("1700000"), null, StatutOffre.ACCEPTEE, "Vente après deux visites.", null, LocalDate.now().minusDays(145));
        offre(sefrou, amine, new BigDecimal("1750000"), null, StatutOffre.EN_ETUDE, "Prêt à monter légèrement si des travaux de toiture sont prévus.", null, LocalDate.now().plusDays(25));
        offre(immouzer, salma, new BigDecimal("900000"), new BigDecimal("930000"), StatutOffre.CONTRE_PROPOSITION, "Premier budget, négociable.", null, LocalDate.now().plusDays(18));
        offre(villaHayRiad, hamza, new BigDecimal("3200000"), null, StatutOffre.SOUMISE, "Intéressé, souhaite une visite avant de confirmer.", null, LocalDate.now().plusDays(30));
        offre(toulal, omar, new BigDecimal("780000"), null, StatutOffre.REFUSEE, "Offre initiale trop basse.", "Le vendeur attend au moins 850 000 DH.", LocalDate.now().plusDays(5));

        // ---------------------------------------------------------------
        // 6. Contrats (promesses de vente)
        // ---------------------------------------------------------------
        contrat("CT-2026-1004", offreLoft, loftGueliz, amine, yassine, StatutContrat.BROUILLON, new BigDecimal("1650000"), null, null);
        contrat("CT-2026-1005", offreVilla, villaRacine, salma, yassine, StatutContrat.EN_SIGNATURE, new BigDecimal("4000000"), null, null);
        contrat("CT-2026-1008", offreMedina, medina, hamza, ayman, StatutContrat.SIGNE, new BigDecimal("620000"), LocalDate.now().minusDays(20), null);
        contrat("CT-2026-1014", offreRacine, racine, imane, yassine, StatutContrat.SIGNE, new BigDecimal("2380000"), LocalDate.now().minusDays(55), null);
        contrat("CT-2026-1016", offreAgdal, agdalFes, omar, ayman, StatutContrat.SIGNE, new BigDecimal("1120000"), LocalDate.now().minusDays(95), null);
        contrat("CT-2026-1017", offreIberia, iberia, soufiane, yassine, StatutContrat.SIGNE, new BigDecimal("1700000"), LocalDate.now().minusDays(130), null);

        // ---------------------------------------------------------------
        // 7. Notifications
        // ---------------------------------------------------------------
        notifier(ayman, TypeNotification.VISITE, "Visite demandée", "Salma Idrissi souhaite visiter HZ-2026-1001, Route Immouzer.");
        notifier(yassine, TypeNotification.VISITE, "Visite demandée", "Imane Berrada souhaite visiter le studio HZ-2026-1013, Guéliz.");
        notifier(salmaCompte, TypeNotification.OFFRE, "Contre-proposition", "Ayman Lebbar propose 930 000 DH pour l'appartement de la Route Immouzer.");
        notifier(salmaCompte, TypeNotification.CONTRAT, "Promesse de vente à signer", "Le contrat CT-2026-1005 est prêt pour la villa de la Californie, à Casablanca.");
        notifier(amineCompte, TypeNotification.OFFRE, "Offre acceptée", "Votre offre sur le loft de Guéliz est retenue. Le contrat CT-2026-1004 est en préparation.");
        notifier(amineCompte, TypeNotification.VISITE, "Visite confirmée", "Votre visite de la villa de Hay Riad, à Fès, est confirmée.");

        // ---------------------------------------------------------------
        // 8. Journal d'activité
        // ---------------------------------------------------------------
        journal(ayman, "PUBLICATION_BIEN", "BIEN", immouzer.getId(), "HZ-2026-1001 est publié");
        journal(yassine, "PUBLICATION_BIEN", "BIEN", palmeraie.getId(), "HZ-2026-1018 est publié");
        journal(yassine, "ACCEPTATION_OFFRE", "OFFRE", offreLoft.getId(), "HZ-2026-1004 retenu à 1 650 000 DH");
        journal(yassine, "ACCEPTATION_OFFRE", "OFFRE", offreVilla.getId(), "HZ-2026-1005 retenu à 4 000 000 DH");
        journal(ayman, "SIGNATURE_CONTRAT", "CONTRAT", offreMedina.getId(), "CT-2026-1008 signé à 620 000 DH");
        journal(admin, "CREATION_COMPTE", "UTILISATEUR", salmaCompte.getId(), "Compte CLIENT créé pour salma@horizon.ma");
    }

    // =========================================================
    // METHODE DE CREATION DES UTILISATEURS
    // =========================================================

    private Utilisateur compte(
            String email,
            String motDePasse,
            String prenom,
            String nom,
            String telephone,
            Role role) {

        return utilisateurs.findByEmailIgnoreCase(email)
                .orElseGet(() -> {

                    Utilisateur utilisateur = new Utilisateur();

                    utilisateur.setEmail(email);
                    utilisateur.setMotDePasse(
                            encoder.encode(motDePasse)
                    );
                    utilisateur.setPrenom(prenom);
                    utilisateur.setNom(nom);
                    utilisateur.setTelephone(telephone);
                    utilisateur.setRole(role);
                    utilisateur.setActif(true);

                    return utilisateurs.save(utilisateur);
                });
    }

    // =========================================================
    // CREATION DES CLIENTS
    // =========================================================

    private Client dossier(
            String prenom,
            String nom,
            String email,
            String telephone,
            TypeClient type,
            Utilisateur agent,
            Utilisateur compte,
            String notes) {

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

    // =========================================================
    // CREATION DES BIENS
    // =========================================================

    private Bien bien(
            String reference,
            String titre,
            String description,
            TypeBien type,
            StatutBien statut,
            String adresse,
            String codePostal,
            String ville,
            String surface,
            int pieces,
            int chambres,
            String prix,
            String dpe,
            Integer annee,
            Utilisateur agent) {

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

    // =========================================================
    // CREATION DES VISITES
    // =========================================================

    private void visite(
            Bien bien,
            Client client,
            Utilisateur agent,
            LocalDateTime date,
            StatutVisite statut,
            String commentaire,
            String compteRendu,
            String motif) {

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

    // =========================================================
    // CREATION DES OFFRES
    // =========================================================

    private Offre offre(
            Bien bien,
            Client client,
            BigDecimal montant,
            BigDecimal contre,
            StatutOffre statut,
            String message,
            String motif,
            LocalDate expiration) {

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

    // =========================================================
    // CREATION DES CONTRATS
    // =========================================================

    private void contrat(
            String reference,
            Offre offre,
            Bien bien,
            Client client,
            Utilisateur agent,
            StatutContrat statut,
            BigDecimal prix,
            LocalDate signature,
            String motif) {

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

        contrat.setConditions(
                "Promesse de vente établie devant notaire. Obtention du financement bancaire sous 45 jours. Acompte de 10 % versé à la signature."
        );

        contrats.save(contrat);
    }

    // =========================================================
    // CREATION DES NOTIFICATIONS
    // =========================================================

    private void notifier(
            Utilisateur destinataire,
            TypeNotification type,
            String titre,
            String message) {

        Notification notification = new Notification();

        notification.setDestinataire(destinataire);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);

        notifications.save(notification);
    }

    // =========================================================
    // CREATION DU JOURNAL
    // =========================================================

    private void journal(
            Utilisateur auteur,
            String action,
            String cible,
            Long id,
            String detail) {

        Journal journal = new Journal();

        journal.setAuteur(auteur);
        journal.setAction(action);
        journal.setCibleType(cible);
        journal.setCibleId(id);
        journal.setDetail(detail);

        journaux.save(journal);
    }
}
