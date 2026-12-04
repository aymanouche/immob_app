package fr.horizon.agence.web;

import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.TypeBien;
import fr.horizon.agence.service.BienService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.BienRequete;
import fr.horizon.agence.web.dto.Vues.BienReponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/biens")
@Tag(name = "Biens")
public class BienController {

    private final BienService service;

    public BienController(BienService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<BienReponse> liste(@RequestParam(required = false) String q,
                                          @RequestParam(required = false) StatutBien statut,
                                          @RequestParam(required = false) TypeBien type,
                                          @RequestParam(required = false) String ville,
                                          @RequestParam(required = false) BigDecimal prixMin,
                                          @RequestParam(required = false) BigDecimal prixMax,
                                          @RequestParam(required = false) BigDecimal surfaceMin,
                                          @RequestParam(defaultValue = "0") int page,
                                          @RequestParam(defaultValue = "8") int taille,
                                          @RequestParam(defaultValue = "creeLe") String tri,
                                          @RequestParam(defaultValue = "desc") String sens) {
        return service.rechercher(q, statut, type, ville, prixMin, prixMax, surfaceMin, page, taille, tri, sens);
    }

    @GetMapping("/villes")
    public List<String> villes() {
        return service.villes();
    }

    @GetMapping("/{id:\\d+}")
    public BienReponse lire(@PathVariable("id") Long id) {
        return service.lire(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public BienReponse creer(@Valid @RequestBody BienRequete requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public BienReponse modifier(@PathVariable("id") Long id, @Valid @RequestBody BienRequete requete) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id:\\d+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public void supprimer(@PathVariable("id") Long id) {
        service.supprimer(id);
    }

    @PostMapping("/{id:\\d+}/publier")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public BienReponse publier(@PathVariable("id") Long id) {
        return service.publier(id);
    }

    @PostMapping("/{id:\\d+}/retirer")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public BienReponse retirer(@PathVariable("id") Long id) {
        return service.retirer(id);
    }
}
