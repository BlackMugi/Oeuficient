package com.oeuficient.couvoir_oeuficient.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class EclosionResponse {

    private Integer id;
    private LocalDate dateDebutEclosion;
    private LocalDate dateFinEclosion;
    private Integer nombrePoussin;
    private Integer lotId;
    private Integer numLot;
    private Integer incubationId;
    private Integer eclosoirId;
    private String eclosoirNom;
    private LocalDate dateCollecte;
    private String eclosoirStatut;
    private Integer quantiteOeufPlacee;
    private String especeNom;
}