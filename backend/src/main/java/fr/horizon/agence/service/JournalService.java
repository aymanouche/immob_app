package fr.horizon.agence.service;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.repo.JournalRepository;
import fr.horizon.agence.security.Courant;
import fr.horizon.agence.web.dto.PageReponse;
import fr.horizon.agence.web.dto.Vues.JournalReponse;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
public class JournalService {

    private static final Set<String> TRIS = Set.of("creeLe", "action");

    private final JournalRepository journaux;

    public JournalService(JournalRepository journaux) {
        this.journaux = journaux;
    }

    @Transactional(readOnly = true)
    public PageReponse<JournalReponse> rechercher(String q, int page, int taille, String tri, String sens) {
        Long auteurId = Courant.utilisateur().getRole() == Role.ADMIN ? null : Courant.utilisateur().getId();
        Pageable pageable = Pages.demande(page, taille, tri, sens, "creeLe", TRIS);
        return Pages.de(journaux.rechercher(Pages.texte(q), auteurId, pageable), JournalReponse::de);
    }
}
