package fr.horizon.agence.service;

import fr.horizon.agence.web.dto.PageReponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;
import java.util.function.Function;

public final class Pages {

    private Pages() {
    }

    public static Pageable demande(int page, int taille, String tri, String sens, String defaut, Set<String> autorises) {
        int p = Math.max(page, 0);
        int s = taille <= 0 ? 8 : Math.min(taille, 40);
        String champ = tri != null && autorises.contains(tri) ? tri : defaut;
        Sort.Direction direction = "asc".equalsIgnoreCase(sens) ? Sort.Direction.ASC : Sort.Direction.DESC;
        return PageRequest.of(p, s, Sort.by(direction, champ));
    }

    public static <T, R> PageReponse<R> de(Page<T> page, Function<T, R> mapper) {
        return new PageReponse<>(
                page.getContent().stream().map(mapper).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages());
    }

    public static String texte(String valeur) {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        return valeur.trim();
    }
}
