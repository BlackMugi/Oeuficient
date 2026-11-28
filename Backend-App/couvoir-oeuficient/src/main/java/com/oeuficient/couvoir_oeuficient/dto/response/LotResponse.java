package com.oeuficient.couvoir_oeuficient.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class LotResponse {
    private Integer id;
    private Integer numLot;
    private Integer quantiteOeuf;
    private String fournisseur;
    private LocalDate dateArrivee;
    private String statut;

    private Integer especeId;
    private String especeNom;
}