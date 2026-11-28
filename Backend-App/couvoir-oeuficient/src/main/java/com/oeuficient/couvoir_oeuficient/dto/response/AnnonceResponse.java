package com.oeuficient.couvoir_oeuficient.dto.response;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class AnnonceResponse {
    private Integer id;
    private String type;
    private String titre;
    private String description;
    private LocalDate dateAnnonce;

}