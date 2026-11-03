package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RoleRequest {
    @NotBlank(message = "Le nom est obligatoire")
    private String nomRole;
}
