package fr.horizon.agence.web;

import fr.horizon.agence.service.AuthService;
import fr.horizon.agence.web.dto.Requetes.ConnexionRequete;
import fr.horizon.agence.web.dto.Vues.SessionReponse;
import fr.horizon.agence.web.dto.Vues.UtilisateurResume;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public SessionReponse login(@Valid @RequestBody ConnexionRequete requete) {
        return authService.connecter(requete);
    }

    @PostMapping("/logout")
    public void logout() {
        authService.deconnecter();
    }

    @GetMapping("/moi")
    public UtilisateurResume moi() {
        return authService.moi();
    }
}
