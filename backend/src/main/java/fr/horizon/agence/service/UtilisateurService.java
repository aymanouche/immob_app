package fr.horizon.agence.service;

import fr.horizon.agence.domain.Client;
import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.ClientRepository;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.IntrouvableException;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.UtilisateurRequete;
import fr.horizon.agence.web.dto.Vues.UtilisateurResume;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class UtilisateurService {

    private static final Set<String> TRIS = Set.of("nom", "prenom", "email", "creeLe", "role");

    private final UtilisateurRepository utilisateurs;
    private final ClientRepository clients;
    private final PasswordEncoder encoder;
    private final Traces traces;

    public UtilisateurService(UtilisateurRepository utilisateurs, ClientRepository clients,
                              PasswordEncoder encoder, Traces traces) {
        this.utilisateurs = utilisateurs;
        this.clients = clients;
        this.encoder = encoder;
        this.traces = traces;
    }

    @Transactional(readOnly = true)
    public PageReponse<UtilisateurResume> rechercher(String q, Role role, Boolean actif, int page, int taille, String tri, String sens) {
        Pageable pageable = Pages.demande(page, taille, tri, sens, "nom", TRIS);
        return Pages.de(utilisateurs.rechercher(Pages.texte(q), role, actif, pageable), UtilisateurResume::de);
    }

    @Transactional(readOnly = true)
    public UtilisateurResume lire(Long id) {
        return UtilisateurResume.de(trouver(id));
    }

    @Transactional
    public UtilisateurResume creer(UtilisateurRequete requete) {
        verifierMotDePasse(requete.motDePasse());
        String email = normaliserEmail(requete.email());
        if (utilisateurs.existsByEmailIgnoreCase(email) || clients.existsByEmailIgnoreCase(email)) {
            throw new MetierException("Cet email est déjà utilisé.");
        }
        Utilisateur utilisateur = new Utilisateur();
        appliquer(utilisateur, requete, email, true);
        utilisateurs.save(utilisateur);
        if (utilisateur.getRole() == Role.CLIENT) {
            rattacherDossier(utilisateur);
        }
        traces.journal(Courant.utilisateur(), "CREATION_COMPTE", "UTILISATEUR", utilisateur.getId(),
                "Compte " + utilisateur.getRole() + " créé pour " + utilisateur.getEmail());
        traces.notifier(utilisateur, TypeNotification.COMPTE, "Compte ouvert",
                "Votre accès Agence Horizon est actif. Vous pouvez vous connecter.");
        return UtilisateurResume.de(utilisateur);
    }

    @Transactional
    public UtilisateurResume modifier(Long id, UtilisateurRequete requete) {
        Utilisateur utilisateur = trouver(id);
        String email = normaliserEmail(requete.email());
        if (utilisateurs.findByEmailIgnoreCase(email).filter(u -> !u.getId().equals(id)).isPresent()
                || clients.findByEmailIgnoreCase(email).filter(c -> c.getCompte() == null || !c.getCompte().getId().equals(id)).isPresent()) {
            throw new MetierException("Cet email est déjà utilisé.");
        }
        boolean motDePasseFourni = requete.motDePasse() != null && !requete.motDePasse().isBlank();
        if (motDePasseFourni) {
            verifierMotDePasse(requete.motDePasse());
        }
        empecherDernierAdmin(utilisateur, requete.role(), Boolean.TRUE.equals(requete.actif()));
        boolean etaitActif = utilisateur.isActif();
        appliquer(utilisateur, requete, email, motDePasseFourni);
        if (etaitActif && !utilisateur.isActif()) {
            utilisateur.setTokenVersion(utilisateur.getTokenVersion() + 1);
        }
        if (utilisateur.getRole() == Role.CLIENT) {
            rattacherDossier(utilisateur);
        }
        traces.journal(Courant.utilisateur(), "MODIFICATION_COMPTE", "UTILISATEUR", utilisateur.getId(),
                "Compte mis à jour : " + utilisateur.getEmail());
        return UtilisateurResume.de(utilisateur);
    }

    @Transactional
    public UtilisateurResume definirActif(Long id, boolean actif) {
        Utilisateur utilisateur = trouver(id);
        if (utilisateur.getId().equals(Courant.utilisateur().getId()) && !actif) {
            throw new MetierException("Vous ne pouvez pas désactiver votre propre compte.");
        }
        empecherDernierAdmin(utilisateur, utilisateur.getRole(), actif);
        utilisateur.setActif(actif);
        if (!actif) {
            utilisateur.setTokenVersion(utilisateur.getTokenVersion() + 1);
        }
        traces.journal(Courant.utilisateur(), actif ? "ACTIVATION_COMPTE" : "DESACTIVATION_COMPTE",
                "UTILISATEUR", utilisateur.getId(), utilisateur.getEmail());
        traces.notifier(utilisateur, TypeNotification.COMPTE,
                actif ? "Compte réactivé" : "Compte désactivé",
                actif ? "Votre accès a été rétabli." : "Votre accès a été suspendu.");
        return UtilisateurResume.de(utilisateur);
    }

    private void appliquer(Utilisateur utilisateur, UtilisateurRequete requete, String email, boolean ecraserMotDePasse) {
        utilisateur.setPrenom(requete.prenom().trim());
        utilisateur.setNom(requete.nom().trim());
        utilisateur.setEmail(email);
        utilisateur.setTelephone(Pages.texte(requete.telephone()));
        utilisateur.setRole(requete.role());
        utilisateur.setActif(Boolean.TRUE.equals(requete.actif()));
        if (ecraserMotDePasse) {
            utilisateur.setMotDePasse(encoder.encode(requete.motDePasse()));
            utilisateur.setTokenVersion(utilisateur.getTokenVersion() + 1);
        }
    }

    private void rattacherDossier(Utilisateur utilisateur) {
        Client existant = clients.findByCompteId(utilisateur.getId()).orElse(null);
        if (existant != null) {
            existant.setPrenom(utilisateur.getPrenom());
            existant.setNom(utilisateur.getNom());
            existant.setEmail(utilisateur.getEmail());
            existant.setTelephone(utilisateur.getTelephone());
            return;
        }
        Client parEmail = clients.findByEmailIgnoreCase(utilisateur.getEmail()).orElse(null);
        if (parEmail != null) {
            if (parEmail.getCompte() != null && !parEmail.getCompte().getId().equals(utilisateur.getId())) {
                throw new MetierException("Un dossier client existe déjà avec cet email.");
            }
            parEmail.setCompte(utilisateur);
            parEmail.setPrenom(utilisateur.getPrenom());
            parEmail.setNom(utilisateur.getNom());
            return;
        }
        Client dossier = new Client();
        dossier.setPrenom(utilisateur.getPrenom());
        dossier.setNom(utilisateur.getNom());
        dossier.setEmail(utilisateur.getEmail());
        dossier.setTelephone(utilisateur.getTelephone());
        dossier.setType(TypeClient.ACHETEUR);
        dossier.setCompte(utilisateur);
        dossier.setNotes("Dossier ouvert avec le compte client.");
        clients.save(dossier);
    }

    private void empecherDernierAdmin(Utilisateur utilisateur, Role nouveauRole, boolean resteraActif) {
        boolean etaitDernier = utilisateur.getRole() == Role.ADMIN && utilisateur.isActif()
                && utilisateurs.countByRoleAndActif(Role.ADMIN, true) <= 1;
        boolean perdAdmin = nouveauRole != Role.ADMIN || !resteraActif;
        if (etaitDernier && perdAdmin) {
            throw new MetierException("Le dernier administrateur actif ne peut pas être retiré.");
        }
    }

    private void verifierMotDePasse(String motDePasse) {
        if (motDePasse == null || motDePasse.length() < 8
                || motDePasse.chars().noneMatch(Character::isLetter)
                || motDePasse.chars().noneMatch(Character::isDigit)) {
            throw new MetierException("Le mot de passe doit contenir au moins 8 caractères, une lettre et un chiffre.",
                    HttpStatus.BAD_REQUEST);
        }
    }

    private String normaliserEmail(String email) {
        return email.trim().toLowerCase();
    }

    private Utilisateur trouver(Long id) {
        return utilisateurs.findById(id).orElseThrow(() -> new IntrouvableException("Utilisateur introuvable."));
    }
}
