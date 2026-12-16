package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CollecteRequest {

    @NotNull(message = "Le nombre de poussins est obligatoire")
    @Min(value = 0, message = "Le nombre de poussins ne peut pas être négatif")
    private Integer nombrePoussin;
}