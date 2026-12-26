package com.exemple.gestionstages.stage;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record AvancementDto(
        @NotNull(message = "L’avancement est obligatoire.")
        @Min(value = 0, message = "L’avancement minimum est 0 %.")
        @Max(value = 100, message = "L’avancement maximum est 100 %.") Integer avancement,
        String lienLivrable) {
}
