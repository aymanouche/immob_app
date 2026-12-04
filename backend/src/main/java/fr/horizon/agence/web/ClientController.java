package fr.horizon.agence.web;

import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.service.ClientService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.ClientRequete;
import fr.horizon.agence.web.dto.Vues.ClientReponse;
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

@RestController
@RequestMapping("/api/clients")
@Tag(name = "Clients")
public class ClientController {

    private final ClientService service;

    public ClientController(ClientService service) {
        this.service = service;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public PageReponse<ClientReponse> liste(@RequestParam(required = false) String q,
                                            @RequestParam(required = false) TypeClient type,
                                            @RequestParam(defaultValue = "0") int page,
                                            @RequestParam(defaultValue = "10") int taille,
                                            @RequestParam(defaultValue = "nom") String tri,
                                            @RequestParam(defaultValue = "asc") String sens) {
        return service.rechercher(q, type, page, taille, tri, sens);
    }

    @GetMapping("/moi")
    @PreAuthorize("hasRole('CLIENT')")
    public ClientReponse moi() {
        return service.moi();
    }

    @GetMapping("/{id:\\d+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ClientReponse lire(@PathVariable Long id) {
        return service.lire(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ClientReponse creer(@Valid @RequestBody ClientRequete requete) {
        return service.creer(requete);
    }

    @PutMapping("/{id:\\d+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ClientReponse modifier(@PathVariable Long id, @Valid @RequestBody ClientRequete requete) {
        return service.modifier(id, requete);
    }

    @DeleteMapping("/{id:\\d+}")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
