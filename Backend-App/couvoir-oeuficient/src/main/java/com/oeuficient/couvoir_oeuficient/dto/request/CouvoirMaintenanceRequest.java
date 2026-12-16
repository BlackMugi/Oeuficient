package com.oeuficient.couvoir_oeuficient.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CouvoirMaintenanceRequest {

    @NotNull(message = "L'état de maintenance est obligatoire")
    private Boolean enMaintenance;
}