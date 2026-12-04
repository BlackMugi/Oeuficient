package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.SectionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.SectionResponse;
import com.oeuficient.couvoir_oeuficient.entity.Section;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.repository.SectionRepository;

@Service
public class SectionService {

    private final SectionRepository sectionRepository;

    public SectionService(SectionRepository sectionRepository) {
        this.sectionRepository = sectionRepository;
    }

    public SectionResponse creerSection(SectionRequest dto) {
        String nom = dto.getNomSection().toUpperCase();

        // On vérifie si la section existe déjà (nom tel qu'il est stocké)
        if (sectionRepository.existsByNomSection(nom)) {
            throw new ConflictException("Cette section existe déjà");
        }

        Section section = new Section();
        section.setNomSection(nom);

        return convertirEnResponse(sectionRepository.save(section));
    }

    public List<SectionResponse> getAllSections() {
        return sectionRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private SectionResponse convertirEnResponse(Section section) {
        return new SectionResponse(section.getId(), section.getNomSection());
    }
}