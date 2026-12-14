package fr.miage.mindcrime.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** La révision provient de la liste visible ; les limites de calcul restent côté serveur. */
public record DemandeNoyauMinimal(@NotBlank @Size(max = 128) String revisionAttendue) { }
