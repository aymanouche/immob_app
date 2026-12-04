package fr.horizon.agence.service;

import fr.horizon.agence.domain.Bien;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.TypeBien;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.BienRepository;
import fr.horizon.agence.repo.OffreRepository;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.repo.VisiteRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.BienRequete;
import fr.horizon.agence.web.dto.Vues.BienReponse;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class BienService {

    private static final Set<String> TRIS = Set.of("prix", "surface", "creeLe", "ville", "pieces");
    private static final List<StatutBien> VISIBLES_CLIENT = List.of(
            StatutBien.PUBLIE, StatutBien.SOUS_OFFRE, StatutBien.COMPROMIS, StatutBien.VENDU);

    private final BienRepository biens;
    private final UtilisateurRepository utilisateurs;
    private final VisiteRepository visites;
    private final OffreRepository offres;
    private final Traces traces;

    public BienService(BienRepository biens, UtilisateurRepository utilisateurs, VisiteRepository visites,
                       OffreRepository offres, Traces traces) {
        this.biens = biens;
        this.utilisateurs = utilisateurs;
        this.visites = visites;
        this.offres = offres;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<BienReponse> rechercher(String q, StatutBien statut, TypeBien type, String ville,
                                               java.math.BigDecimal prixMin, java.math.BigDecimal prixMax,
                                               java.math.BigDecimal surfaceMin,
                                               int page, int taille, String tri, String sens) {
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.CLIENT && statut != null && !VISIBLES_CLIENT.contains(statut)) {
            return new PageReponse<>(List.of(), Math.max(page, 0), taille <= 0 ? 8 : taille, 0, 0);
        }
        Pageable pageable = Pages.demande(page, taille, tri, sens, "creeLe", TRIS);
        Specification<Bien> specification = (root, query, cb) -> {
            List<Predicate> predicats = new ArrayList<>();
            String mot = Pages.texte(q);
            if (mot != null) {
                String like = "%" + mot.toLowerCase() + "%";
                predicats.add(cb.or(
                        cb.like(cb.lower(root.get("titre")), like),
                        cb.like(cb.lower(root.get("ville")), like),
                        cb.like(cb.lower(root.get("reference")), like),
                        cb.like(cb.lower(root.get("adresse")), like)));
            }
            if (statut != null) {
                predicats.add(cb.equal(root.get("statut"), statut));
            } else if (courant.getRole() == Role.CLIENT) {
                predicats.add(root.get("statut").in(VISIBLES_CLIENT));
            }
            if (type != null) {
                predicats.add(cb.equal(root.get("type"), type));
            }
            String villeFiltre = Pages.texte(ville);
            if (villeFiltre != null) {
                predicats.add(cb.equal(cb.lower(root.get("ville")), villeFiltre.toLowerCase()));
            }
            if (prixMin != null) {
                predicats.add(cb.greaterThanOrEqualTo(root.get("prix"), prixMin));
            }
            if (prixMax != null) {
                predicats.add(cb.lessThanOrEqualTo(root.get("prix"), prixMax));
            }
            if (surfaceMin != null) {
                predicats.add(cb.greaterThanOrEqualTo(root.get("surface"), surfaceMin));
            }
            if (predicats.isEmpty()) {
                return cb.conjunction();
            }
            return cb.and(predicats.toArray(Predicate[]::new));
        };
        return Pages.de(biens.findAll(specification, pageable), BienReponse::de);
    }

    @Transactional(readOnly = true)
    public BienReponse lire(Long id) {
        Bien bien = trouver(id);
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.CLIENT && !VISIBLES_CLIENT.contains(bien.getStatut())) {
            throw new IntrouvableException("Bien introuvable.");
        }
        return BienReponse.de(bien);
    }

    @Transactional(readOnly = true)
    public List<String> villes() {
        if (Courant.utilisateur().getRole() == Role.CLIENT) {
            return biens.villesParStatuts(VISIBLES_CLIENT);
        }
        return biens.villes();
    }

    @Transactional
    public BienReponse creer(BienRequete requete) {
        verifierCoherence(requete);
        Bien bien = new Bien();
        bien.setReference(referenceSuivante());
        bien.setStatut(StatutBien.BROUILLON);
        bien.setAgent(agentResponsable(requete.agentId()));
        copier(bien, requete);
        biens.save(bien);
        traces.journal(Courant.utilisateur(), "CREATION_BIEN", "BIEN", bien.getId(),
                bien.getReference() + " — " + bien.getTitre());
        return BienReponse.de(bien);
    }

    @Transactional
    public BienReponse modifier(Long id, BienRequete requete) {
        Bien bien = trouver(id);
        exigerGestion(bien);
        if (bien.getStatut() == StatutBien.VENDU || bien.getStatut() == StatutBien.COMPROMIS) {
            throw new MetierException("Un bien en compromis ou vendu ne se modifie plus.");
        }
        verifierCoherence(requete);
        if (Courant.utilisateur().getRole() == Role.ADMIN && requete.agentId() != null) {
            bien.setAgent(agentResponsable(requete.agentId()));
        }
        copier(bien, requete);
        traces.journal(Courant.utilisateur(), "MODIFICATION_BIEN", "BIEN", bien.getId(), bien.getReference());
        return BienReponse.de(bien);
    }

    @Transactional
    public void supprimer(Long id) {
        Bien bien = trouver(id);
        exigerGestion(bien);
        if (bien.getStatut() != StatutBien.BROUILLON) {
            throw new MetierException("Seul un brouillon peut être supprimé. Retirez le bien pour le sortir du catalogue.");
        }
        if (visites.existsByBienId(id) || offres.existsByBienId(id)) {
            throw new MetierException("Ce brouillon a déjà des visites ou des offres.");
        }
        biens.delete(bien);
        traces.journal(Courant.utilisateur(), "SUPPRESSION_BIEN", "BIEN", id, bien.getReference());
    }

    @Transactional
    public BienReponse publier(Long id) {
        Bien bien = trouver(id);
        exigerGestion(bien);
        if (bien.getStatut() != StatutBien.BROUILLON) {
            throw new MetierException("Seul un brouillon peut être publié.");
        }
        if (bien.getDescription() == null || bien.getDescription().trim().length() < 40) {
            throw new MetierException("La description doit faire au moins 40 caractères avant publication.");
        }
        if (bien.getType() != TypeBien.TERRAIN && bien.getPieces() < 1) {
            throw new MetierException("Indiquez le nombre de pièces avant de publier.");
        }
        bien.setStatut(StatutBien.PUBLIE);
        traces.journal(Courant.utilisateur(), "PUBLICATION_BIEN", "BIEN", bien.getId(),
                bien.getReference() + " est publié");
        return BienReponse.de(bien);
    }

    @Transactional
    public BienReponse retirer(Long id) {
        Bien bien = trouver(id);
        exigerGestion(bien);
        if (bien.getStatut() == StatutBien.VENDU || bien.getStatut() == StatutBien.COMPROMIS
                || bien.getStatut() == StatutBien.SOUS_OFFRE) {
            throw new MetierException("Un bien sous offre, en compromis ou vendu ne peut pas être retiré.");
        }
        if (bien.getStatut() == StatutBien.RETIRE) {
            throw new MetierException("Ce bien est déjà retiré.");
        }
        bien.setStatut(StatutBien.RETIRE);
        traces.journal(Courant.utilisateur(), "RETRAIT_BIEN", "BIEN", bien.getId(), bien.getReference() + " est retiré");
        return BienReponse.de(bien);
    }

    public void exigerGestion(Bien bien) {
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.ADMIN) {
            return;
        }
        if (courant.getRole() == Role.AGENT && bien.getAgent().getId().equals(courant.getId())) {
            return;
        }
        throw new MetierException("Vous ne gérez pas ce bien.", HttpStatus.FORBIDDEN);
    }

    public Bien trouver(Long id) {
        return biens.findById(id).orElseThrow(() -> new IntrouvableException("Bien introuvable."));
    }

    private void copier(Bien bien, BienRequete requete) {
        bien.setTitre(requete.titre().trim());
        bien.setDescription(requete.description().trim());
        bien.setType(requete.type());
        bien.setAdresse(requete.adresse().trim());
        bien.setCodePostal(requete.codePostal().trim());
        bien.setVille(requete.ville().trim());
        bien.setSurface(requete.surface());
        bien.setPieces(requete.pieces());
        bien.setChambres(requete.chambres());
        bien.setPrix(requete.prix());
        String dpe = Pages.texte(requete.dpe());
        bien.setDpe(dpe == null ? null : dpe.toUpperCase());
        bien.setAnneeConstruction(requete.anneeConstruction());
    }

    private void verifierCoherence(BienRequete requete) {
        if (requete.chambres() > requete.pieces() && requete.type() != TypeBien.TERRAIN) {
            throw new MetierException("Le nombre de chambres ne peut pas dépasser le nombre de pièces.");
        }
        int annee = Year.now().getValue() + 1;
        if (requete.anneeConstruction() != null
                && (requete.anneeConstruction() < 1800 || requete.anneeConstruction() > annee)) {
            throw new MetierException("L'année de construction n'est pas plausible.");
        }
    }

    private Utilisateur agentResponsable(Long agentId) {
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.AGENT) {
            return utilisateurs.findById(courant.getId()).orElseThrow();
        }
        if (agentId == null) {
            throw new MetierException("Choisissez l'agent responsable du bien.");
        }
        Utilisateur agent = utilisateurs.findById(agentId)
                .orElseThrow(() -> new IntrouvableException("Agent introuvable."));
        if (agent.getRole() != Role.AGENT || !agent.isActif()) {
            throw new MetierException("L'agent choisi n'est pas un agent actif.");
        }
        return agent;
    }

    private String referenceSuivante() {
        int annee = Year.now().getValue();
        long numero = biens.count() + 1;
        String reference;
        do {
            reference = "HZ-" + annee + "-" + String.format("%04d", numero);
            numero++;
        } while (biens.existsByReference(reference));
        return reference;
    }
}
