package com.oeuficient.couvoir_oeuficient.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.IncubationRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.IncubationResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Chariot;
import com.oeuficient.couvoir_oeuficient.entity.Couvoir;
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
    private final AutorisationService autorisationService;

    public IncubationService(IncubationRepository incubationRepository,
                             LotRepository lotRepository,
                             ChariotRepository chariotRepository,
                            AutorisationService autorisationService) {
        this.incubationRepository = incubationRepository;
        this.lotRepository = lotRepository;
        this.chariotRepository = chariotRepository;
         this.autorisationService = autorisationService;
    }

    public PageResponse<IncubationResponse> getAllIncubations(int page, int size) {
        return PageResponse.from(
                incubationRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
                        .map(this::convertirEnResponse)
        );
    }

    @Transactional
    public IncubationResponse creerIncubation(IncubationRequest dto) {

        autorisationService.exigerResponsableDeSection(
                AutorisationService.SECTION_COUVOIR);

        // Verrous pessimistes (lot puis chariot) : pas de double décrément de stock
        // ni de double occupation d'un chariot en cas de requêtes simultanées
        Lot lot = lotRepository.findByIdForUpdate(dto.getLotId())
                .orElseThrow(() -> new ResourceNotFoundException("Lot non trouvé"));

        Chariot chariot = chariotRepository.findByIdForUpdate(dto.getChariotId())
                .orElseThrow(() -> new ResourceNotFoundException("Chariot non trouvé"));

        // Couvoir en maintenance : aucune nouvelle incubation
        Couvoir couvoir = chariot.getCouvoir();
        if (couvoir != null && couvoir.isEnMaintenance()) {
            throw new ConflictException("Le couvoir « " + couvoir.getNomCouvoir()
                    + " » est en maintenance : aucune incubation ne peut y démarrer");
        }

        // Chariot déjà utilisé par une incubation active
        if (incubationRepository.countActivesByChariotId(chariot.getId()) > 0) {
            throw new ConflictException("Ce chariot est déjà utilisé par une incubation active");
        }

        if (lot.getQuantiteOeuf() == null || lot.getQuantiteOeuf() < 0) {
            throw new ConflictException("Stock du lot invalide");
        }

        if (dto.getQuantiteOeufPlacee() == null
                || dto.getQuantiteOeufPlacee() <= 0) {
            throw new BusinessException("La quantité doit être supérieure à 0");
        }

        if (dto.getQuantiteOeufPlacee() > lot.getQuantiteOeuf()) {
            throw new BusinessException("Quantité supérieure au stock du lot");
        }

        // Capacité : plafonnée à 4 928 œufs (88 x 14 x 4)
        if (dto.getQuantiteOeufPlacee() > Chariot.CAPACITE_MAX_OEUFS) {
            throw new BusinessException("Dépasse la capacité du chariot ("
                    + Chariot.CAPACITE_MAX_OEUFS + " œufs maximum)");
        }

        Espece espece = lot.getEspece();
        if (espece == null || espece.getDureeIncubation() == null) {
            throw new ConflictException(
                    "Le lot n'a pas d'espèce ou de durée d'incubation définie");
        }

        LocalDate dateFin = dto.getDateDebutIncubation()
                .plusDays(espece.getDureeIncubation());

        Incubation incubation = new Incubation();
        incubation.setQuantiteOeufPlacee(dto.getQuantiteOeufPlacee());
        incubation.setStatut(Incubation.STATUT_EN_COURS); // décidé par le backend
        incubation.setDateDebutIncubation(dto.getDateDebutIncubation());
        incubation.setDateFinIncubation(dateFin);
        incubation.setLot(lot);
        incubation.setChariot(chariot);

        // Le reliquat reste en stock dans le lot
        lot.setQuantiteOeuf(lot.getQuantiteOeuf() - dto.getQuantiteOeufPlacee());
        lotRepository.save(lot);

        return convertirEnResponse(incubationRepository.save(incubation));
    }

       private IncubationResponse convertirEnResponse(Incubation incubation) {
        Lot lot = incubation.getLot();
        Chariot chariot = incubation.getChariot();
        Couvoir couvoir = chariot != null ? chariot.getCouvoir() : null;
        Espece espece = lot != null ? lot.getEspece() : null;
        return new IncubationResponse(
                incubation.getId(),
                incubation.getQuantiteOeufPlacee(),
                incubation.getStatut(),
                incubation.getDateDebutIncubation(),
                incubation.getDateFinIncubation(),
                lot != null ? lot.getId() : null,
                lot != null ? lot.getNumLot() : null,
                chariot != null ? chariot.getId() : null,
                chariot != null ? chariot.getNomChariot() : null,
                couvoir != null ? couvoir.getId() : null,
                couvoir != null ? couvoir.getNomCouvoir() : null,
                espece != null ? espece.getId() : null,
                espece != null ? espece.getNomEspece() : null
        );
    }
}