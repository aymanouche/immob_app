package fr.horizon.agence.web.dto;

import java.util.List;

public record PageReponse<T>(List<T> contenu, int page, int taille, long totalElements, int totalPages) {
}
