package com.oeuficient.couvoir_oeuficient.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter 
@AllArgsConstructor
public class UserResponse {
    private Integer id;
    private String nom;
    private String prenom;
    private String email;
    private String photoUrl;

    private Integer roleId;
    private String roleNom;

    private Integer sectionId;
    private String sectionNom;
}