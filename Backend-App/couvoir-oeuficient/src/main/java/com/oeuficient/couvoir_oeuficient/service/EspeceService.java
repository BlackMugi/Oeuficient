package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.EspeceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EspeceResponse;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.repository.EspeceRepository;

@Service
public class EspeceService {
    private final EspeceRepository especeRepository;

    public EspeceService(EspeceRepository especeRepository) {
        this.especeRepository = especeRepository;
    }

    public EspeceResponse creerEspece(EspeceRequest dto) {
        String nom = dto.getNomEspece().toUpperCase();

        // On vérifie si cette espèce existe déjà (nom tel qu'il est stocké)
        if (especeRepository.existsByNomEspece(nom)) {
            throw new ConflictException("Cette espèce de volaille existe déjà");
        }

        Espece espece = new Espece();
        espece.setNomEspece(nom);
        espece.setDureeIncubation(dto.getDureeIncubation());
        espece.setDureeEclosion(dto.getDureeEclosion());
        espece.setImageUrl(dto.getImageUrl());
        espece.setDescription(dto.getDescription());

        return convertirEnResponse(especeRepository.save(espece));
    }

    public List<EspeceResponse> getAllEspeces() {
        return especeRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private EspeceResponse convertirEnResponse(Espece espece) {
        return new EspeceResponse(
                espece.getId(),
                espece.getNomEspece(),
                espece.getDureeIncubation(),
                espece.getDureeEclosion(),
                espece.getImageUrl(),
                espece.getDescription()
        );
    }
}