package fr.horizon.agence.service;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.domain.StatutVisite;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.BienRepository;
import fr.horizon.agence.repo.ClientRepository;
import fr.horizon.agence.repo.ContratRepository;
import fr.horizon.agence.repo.OffreRepository;
import fr.horizon.agence.repo.VisiteRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.dto.Vues.DashboardReponse;
import fr.horizon.agence.web.dto.Vues.Graphique;
import fr.horizon.agence.web.dto.Vues.Indicateur;
import fr.horizon.agence.web.dto.Vues.Point;
import fr.horizon.agence.web.dto.Vues.Raccourci;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class DashboardService {

    private static final List<StatutOffre> OFFRES_OUVERTES = List.of(
            StatutOffre.SOUMISE, StatutOffre.EN_ETUDE, StatutOffre.CONTRE_PROPOSITION);
    private static final List<StatutVisite> VISITES_A_VENIR = List.of(StatutVisite.DEMANDEE, StatutVisite.CONFIRMEE);
    private static final DateTimeFormatter MOIS = DateTimeFormatter.ofPattern("MMM yy", Locale.FRENCH);

    private final BienRepository biens;
    private final VisiteRepository visites;
    private final OffreRepository offres;
    private final ContratRepository contrats;
    private final ClientRepository clients;

    public DashboardService(BienRepository biens, VisiteRepository visites, OffreRepository offres,
                            ContratRepository contrats, ClientRepository clients) {
        this.biens = biens;
        this.visites = visites;
        this.offres = offres;
        this.contrats = contrats;
        this.clients = clients;
    }

    @Transactional(readOnly = true)
    public DashboardReponse construire() {
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.CLIENT) {
            return client(courant);
        }
        Long agentId = courant.getRole() == Role.AGENT ? courant.getId() : null;
        long publies = agentId == null
                ? biens.countByStatut(StatutBien.PUBLIE)
                : biens.countByStatutAndAgentId(StatutBien.PUBLIE, agentId);
        long aConfirmer = agentId == null
                ? visites.countByStatut(StatutVisite.DEMANDEE)
                : visites.countByStatutAndAgentId(StatutVisite.DEMANDEE, agentId);
        long offresOuvertes = offres.compterOuvertes(OFFRES_OUVERTES, agentId);
        BigDecimal pipeline = contrats.pipeline(List.of(StatutContrat.BROUILLON, StatutContrat.EN_SIGNATURE), agentId);
        List<Indicateur> indicateurs = List.of(
                new Indicateur("Biens publiés", String.valueOf(publies)),
                new Indicateur("Visites à confirmer", String.valueOf(aConfirmer)),
                new Indicateur("Offres en cours", String.valueOf(offresOuvertes)),
                new Indicateur("Compromis en préparation", euros(pipeline)));
        List<Raccourci> raccourcis = courant.getRole() == Role.ADMIN
                ? List.of(
                new Raccourci("Catalogue", "/biens"),
                new Raccourci("Comptes", "/utilisateurs"),
                new Raccourci("Journal", "/journal"))
                : List.of(
                new Raccourci("Nouveau bien", "/biens/nouveau"),
                new Raccourci("Visites", "/visites"),
                new Raccourci("Offres", "/offres"));
        return new DashboardReponse(courant.getPrenom(), courant.getRole(), indicateurs,
                new Graphique("Visites sur six mois", visitesParMois(agentId)), raccourcis);
    }

    private DashboardReponse client(Utilisateur courant) {
        Long dossierId = clients.findByCompteId(courant.getId()).map(c -> c.getId()).orElse(null);
        long aVenir = dossierId == null ? 0 : visites.countByClientIdAndStatutInAndDateHeureAfter(
                dossierId, VISITES_A_VENIR, LocalDateTime.now());
        long offresOuvertes = dossierId == null ? 0 : offres.countByClientIdAndStatutIn(dossierId, OFFRES_OUVERTES);
        long annonces = biens.countByStatut(StatutBien.PUBLIE);
        List<Point> points = new ArrayList<>();
        if (dossierId != null) {
            for (Object[] ligne : offres.compterParStatutClient(dossierId)) {
                points.add(new Point(libelleOffre((StatutOffre) ligne[0]), ((Number) ligne[1]).longValue()));
            }
        }
        return new DashboardReponse(courant.getPrenom(), Role.CLIENT, List.of(
                new Indicateur("Visites à venir", String.valueOf(aVenir)),
                new Indicateur("Offres en cours", String.valueOf(offresOuvertes)),
                new Indicateur("Annonces publiées", String.valueOf(annonces))),
                new Graphique("Répartition de vos offres", points),
                List.of(
                        new Raccourci("Annonces", "/biens"),
                        new Raccourci("Mes visites", "/visites"),
                        new Raccourci("Mes offres", "/offres")));
    }

    private List<Point> visitesParMois(Long agentId) {
        YearMonth debut = YearMonth.now().minusMonths(5);
        Map<YearMonth, Long> compte = new LinkedHashMap<>();
        for (int i = 0; i < 6; i++) {
            compte.put(debut.plusMonths(i), 0L);
        }
        LocalDateTime depuis = debut.atDay(1).atStartOfDay();
        for (LocalDateTime date : visites.datesDepuis(depuis, agentId)) {
            if (date.isAfter(LocalDateTime.now())) {
                continue;
            }
            YearMonth mois = YearMonth.from(date);
            if (compte.containsKey(mois)) {
                compte.computeIfPresent(mois, (cle, valeur) -> valeur + 1);
            }
        }
        return compte.entrySet().stream()
                .map(e -> new Point(e.getKey().format(MOIS), e.getValue()))
                .toList();
    }

    private String euros(BigDecimal montant) {
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.FRANCE);
        format.setMaximumFractionDigits(0);
        return format.format(montant == null ? BigDecimal.ZERO : montant);
    }

    private String libelleOffre(StatutOffre statut) {
        return switch (statut) {
            case SOUMISE -> "Soumise";
            case EN_ETUDE -> "En étude";
            case CONTRE_PROPOSITION -> "Contre-proposition";
            case ACCEPTEE -> "Acceptée";
            case REFUSEE -> "Refusée";
        };
    }
}
