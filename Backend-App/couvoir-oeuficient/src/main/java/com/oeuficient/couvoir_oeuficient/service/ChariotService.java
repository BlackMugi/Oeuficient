package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.ChariotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.ChariotResponse;
import com.oeuficient.couvoir_oeuficient.entity.Chariot;
import com.oeuficient.couvoir_oeuficient.entity.Couvoir;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.ChariotRepository;
import com.oeuficient.couvoir_oeuficient.repository.CouvoirRepository;

@Service
public class ChariotService {

    private final ChariotRepository chariotRepository;
    private final CouvoirRepository couvoirRepository;

    public ChariotService(ChariotRepository chariotRepository,
                          CouvoirRepository couvoirRepository) {
        this.chariotRepository = chariotRepository;
        this.couvoirRepository = couvoirRepository;
    }

    public ChariotResponse creerChariot(ChariotRequest dto) {

        if (chariotRepository.existsByNomChariot(dto.getNomChariot())) {
            throw new ConflictException("Ce chariot existe déjà");
        }

        Couvoir couvoir = couvoirRepository.findById(dto.getCouvoirId())
                .orElseThrow(() -> new ResourceNotFoundException("Couvoir non trouvé"));

        Chariot chariot = new Chariot();
        chariot.setNomChariot(dto.getNomChariot());
        chariot.setCapaciteMaxOeuf(dto.getCapaciteMaxOeuf());
        chariot.setStatut(dto.getStatut());
        chariot.setCouvoir(couvoir);

        return convertirEnResponse(chariotRepository.save(chariot));
    }

    public List<ChariotResponse> getAllChariots() {
        return chariotRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private ChariotResponse convertirEnResponse(Chariot chariot) {
        Couvoir couvoir = chariot.getCouvoir();
        return new ChariotResponse(
                chariot.getId(),
                chariot.getNomChariot(),
                chariot.getCapaciteMaxOeuf(),
                chariot.getStatut(),
                couvoir != null ? couvoir.getId() : null,
                couvoir != null ? couvoir.getNomCouvoir() : null
        );
    }
}