package fr.horizon.agence.web;

import fr.horizon.agence.domain.StatutVisite;
import fr.horizon.agence.service.VisiteService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.CompteRenduRequete;
import fr.horizon.agence.web.dto.Requetes.MotifRequete;
import fr.horizon.agence.web.dto.Requetes.VisiteRequete;
import fr.horizon.agence.web.dto.Vues.VisiteReponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/visites")
@Tag(name = "Visites")
public class VisiteController {

    private final VisiteService service;

    public VisiteController(VisiteService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<VisiteReponse> liste(@RequestParam(required = false) StatutVisite statut,
                                            @RequestParam(required = false) Long bienId,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int taille,
                                            @RequestParam(defaultValue = "dateHeure") String tri,
                                            @RequestParam(defaultValue = "desc") String sens) {
        return service.rechercher(statut, bienId, page, taille, tri, sens);
    }

    @PostMapping
    public VisiteReponse creer(@Valid @RequestBody VisiteRequete requete) {
        return service.demander(requete);
    }

    @PostMapping("/{id}/confirmer")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public VisiteReponse confirmer(@PathVariable Long id) {
        return service.confirmer(id);
    }

    @PostMapping("/{id}/realiser")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public VisiteReponse realiser(@PathVariable Long id, @Valid @RequestBody CompteRenduRequete requete) {
        return service.realiser(id, requete.compteRendu());
    }

    @PostMapping("/{id}/absence")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public VisiteReponse absence(@PathVariable Long id, @Valid @RequestBody MotifRequete requete) {
        return service.absence(id, requete.motif());
    }

    @PostMapping("/{id}/annuler")
    public VisiteReponse annuler(@PathVariable Long id, @Valid @RequestBody MotifRequete requete) {
        return service.annuler(id, requete.motif());
    }
}
