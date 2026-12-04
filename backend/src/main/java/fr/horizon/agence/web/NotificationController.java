package fr.horizon.agence.web;

import fr.horizon.agence.service.NotificationService;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Requetes.NotificationResume;
import fr.horizon.agence.web.dto.Vues.NotificationReponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService service;

    public NotificationController(NotificationService service) {
        this.service = service;
    }

    @GetMapping
    public PageReponse<NotificationReponse> liste(@RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "12") int taille) {
        return service.lister(page, taille);
    }

    @GetMapping("/compteur")
    public NotificationResume compteur() {
        return service.compteur();
    }

    @PatchMapping("/{id}/lue")
    public NotificationReponse lue(@PathVariable Long id) {
        return service.marquerLue(id);
    }

    @PostMapping("/tout-lire")
    public void toutLire() {
        service.toutLire();
    }
}
