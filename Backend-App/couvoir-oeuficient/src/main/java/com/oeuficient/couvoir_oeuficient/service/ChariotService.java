package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.ChariotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.ChariotResponse;
import com.oeuficient.couvoir_oeuficient.entity.Chariot;
import com.oeuficient.couvoir_oeuficient.entity.Couvoir;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.ChariotRepository;
import com.oeuficient.couvoir_oeuficient.repository.CouvoirRepository;
import com.oeuficient.couvoir_oeuficient.repository.IncubationRepository;

@Service
public class ChariotService {

    public static final String STATUT_DISPONIBLE = "DISPONIBLE";
    public static final String STATUT_OCCUPE = "OCCUPE";

    private final ChariotRepository chariotRepository;
    private final CouvoirRepository couvoirRepository;
    private final IncubationRepository incubationRepository;

    public ChariotService(ChariotRepository chariotRepository,
                          CouvoirRepository couvoirRepository,
                          IncubationRepository incubationRepository) {
        this.chariotRepository = chariotRepository;
        this.couvoirRepository = couvoirRepository;
        this.incubationRepository = incubationRepository;
    }

    @Transactional
    public ChariotResponse creerChariot(ChariotRequest dto) {
        if (chariotRepository.existsByNomChariot(dto.getNomChariot())) {
            throw new ConflictException("Ce chariot existe déjà");
        }
        Couvoir couvoir = couvoirRepository.findById(dto.getCouvoirId())
                .orElseThrow(() -> new ResourceNotFoundException("Couvoir non trouvé"));
        if (chariotRepository.countByCouvoirId(couvoir.getId()) >= Couvoir.MAX_CHARIOTS) {
            throw new ConflictException("Ce couvoir contient déjà "
                    + Couvoir.MAX_CHARIOTS + " chariots (maximum)");
        }
        Chariot chariot = new Chariot();
        chariot.setNomChariot(dto.getNomChariot());
        chariot.setCapaciteMaxOeuf(Chariot.CAPACITE_MAX_OEUFS); // constante métier
        chariot.setCouvoir(couvoir);
        return convertirEnResponse(chariotRepository.save(chariot), false);
    }

    @Transactional(readOnly = true)
    public List<ChariotResponse> getAllChariots() {
        Set<Integer> occupes = incubationRepository.findIdsChariotsOccupes();
        return chariotRepository.findAll().stream()
                .map(c -> convertirEnResponse(c, occupes.contains(c.getId())))
                .toList();
    }

    // Disponibilité déduite des incubations actives : une seule source de vérité
    private ChariotResponse convertirEnResponse(Chariot chariot, boolean occupe) {
        Couvoir couvoir = chariot.getCouvoir();
        return new ChariotResponse(
                chariot.getId(),
                chariot.getNomChariot(),
                Chariot.CAPACITE_MAX_OEUFS,
                occupe ? STATUT_OCCUPE : STATUT_DISPONIBLE,
                couvoir != null ? couvoir.getId() : null,
                couvoir != null ? couvoir.getNomCouvoir() : null
        );
    }
}