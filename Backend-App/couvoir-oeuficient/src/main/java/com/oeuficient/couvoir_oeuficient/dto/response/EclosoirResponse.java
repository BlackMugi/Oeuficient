package com.oeuficient.couvoir_oeuficient.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class EclosoirResponse {
    private Integer id;
    private String nomEclosoir;
    private Integer sectionId;
    private String sectionNom;
    private String statut;   // DISPONIBLE | EN_ECLOSION | EN_NETTOYAGE

}