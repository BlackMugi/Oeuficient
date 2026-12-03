package com.oeuficient.couvoir_oeuficient.service;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.LotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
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

    public Lot creerLot(LotRequest dto) {

        Lot lot = new Lot();
        lot.setNumLot(dto.getNumLot());
        lot.setQuantiteOeuf(dto.getQuantiteOeuf());
        lot.setFournisseur(dto.getFournisseur());
        lot.setDateArrivee(dto.getDateArrivee());
        lot.setStatut(dto.getStatut());

        Espece espece = especeRepository.findById(dto.getEspeceId())
                .orElseThrow(() -> new RuntimeException("Espèce non trouvée"));
        lot.setEspece(espece);

        return lotRepository.save(lot);
    }

    public PageResponse<Lot> getAllLots(int page, int size) {
        return PageResponse.from(
                lotRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
        );
    }
}