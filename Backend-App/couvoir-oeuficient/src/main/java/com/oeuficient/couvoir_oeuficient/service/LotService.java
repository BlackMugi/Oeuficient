package com.oeuficient.couvoir_oeuficient.service;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.LotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.LotResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.EspeceRepository;
import com.oeuficient.couvoir_oeuficient.repository.LotRepository;
import com.oeuficient.couvoir_oeuficient.util.PageUtils;

@Service
public class LotService {

    private final LotRepository lotRepository;
    private final EspeceRepository especeRepository;

    public LotService(LotRepository lotRepository,
                      EspeceRepository especeRepository) {
        this.lotRepository = lotRepository;
        this.especeRepository = especeRepository;
    }

    public LotResponse creerLot(LotRequest dto) {

        if (lotRepository.existsByNumLot(dto.getNumLot())) {
            throw new ConflictException("Ce numéro de lot existe déjà");
        }

        Lot lot = new Lot();
        lot.setNumLot(dto.getNumLot());
        lot.setQuantiteOeuf(dto.getQuantiteOeuf());
        lot.setFournisseur(dto.getFournisseur());
        lot.setDateArrivee(dto.getDateArrivee());
        lot.setStatut(dto.getStatut());

        Espece espece = especeRepository.findById(dto.getEspeceId())
                .orElseThrow(() -> new ResourceNotFoundException("Espèce non trouvée"));
        lot.setEspece(espece);

        return convertirEnResponse(lotRepository.save(lot));
    }

    public PageResponse<LotResponse> getAllLots(int page, int size) {
        return PageResponse.from(
                lotRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
                        .map(this::convertirEnResponse)
        );
    }

    private LotResponse convertirEnResponse(Lot lot) {
        Espece espece = lot.getEspece();
        return new LotResponse(
                lot.getId(),
                lot.getNumLot(),
                lot.getQuantiteOeuf(),
                lot.getFournisseur(),
                lot.getDateArrivee(),
                lot.getStatut(),
                espece != null ? espece.getId() : null,
                espece != null ? espece.getNomEspece() : null
        );
    }
}