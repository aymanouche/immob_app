package fr.horizon.agence.web;

import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.service.ContratService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.MotifRequete;
import fr.horizon.agence.web.dto.Vues.ContratReponse;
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
@RequestMapping("/api/contrats")
@Tag(name = "Contrats")
public class ContratController {

    private final ContratService service;

    public ContratController(ContratService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<ContratReponse> liste(@RequestParam(required = false) StatutContrat statut,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "10") int taille,
                                             @RequestParam(defaultValue = "creeLe") String tri,
                                             @RequestParam(defaultValue = "desc") String sens) {
        return service.rechercher(statut, page, taille, tri, sens);
    }

    @GetMapping("/{id}")
    public ContratReponse lire(@PathVariable Long id) {
        return service.lire(id);
    }

    @PostMapping("/{id}/signature")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ContratReponse signature(@PathVariable Long id) {
        return service.envoyerEnSignature(id);
    }

    @PostMapping("/{id}/signer")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ContratReponse signer(@PathVariable Long id) {
        return service.signer(id);
    }

    @PostMapping("/{id}/annuler")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ContratReponse annuler(@PathVariable Long id, @Valid @RequestBody MotifRequete requete) {
        return service.annuler(id, requete.motif());
    }
}
