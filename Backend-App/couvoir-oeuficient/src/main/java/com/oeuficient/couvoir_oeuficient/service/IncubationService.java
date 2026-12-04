package com.oeuficient.couvoir_oeuficient.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.IncubationRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.IncubationResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Chariot;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.entity.Incubation;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
import com.oeuficient.couvoir_oeuficient.exception.BusinessException;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.ChariotRepository;
import com.oeuficient.couvoir_oeuficient.repository.IncubationRepository;
import com.oeuficient.couvoir_oeuficient.repository.LotRepository;
import com.oeuficient.couvoir_oeuficient.util.PageUtils;

@Service
public class IncubationService {

    private final IncubationRepository incubationRepository;
    private final LotRepository lotRepository;
    private final ChariotRepository chariotRepository;

    public IncubationService(IncubationRepository incubationRepository,
                             LotRepository lotRepository,
                             ChariotRepository chariotRepository) {
        this.incubationRepository = incubationRepository;
        this.lotRepository = lotRepository;
        this.chariotRepository = chariotRepository;
    }

    public PageResponse<IncubationResponse> getAllIncubations(int page, int size) {
        return PageResponse.from(
                incubationRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
                        .map(this::convertirEnResponse)
        );
    }

    @Transactional
    public IncubationResponse creerIncubation(IncubationRequest dto) {
        Lot lot = lotRepository.findById(dto.getLotId())
                .orElseThrow(() -> new ResourceNotFoundException("Lot non trouvé"));

        Chariot chariot = chariotRepository.findById(dto.getChariotId())
                .orElseThrow(() -> new ResourceNotFoundException("Chariot non trouvé"));

        // Vérifier la disponibilité du stock
        if (lot.getQuantiteOeuf() == null || lot.getQuantiteOeuf() < 0) {
            throw new ConflictException("Stock du lot invalide");
        }

        // Vérifier la quantité placée
        if (dto.getQuantiteOeufPlacee() == null
                || dto.getQuantiteOeufPlacee() <= 0) {
            throw new BusinessException("La quantité doit être supérieure à 0");
        }

        if (dto.getQuantiteOeufPlacee() > lot.getQuantiteOeuf()) {
            throw new BusinessException("Quantité supérieure au stock du lot");
        }

        // Vérifier la capacité du chariot
        if (chariot.getCapaciteMaxOeuf() == null
                || dto.getQuantiteOeufPlacee() > chariot.getCapaciteMaxOeuf()) {
            throw new BusinessException("Dépasse la capacité du chariot");
        }

        // Calcul de la date de fin d'incubation selon l'espèce
        Espece espece = lot.getEspece();
        if (espece == null || espece.getDureeIncubation() == null) {
            throw new ConflictException(
                    "Le lot n'a pas d'espèce ou de durée d'incubation définie");
        }

        LocalDate dateFin = dto.getDateDebutIncubation()
                .plusDays(espece.getDureeIncubation());

        Incubation incubation = new Incubation();
        incubation.setQuantiteOeufPlacee(dto.getQuantiteOeufPlacee());
        incubation.setStatut(dto.getStatut());
        incubation.setDateDebutIncubation(dto.getDateDebutIncubation());
        incubation.setDateFinIncubation(dateFin);
        incubation.setLot(lot);
        incubation.setChariot(chariot);

        // Déduire les œufs du stock du lot
        lot.setQuantiteOeuf(lot.getQuantiteOeuf() - dto.getQuantiteOeufPlacee());
        lotRepository.save(lot);

        return convertirEnResponse(incubationRepository.save(incubation));
    }

    private IncubationResponse convertirEnResponse(Incubation incubation) {
        Lot lot = incubation.getLot();
        Chariot chariot = incubation.getChariot();
        return new IncubationResponse(
                incubation.getId(),
                incubation.getQuantiteOeufPlacee(),
                incubation.getStatut(),
                incubation.getDateDebutIncubation(),
                incubation.getDateFinIncubation(),
                lot != null ? lot.getId() : null,
                lot != null ? lot.getNumLot() : null,
                chariot != null ? chariot.getId() : null,
                chariot != null ? chariot.getNomChariot() : null
        );
    }
}