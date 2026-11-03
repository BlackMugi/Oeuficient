package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SectionRequest {
    @NotBlank(message = "Le nom de la section est obligatoire")
    private String nomSection;
}
