package fr.horizon.agence.service;

import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.ClientRepository;
import fr.horizon.agence.repo.ContratRepository;
import fr.horizon.agence.repo.OffreRepository;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.repo.VisiteRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.ClientRequete;
import fr.horizon.agence.web.dto.Vues.ClientReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class ClientService {

    private static final Set<String> TRIS = Set.of("nom", "prenom", "email", "creeLe");

    private final ClientRepository clients;
    private final UtilisateurRepository utilisateurs;
    private final VisiteRepository visites;
    private final OffreRepository offres;
    private final ContratRepository contrats;
    private final Traces traces;

    public ClientService(ClientRepository clients, UtilisateurRepository utilisateurs, VisiteRepository visites,
                         OffreRepository offres, ContratRepository contrats, Traces traces) {
        this.clients = clients;
        this.utilisateurs = utilisateurs;
        this.visites = visites;
        this.offres = offres;
        this.contrats = contrats;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<ClientReponse> rechercher(String q, fr.horizon.agence.domain.TypeClient type,
                                                 int page, int taille, String tri, String sens) {
        Pageable pageable = Pages.demande(page, taille, tri, sens, "nom", TRIS);
        return Pages.de(clients.rechercher(Pages.texte(q), type, null, pageable), ClientReponse::de);
    }

    @Transactional(readOnly = true)
    public ClientReponse lire(Long id) {
        return ClientReponse.de(trouver(id));
    }

    @Transactional(readOnly = true)
    public ClientReponse moi() {
        return ClientReponse.de(dossierDuCompte(Courant.utilisateur().getId()));
    }

    @Transactional
    public ClientReponse creer(ClientRequete requete) {
        String email = requete.email().trim().toLowerCase();
        if (clients.existsByEmailIgnoreCase(email) || utilisateurs.existsByEmailIgnoreCase(email)) {
            throw new MetierException("Cet email est déjà utilisé.");
        }
        Client client = new Client();
        copier(client, requete, email);
        clients.save(client);
        traces.journal(Courant.utilisateur(), "CREATION_CLIENT", "CLIENT", client.getId(), client.nomComplet());
        return ClientReponse.de(client);
    }

    @Transactional
    public ClientReponse modifier(Long id, ClientRequete requete) {
        Client client = trouver(id);
        if (client.getCompte() != null) {
            throw new MetierException("Ce dossier est lié à un compte : modifiez-le depuis les utilisateurs.");
        }
        String email = requete.email().trim().toLowerCase();
        if (clients.findByEmailIgnoreCase(email).filter(c -> !c.getId().equals(id)).isPresent()
                || utilisateurs.existsByEmailIgnoreCase(email)) {
            throw new MetierException("Cet email est déjà utilisé.");
        }
        copier(client, requete, email);
        traces.journal(Courant.utilisateur(), "MODIFICATION_CLIENT", "CLIENT", client.getId(), client.nomComplet());
        return ClientReponse.de(client);
    }

    @Transactional
    public void supprimer(Long id) {
        Client client = trouver(id);
        if (client.getCompte() != null) {
            throw new MetierException("Un dossier lié à un compte se désactive avec le compte, il ne se supprime pas.");
        }
        if (visites.existsByClientId(id) || offres.existsByClientId(id) || contrats.existsByClientId(id)) {
            throw new MetierException("Ce client a des visites, des offres ou un contrat.");
        }
        clients.delete(client);
        traces.journal(Courant.utilisateur(), "SUPPRESSION_CLIENT", "CLIENT", id, client.nomComplet());
    }

    public Client trouver(Long id) {
        return clients.findById(id).orElseThrow(() -> new IntrouvableException("Client introuvable."));
    }

    public Client dossierDuCompte(Long compteId) {
        return clients.findByCompteId(compteId)
                .orElseThrow(() -> new MetierException("Aucun dossier client n'est associé à ce compte.", HttpStatus.CONFLICT));
    }

    private void copier(Client client, ClientRequete requete, String email) {
        client.setPrenom(requete.prenom().trim());
        client.setNom(requete.nom().trim());
        client.setEmail(email);
        client.setTelephone(Pages.texte(requete.telephone()));
        client.setType(requete.type());
        client.setNotes(Pages.texte(requete.notes()));
        client.setAgentReferent(agent(requete.agentId()));
    }

    private Utilisateur agent(Long agentId) {
        Utilisateur courant = Courant.utilisateur();
        if (courant.getRole() == Role.AGENT) {
            return utilisateurs.findById(courant.getId()).orElseThrow();
        }
        if (agentId == null) {
            return null;
        }
        Utilisateur agent = utilisateurs.findById(agentId)
                .orElseThrow(() -> new IntrouvableException("Agent introuvable."));
        if (agent.getRole() != Role.AGENT) {
            throw new MetierException("Le référent doit être un agent.");
        }
        return agent;
    }
}
