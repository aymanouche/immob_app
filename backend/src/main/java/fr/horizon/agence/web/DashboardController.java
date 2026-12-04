package fr.horizon.agence.web;

import fr.horizon.agence.service.DashboardService;
import fr.horizon.agence.web.dto.Vues.DashboardReponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@Tag(name = "Tableau de bord")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardReponse dashboard() {
        return service.construire();
    }
}
