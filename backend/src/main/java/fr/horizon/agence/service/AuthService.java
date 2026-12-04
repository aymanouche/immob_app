package fr.horizon.agence.service;

import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.repo.UtilisateurRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.security.JwtService;
import fr.horizon.agence.web.MetierException;
import fr.horizon.agence.web.dto.Requetes.ConnexionRequete;
import fr.horizon.agence.web.dto.Vues.SessionReponse;
import fr.horizon.agence.web.dto.Vues.UtilisateurResume;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final UtilisateurRepository utilisateurs;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;
    private final JwtService jwtService;

    public AuthService(UtilisateurRepository utilisateurs,
                       org.springframework.security.crypto.password.PasswordEncoder encoder,
                       JwtService jwtService) {
        this.utilisateurs = utilisateurs;
        this.encoder = encoder;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public SessionReponse connecter(ConnexionRequete requete) {
        Utilisateur utilisateur = utilisateurs.findByEmailIgnoreCase(requete.email().trim())
                .orElseThrow(() -> new BadCredentialsException("identifiants"));
        if (!utilisateur.isActif()) {
            throw new MetierException("Ce compte est désactivé.", HttpStatus.UNAUTHORIZED);
        }
        if (!encoder.matches(requete.motDePasse(), utilisateur.getMotDePasse())) {
            throw new BadCredentialsException("identifiants");
        }
        return new SessionReponse(jwtService.generer(utilisateur), UtilisateurResume.de(utilisateur));
    }

    @Transactional
    public void deconnecter() {
        Utilisateur utilisateur = utilisateurs.findById(Courant.utilisateur().getId())
                .orElseThrow(() -> new MetierException("Compte introuvable.", HttpStatus.UNAUTHORIZED));
        utilisateur.setTokenVersion(utilisateur.getTokenVersion() + 1);
    }

    @Transactional(readOnly = true)
    public UtilisateurResume moi() {
        return UtilisateurResume.de(Courant.utilisateur());
    }
}
