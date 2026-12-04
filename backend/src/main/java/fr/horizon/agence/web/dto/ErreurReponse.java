package fr.horizon.agence.web.dto;

import java.util.Map;

public record ErreurReponse(String message, Map<String, String> champs) {
}
