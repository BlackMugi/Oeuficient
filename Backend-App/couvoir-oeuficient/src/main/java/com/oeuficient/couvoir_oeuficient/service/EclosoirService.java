package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.EclosoirRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EclosoirResponse;
import com.oeuficient.couvoir_oeuficient.entity.Eclosoir;
import com.oeuficient.couvoir_oeuficient.entity.Section;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.EclosoirRepository;
import com.oeuficient.couvoir_oeuficient.repository.SectionRepository;

@Service
public class EclosoirService {

    private final EclosoirRepository eclosoirRepository;
    private final SectionRepository sectionRepository;

    public EclosoirService(EclosoirRepository eclosoirRepository,
                           SectionRepository sectionRepository) {
        this.eclosoirRepository = eclosoirRepository;
        this.sectionRepository = sectionRepository;
    }

    public EclosoirResponse creerEclosoir(EclosoirRequest dto) {

        if (eclosoirRepository.existsByNomEclosoir(dto.getNomEclosoir())) {
            throw new ConflictException("Cet éclosoir existe déjà");
        }

        Section section = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section non trouvée"));

        Eclosoir eclosoir = new Eclosoir();
        eclosoir.setNomEclosoir(dto.getNomEclosoir());
        eclosoir.setSection(section);

        return convertirEnResponse(eclosoirRepository.save(eclosoir));
    }

    public List<EclosoirResponse> getAllEclosoirs() {
        return eclosoirRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private EclosoirResponse convertirEnResponse(Eclosoir eclosoir) {
        Section section = eclosoir.getSection();
        return new EclosoirResponse(
                eclosoir.getId(),
                eclosoir.getNomEclosoir(),
                section != null ? section.getId() : null,
                section != null ? section.getNomSection() : null
        );
    }
}