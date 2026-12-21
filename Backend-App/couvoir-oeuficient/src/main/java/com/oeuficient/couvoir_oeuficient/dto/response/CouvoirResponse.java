package com.oeuficient.couvoir_oeuficient.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class CouvoirResponse {
    private Integer id;
    private String nomCouvoir;
    private Integer sectionId;
    private String sectionNom;
    private boolean enMaintenance;
}