package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.CouvoirMaintenanceRequest;
import com.oeuficient.couvoir_oeuficient.dto.request.CouvoirRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.CouvoirResponse;
import com.oeuficient.couvoir_oeuficient.entity.Couvoir;
import com.oeuficient.couvoir_oeuficient.entity.Section;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.CouvoirRepository;
import com.oeuficient.couvoir_oeuficient.repository.SectionRepository;

@Service
public class CouvoirService {

    private final CouvoirRepository couvoirRepository;
    private final SectionRepository sectionRepository;
    private final AutorisationService autorisationService;

    public CouvoirService(CouvoirRepository couvoirRepository,
                          SectionRepository sectionRepository,
                          AutorisationService autorisationService) {
        this.couvoirRepository = couvoirRepository;
        this.sectionRepository = sectionRepository;
        this.autorisationService = autorisationService;
    }

    public CouvoirResponse creerCouvoir(CouvoirRequest dto) {
        if (couvoirRepository.existsByNomCouvoir(dto.getNomCouvoir())) {
            throw new ConflictException("Ce couvoir existe déjà");
        }
        Section section = sectionRepository.findById(dto.getSectionId())
                .orElseThrow(() -> new ResourceNotFoundException("Section non trouvée"));
        Couvoir couvoir = new Couvoir();
        couvoir.setNomCouvoir(dto.getNomCouvoir());
        couvoir.setSection(section);
        return convertirEnResponse(couvoirRepository.save(couvoir));
    }

    public List<CouvoirResponse> getAllCouvoirs() {
        return couvoirRepository.findAll().stream().map(this::convertirEnResponse).toList();
    }

    /**
     * Maintenance : ADMIN ou RESPONSABLE de la section COUVOIR.
     * Les incubations en cours ne sont ni supprimées ni modifiées ; seule la création
     * de nouvelles incubations est bloquée (voir IncubationService).
     */
    @Transactional
    public CouvoirResponse changerMaintenance(Integer id, CouvoirMaintenanceRequest dto) {
        autorisationService.exigerResponsableDeSection(AutorisationService.SECTION_COUVOIR);
        Couvoir couvoir = couvoirRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Couvoir non trouvé"));
        couvoir.setEnMaintenance(dto.getEnMaintenance());
        return convertirEnResponse(couvoirRepository.save(couvoir));
    }

    private CouvoirResponse convertirEnResponse(Couvoir couvoir) {
        Section section = couvoir.getSection();
        return new CouvoirResponse(
                couvoir.getId(),
                couvoir.getNomCouvoir(),
                section != null ? section.getId() : null,
                section != null ? section.getNomSection() : null,
                couvoir.isEnMaintenance()
        );
    }
}