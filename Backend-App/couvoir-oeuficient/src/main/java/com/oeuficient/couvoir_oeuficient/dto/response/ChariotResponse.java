package com.oeuficient.couvoir_oeuficient.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter  
@AllArgsConstructor
public class ChariotResponse {
    private Integer id;
    private String nomChariot;
    private Integer capaciteMaxOeuf;
    private String statut;

    private Integer couvoirId;
    private String couvoirNom;
}