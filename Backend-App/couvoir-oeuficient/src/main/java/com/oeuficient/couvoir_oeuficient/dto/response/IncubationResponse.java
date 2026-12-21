package com.oeuficient.couvoir_oeuficient.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class IncubationResponse {
    private Integer id;
    private Integer quantiteOeufPlacee;
    private String statut;
    private LocalDate dateDebutIncubation;
    private LocalDate dateFinIncubation;
    private Integer lotId;
    private Integer numLot;
    private Integer chariotId;
    private String chariotNom;
    private Integer couvoirId;
    private String couvoirNom;
    private Integer especeId;
    private String especeNom;
}