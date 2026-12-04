package fr.horizon.agence.web.dto;

import fr.horizon.agence.domain.Role;
import fr.horizon.agence.domain.TypeBien;
import fr.horizon.agence.domain.TypeClient;
import fr.horizon.agence.domain.TypeNotification;
import fr.horizon.agence.domain.StatutBien;
import fr.horizon.agence.domain.StatutContrat;
import fr.horizon.agence.domain.StatutOffre;
import fr.horizon.agence.domain.StatutVisite;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class Requetes {

    private Requetes() {
    }

    public record ConnexionRequete(
            @NotBlank(message = "L'email est obligatoire")
            @Email(message = "L'email n'est pas valide")
            String email,
            @NotBlank(message = "Le mot de passe est obligatoire")
            String motDePasse
    ) {
    }

    public record UtilisateurRequete(
            @NotBlank(message = "Le prénom est obligatoire") @Size(max = 80) String prenom,
            @NotBlank(message = "Le nom est obligatoire") @Size(max = 80) String nom,
            @NotBlank(message = "L'email est obligatoire") @Email(message = "L'email n'est pas valide") String email,
            @Size(max = 30) String telephone,
            @NotNull(message = "Le rôle est obligatoire") Role role,
            @Size(max = 80) String motDePasse,
            @NotNull(message = "Indiquez si le compte est actif") Boolean actif
    ) {
    }

    public record ActifRequete(@NotNull(message = "Indiquez si le compte est actif") Boolean actif) {
    }

    public record BienRequete(
            @NotBlank(message = "Le titre est obligatoire") @Size(max = 140) String titre,
            @NotBlank(message = "La description est obligatoire") @Size(max = 4000) String description,
            @NotNull(message = "Le type de bien est obligatoire") TypeBien type,
            @NotBlank(message = "L'adresse est obligatoire") @Size(max = 180) String adresse,
            @NotBlank(message = "Le code postal est obligatoire")
            @Pattern(regexp = "\\d{5}", message = "Le code postal doit comporter 5 chiffres")
            String codePostal,
            @NotBlank(message = "La ville est obligatoire") @Size(max = 80) String ville,
            @NotNull(message = "La surface est obligatoire")
            @DecimalMin(value = "1", message = "La surface doit être positive")
            BigDecimal surface,
            @NotNull(message = "Le nombre de pièces est obligatoire") @Min(value = 0, message = "Le nombre de pièces est invalide")
            Integer pieces,
            @NotNull(message = "Le nombre de chambres est obligatoire") @Min(value = 0, message = "Le nombre de chambres est invalide")
            Integer chambres,
            @NotNull(message = "Le prix est obligatoire")
            @DecimalMin(value = "1", message = "Le prix doit être positif")
            BigDecimal prix,
            @Pattern(regexp = "^$|[A-G]", message = "Le DPE doit être une lettre de A à G")
            String dpe,
            Integer anneeConstruction,
            Long agentId
    ) {
    }

    public record ClientRequete(
            @NotBlank @Size(max = 80) String prenom,
            @NotBlank @Size(max = 80) String nom,
            @NotBlank @Email(message = "L'email n'est pas valide") String email,
            @Size(max = 30) String telephone,
            @NotNull TypeClient type,
            @Size(max = 2000) String notes,
            Long agentId
    ) {
    }

    public record VisiteRequete(
            @NotNull(message = "Le bien est obligatoire") Long bienId,
            Long clientId,
            @NotNull(message = "La date est obligatoire") @Future(message = "La visite doit être planifiée dans le futur")
            LocalDateTime dateHeure,
            @Size(max = 1000) String commentaire
    ) {
    }

    public record CompteRenduRequete(
            @NotBlank(message = "Le compte rendu est obligatoire")
            @Size(min = 10, max = 4000, message = "Le compte rendu doit faire au moins 10 caractères")
            String compteRendu
    ) {
    }

    public record MotifRequete(
            @NotBlank(message = "Le motif est obligatoire")
            @Size(max = 500, message = "Le motif est trop long")
            String motif
    ) {
    }

    public record OffreRequete(
            @NotNull(message = "Le bien est obligatoire") Long bienId,
            Long clientId,
            @NotNull(message = "Le montant est obligatoire")
            @DecimalMin(value = "1", message = "Le montant doit être positif")
            BigDecimal montant,
            @NotNull(message = "La date d'expiration est obligatoire")
            @Future(message = "La date d'expiration doit être future")
            LocalDate dateExpiration,
            @Size(max = 2000) String message
    ) {
    }

    public record ContreRequete(
            @NotNull @DecimalMin(value = "1", message = "Le montant doit être positif") BigDecimal montant
    ) {
    }

    public record NotificationResume(long nonLues) {
    }

    public record TypeNotificationInfo(TypeNotification type) {
    }

    public record StatutsInfo(
            StatutBien[] biens,
            StatutVisite[] visites,
            StatutOffre[] offres,
            StatutContrat[] contrats
    ) {
    }
}
