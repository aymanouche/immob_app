package fr.horizon.agence.service;

import fr.horizon.agence.domain.Contrat;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.ContratRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Vues.ContratReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Service
public class ContratService {

    private static final Set<String> TRIS = Set.of("creeLe", "prixFinal", "statut", "reference");

    private final ContratRepository contrats;
    private final BienService biens;
    private final ClientService clients;
    private final Traces traces;

    public ContratService(ContratRepository contrats, BienService biens, ClientService clients, Traces traces) {
        this.contrats = contrats;
        this.biens = biens;
        this.clients = clients;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<ContratReponse> rechercher(StatutContrat statut, int page, int taille, String tri, String sens) {
        Utilisateur courant = Courant.utilisateur();
        Long clientId = null;
        Long agentId = null;
        if (courant.getRole() == Role.CLIENT) {
            clientId = clients.dossierDuCompte(courant.getId()).getId();
        } else if (courant.getRole() == Role.AGENT) {
            agentId = courant.getId();
        }
        Pageable pageable = Pages.demande(page, taille, tri, sens, "creeLe", TRIS);
        return Pages.de(contrats.rechercher(statut, clientId, agentId, pageable), ContratReponse::de);
    }

    @Transactional(readOnly = true)
    public ContratReponse lire(Long id) {
        return ContratReponse.de(visible(id));
    }

    @Transactional
    public ContratReponse envoyerEnSignature(Long id) {
        Contrat contrat = gerer(id);
        if (contrat.getStatut() != StatutContrat.BROUILLON) {
            throw new MetierException("Seul un brouillon de compromis peut partir en signature.");
        }
        contrat.setStatut(StatutContrat.EN_SIGNATURE);
        contrat.getBien().setStatut(StatutBien.COMPROMIS);
        if (contrat.getClient().getCompte() != null) {
            traces.notifier(contrat.getClient().getCompte(), TypeNotification.CONTRAT, "Compromis à signer",
                    contrat.getReference() + " est prêt pour " + contrat.getBien().getTitre() + ".");
        }
        traces.journal(Courant.utilisateur(), "ENVOI_SIGNATURE", "CONTRAT", contrat.getId(), contrat.getReference());
        return ContratReponse.de(contrat);
    }

    @Transactional
    public ContratReponse signer(Long id) {
        Contrat contrat = gerer(id);
        if (contrat.getStatut() != StatutContrat.EN_SIGNATURE) {
            throw new MetierException("Le compromis doit être en signature.");
        }
        contrat.setStatut(StatutContrat.SIGNE);
        contrat.setDateSignature(LocalDate.now());
        contrat.getBien().setStatut(StatutBien.VENDU);
        if (contrat.getClient().getCompte() != null) {
            traces.notifier(contrat.getClient().getCompte(), TypeNotification.CONTRAT, "Vente signée",
                    "Le compromis " + contrat.getReference() + " est signé. Le bien est vendu.");
        }
        traces.journal(Courant.utilisateur(), "SIGNATURE_CONTRAT", "CONTRAT", contrat.getId(),
                contrat.getReference() + " signé le " + contrat.getDateSignature());
        return ContratReponse.de(contrat);
    }

    @Transactional
    public ContratReponse annuler(Long id, String motif) {
        Contrat contrat = gerer(id);
        if (contrat.getStatut() == StatutContrat.SIGNE || contrat.getStatut() == StatutContrat.ANNULE) {
            throw new MetierException("Un compromis signé ou déjà annulé ne peut pas être annulé.");
        }
        contrat.setStatut(StatutContrat.ANNULE);
        contrat.setMotif(motif.trim());
        contrat.getOffre().setStatut(StatutOffre.REFUSEE);
        contrat.getOffre().setMotif("Compromis annulé : " + motif.trim());
        StatutBien statutBien = contrat.getBien().getStatut();
        if (statutBien == StatutBien.SOUS_OFFRE || statutBien == StatutBien.COMPROMIS) {
            contrat.getBien().setStatut(StatutBien.PUBLIE);
        }
        if (contrat.getClient().getCompte() != null) {
            traces.notifier(contrat.getClient().getCompte(), TypeNotification.CONTRAT, "Compromis annulé",
                    contrat.getReference() + " est annulé. Motif : " + motif.trim());
        }
        traces.journal(Courant.utilisateur(), "ANNULATION_CONTRAT", "CONTRAT", contrat.getId(), motif.trim());
        return ContratReponse.de(contrat);
    }

    private Contrat gerer(Long id) {
        Contrat contrat = contrats.findById(id).orElseThrow(() -> new IntrouvableException("Contrat introuvable."));
        biens.exigerGestion(contrat.getBien());
        return contrat;
    }

    private Contrat visible(Long id) {
        Contrat contrat = contrats.findById(id).orElseThrow(() -> new IntrouvableException("Contrat introuvable."));
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.ADMIN) {
            return contrat;
        }
        if (courant.getRole() == Role.AGENT && contrat.getAgent().getId().equals(courant.getId())) {
            return contrat;
        }
        if (courant.getRole() == Role.CLIENT) {
            Long dossierId = clients.dossierDuCompte(courant.getId()).getId();
            if (contrat.getClient().getId().equals(dossierId)) {
                return contrat;
            }
        }
        throw new MetierException("Accès refusé.", HttpStatus.FORBIDDEN);
    }
}
