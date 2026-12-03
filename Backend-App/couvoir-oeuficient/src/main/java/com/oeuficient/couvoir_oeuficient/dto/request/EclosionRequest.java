package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EclosionRequest {

    @NotNull(message = "Le nombre de poussins est obligatoire")
    @Min(value = 0, message = "Le nombre de poussins ne peut pas être négatif")
    private Integer nombrePoussin;

    @NotNull(message = "L'id de l'incubation est obligatoire")
    private Integer incubationId;

    // Optionnel : s'il est fourni, il doit correspondre au lot de l'incubation
    private Integer lotId;

    @NotNull(message = "L'id de l'éclosoir est obligatoire")
    private Integer eclosoirId;
}