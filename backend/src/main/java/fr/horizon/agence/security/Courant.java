package fr.horizon.agence.security;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.Utilisateur;
import fr.horizon.agence.web.MetierException;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class Courant {

    private Courant() {
    }

    public static Utilisateur utilisateur() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof HorizonUserDetails details)) {
            throw new MetierException("Authentification requise.", HttpStatus.UNAUTHORIZED);
        }
        return details.getUtilisateur();
    }

    public static boolean est(Role role) {
        return utilisateur().getRole() == role;
    }
}
