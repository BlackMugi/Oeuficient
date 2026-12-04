package com.oeuficient.couvoir_oeuficient.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.EclosionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EclosionResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Eclosion;
import com.oeuficient.couvoir_oeuficient.entity.Eclosoir;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.entity.Incubation;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
import com.oeuficient.couvoir_oeuficient.exception.BusinessException;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.EclosionRepository;
import com.oeuficient.couvoir_oeuficient.repository.EclosoirRepository;
import com.oeuficient.couvoir_oeuficient.repository.IncubationRepository;
import com.oeuficient.couvoir_oeuficient.util.PageUtils;

@Service
public class EclosionService {

    private final EclosionRepository eclosionRepository;
    private final EclosoirRepository eclosoirRepository;
    private final IncubationRepository incubationRepository;

    public EclosionService(EclosionRepository eclosionRepository,
                           EclosoirRepository eclosoirRepository,
                           IncubationRepository incubationRepository) {
        this.eclosionRepository = eclosionRepository;
        this.eclosoirRepository = eclosoirRepository;
        this.incubationRepository = incubationRepository;
    }

    @Transactional
    public EclosionResponse creerEclosion(EclosionRequest dto) {

        // Incubation explicitement choisie
        Incubation incubation = incubationRepository.findById(dto.getIncubationId())
                .orElseThrow(() -> new ResourceNotFoundException("Incubation non trouvée"));

        // Une incubation = une seule éclosion (relation OneToOne)
        if (eclosionRepository.existsByIncubationId(incubation.getId())) {
            throw new ConflictException(
                    "Une éclosion est déjà enregistrée pour cette incubation");
        }

        Lot lot = incubation.getLot();
        if (lot == null) {
            throw new ConflictException("Cette incubation n'est associée à aucun lot");
        }

        // Si le lot est fourni, il doit correspondre à celui de l'incubation
        if (dto.getLotId() != null && !dto.getLotId().equals(lot.getId())) {
            throw new BusinessException("L'incubation sélectionnée n'appartient pas à ce lot");
        }

        Eclosoir eclosoir = eclosoirRepository.findById(dto.getEclosoirId())
                .orElseThrow(() -> new ResourceNotFoundException("Eclosoir non trouvé"));

        Espece espece = lot.getEspece();
        if (espece == null || espece.getDureeEclosion() == null) {
            throw new ConflictException(
                    "Le lot n'a pas d'espèce ou de durée d'éclosion définie");
        }

        // Les poussins sont comparés aux œufs PLACÉS dans l'incubation,
        // et non au stock restant du lot (déjà décrémenté à l'incubation)
        Integer oeufsPlaces = incubation.getQuantiteOeufPlacee();
        if (oeufsPlaces == null) {
            throw new ConflictException("L'incubation n'a pas de quantité d'œufs définie");
        }
        if (dto.getNombrePoussin() > oeufsPlaces) {
            throw new BusinessException("Le nombre de poussins (" + dto.getNombrePoussin()
                    + ") ne peut pas dépasser le nombre d'œufs placés dans l'incubation ("
                    + oeufsPlaces + ")");
        }

        // Début d'éclosion = fin de l'incubation sélectionnée
        LocalDate debut = incubation.getDateFinIncubation();
        if (debut == null) {
            throw new ConflictException("L'incubation n'a pas de date de fin");
        }

        // Fin d'éclosion = début + durée d'éclosion de l'espèce
        LocalDate fin = debut.plusDays(espece.getDureeEclosion());

        Eclosion eclosion = new Eclosion();
        eclosion.setDateDebutEclosion(debut);
        eclosion.setDateFinEclosion(fin);
        eclosion.setNombrePoussin(dto.getNombrePoussin());
        eclosion.setLot(lot);
        eclosion.setIncubation(incubation);
        eclosion.setEclosoir(eclosoir);

        return convertirEnResponse(eclosionRepository.save(eclosion));
    }

    public PageResponse<EclosionResponse> getAllEclosions(int page, int size) {
        return PageResponse.from(
                eclosionRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
                        .map(this::convertirEnResponse)
        );
    }

    private EclosionResponse convertirEnResponse(Eclosion eclosion) {
        Lot lot = eclosion.getLot();
        Incubation incubation = eclosion.getIncubation();
        Eclosoir eclosoir = eclosion.getEclosoir();
        return new EclosionResponse(
                eclosion.getId(),
                eclosion.getDateDebutEclosion(),
                eclosion.getDateFinEclosion(),
                eclosion.getNombrePoussin(),
                lot != null ? lot.getId() : null,
                lot != null ? lot.getNumLot() : null,
                incubation != null ? incubation.getId() : null,
                eclosoir != null ? eclosoir.getId() : null,
                eclosoir != null ? eclosoir.getNomEclosoir() : null
        );
    }
}