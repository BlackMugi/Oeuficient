package com.oeuficient.couvoir_oeuficient.entity;

import java.time.LocalDate;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "eclosions")
@Getter
@Setter
public class Eclosion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private LocalDate dateDebutEclosion;
    private LocalDate dateFinEclosion;
    private Integer nombrePoussin;
    private LocalDate dateCollecte;

    //Relation entre Eclosion et lot
    @ManyToOne
    @JoinColumn(name = "id_lot")
    private Lot lot;

    //Relation entre Eclosion et incubation (une incubation = une seule éclosion)
    @OneToOne
    @JoinColumn(name = "id_incubation", unique = true)
    private Incubation incubation;
    
    //Relation entre Eclosion et eclosoir
    @ManyToOne
    @JoinColumn(name = "id_eclosoir")
    private Eclosoir eclosoir;

}