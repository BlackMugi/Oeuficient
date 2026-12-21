package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EclosionRequest {


    @NotNull(message = "L'id de l'incubation est obligatoire")
    private Integer incubationId;

    private Integer lotId;

    @NotNull(message = "L'id de l'éclosoir est obligatoire")
    private Integer eclosoirId;
}