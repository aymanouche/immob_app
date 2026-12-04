package fr.horizon.agence.web;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.service.UtilisateurService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.ActifRequete;
import fr.horizon.agence.web.dto.Requetes.UtilisateurRequete;
import fr.horizon.agence.web.dto.Vues.UtilisateurResume;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/utilisateurs")
@Tag(name = "Utilisateurs")
@PreAuthorize("hasRole('ADMIN')")
public class UtilisateurController {

    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<UtilisateurResume> liste(@RequestParam(required = false) String q,
                                                @RequestParam(required = false) Role role,
                                                @RequestParam(required = false) Boolean actif,
                                                @RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int taille,
                                                @RequestParam(defaultValue = "nom") String tri,
                                                @RequestParam(defaultValue = "asc") String sens) {
        return service.rechercher(q, role, actif, page, taille, tri, sens);
    }

    @GetMapping("/{id}")
    public UtilisateurResume lire(@PathVariable Long id) {
        return service.lire(id);
    }

    @PostMapping
    public UtilisateurResume creer(@Valid @RequestBody UtilisateurRequete requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id}")
    public UtilisateurResume modifier(@PathVariable Long id, @Valid @RequestBody UtilisateurRequete requete) {
        return service.modifier(id, requete);
    }

    @PatchMapping("/{id}/actif")
    public UtilisateurResume actif(@PathVariable Long id, @Valid @RequestBody ActifRequete requete) {
        return service.definirActif(id, requete.actif());
    }
}
