package fr.horizon.agence.web;

import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.service.OffreService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.ContreRequete;
import fr.horizon.agence.web.dto.Requetes.MotifRequete;
import fr.horizon.agence.web.dto.Requetes.OffreRequete;
import fr.horizon.agence.web.dto.Vues.OffreReponse;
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
@RequestMapping("/api/offres")
@Tag(name = "Offres")
public class OffreController {

    private final OffreService service;

    public OffreController(OffreService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<OffreReponse> liste(@RequestParam(required = false) StatutOffre statut,
                                           @RequestParam(required = false) Long bienId,
                                           @RequestParam(defaultValue = "0") int page,
                                           @RequestParam(defaultValue = "10") int taille,
                                           @RequestParam(defaultValue = "creeLe") String tri,
                                           @RequestParam(defaultValue = "desc") String sens) {
        return service.rechercher(statut, bienId, page, taille, tri, sens);
    }

    @PostMapping
    public OffreReponse creer(@Valid @RequestBody OffreRequete requete) {
        return service.soumettre(requete);
    }

    @PostMapping("/{id}/etudier")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public OffreReponse etudier(@PathVariable Long id) {
        return service.etudier(id);
    }

    @PostMapping("/{id}/contre-proposition")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public OffreReponse contre(@PathVariable Long id, @Valid @RequestBody ContreRequete requete) {
        return service.contreProposer(id, requete.montant());
    }

    @PostMapping("/{id}/accepter")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public OffreReponse accepter(@PathVariable Long id) {
        return service.accepter(id);
    }

    @PostMapping("/{id}/accepter-contre")
    @PreAuthorize("hasRole('CLIENT')")
    public OffreReponse accepterContre(@PathVariable Long id) {
        return service.accepterContre(id);
    }

    @PostMapping("/{id}/refuser")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public OffreReponse refuser(@PathVariable Long id, @Valid @RequestBody MotifRequete requete) {
        return service.refuser(id, requete.motif());
    }

    @PostMapping("/{id}/retirer")
    @PreAuthorize("hasRole('CLIENT')")
    public OffreReponse retirer(@PathVariable Long id, @Valid @RequestBody MotifRequete requete) {
        return service.retirer(id, requete.motif());
    }
}
