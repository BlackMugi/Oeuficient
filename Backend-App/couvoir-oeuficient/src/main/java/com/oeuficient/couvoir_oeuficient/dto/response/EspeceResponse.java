package com.oeuficient.couvoir_oeuficient.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class EspeceResponse {
    private Integer id;
    private String nomEspece;
    private Integer dureeIncubation;
    private Integer dureeEclosion;
    private String imageUrl;
    private String description;
}