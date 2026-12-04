package fr.horizon.agence.web;

import fr.horizon.agence.service.JournalService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Vues.JournalReponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/journal")
@Tag(name = "Journal")
@PreAuthorize("hasAnyRole('ADMIN','AGENT')")
public class JournalController {

    private final JournalService service;

    public JournalController(JournalService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<JournalReponse> liste(@RequestParam(required = false) String q,
                                             @RequestParam(defaultValue = "0") int page,
                                             @RequestParam(defaultValue = "15") int taille,
                                             @RequestParam(defaultValue = "creeLe") String tri,
                                             @RequestParam(defaultValue = "desc") String sens) {
        return service.rechercher(q, page, taille, tri, sens);
    }
}
