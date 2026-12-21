package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChariotRequest {

    @NotBlank(message = "Le nom du chariot est obligatoire")
    private String nomChariot;

    @NotNull(message = "L'id du couvoir est obligatoire")
    private Integer couvoirId;
}