package com.oeuficient.couvoir_oeuficient.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.oeuficient.couvoir_oeuficient.dto.request.CollecteRequest;
import com.oeuficient.couvoir_oeuficient.dto.request.EclosionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EclosionResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Eclosion;
import com.oeuficient.couvoir_oeuficient.entity.Eclosoir;
import com.oeuficient.couvoir_oeuficient.entity.Espece;
import com.oeuficient.couvoir_oeuficient.entity.Incubation;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
import com.oeuficient.couvoir_oeuficient.entity.StatutEclosoir;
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
    private final AutorisationService autorisationService;

    public EclosionService(EclosionRepository eclosionRepository,
                           EclosoirRepository eclosoirRepository,
                           IncubationRepository incubationRepository,
                           AutorisationService autorisationService) {
        this.eclosionRepository = eclosionRepository;
        this.eclosoirRepository = eclosoirRepository;
        this.incubationRepository = incubationRepository;
        this.autorisationService = autorisationService;
    }

    /** Démarrage d'une éclosion : le nombre de poussins n'est connu qu'à la collecte. */
    @Transactional
    public EclosionResponse creerEclosion(EclosionRequest dto) {
        autorisationService.exigerResponsableDeSection(AutorisationService.SECTION_ECLOSOIR);

        // Verrou : deux transferts simultanés de la même incubation sont impossibles
        Incubation incubation = incubationRepository.findByIdForUpdate(dto.getIncubationId())
                .orElseThrow(() -> new ResourceNotFoundException("Incubation non trouvée"));

        if (eclosionRepository.existsByIncubationId(incubation.getId())) {
            throw new ConflictException("Une éclosion est déjà enregistrée pour cette incubation");
        }
        if (!Incubation.STATUT_EN_COURS.equals(incubation.getStatut())) {
            throw new ConflictException("L'incubation n'est pas en cours (statut : "
                    + incubation.getStatut() + ")");
        }

        Lot lot = incubation.getLot();
        if (lot == null) {
            throw new ConflictException("Cette incubation n'est associée à aucun lot");
        }
        if (dto.getLotId() != null && !dto.getLotId().equals(lot.getId())) {
            throw new BusinessException("L'incubation sélectionnée n'appartient pas à ce lot");
        }

        LocalDate debut = incubation.getDateFinIncubation();
        if (debut == null) {
            throw new ConflictException("L'incubation n'a pas de date de fin");
        }
        // Pas de transfert anticipé (aucune dérogation métier n'a été décidée)
        if (LocalDate.now().isBefore(debut)) {
            throw new ConflictException("Le transfert n'est pas possible avant la fin "
                    + "d'incubation prévue (" + debut + ")");
        }

        Espece espece = lot.getEspece();
        if (espece == null || espece.getDureeEclosion() == null) {
            throw new ConflictException("Le lot n'a pas d'espèce ou de durée d'éclosion définie");
        }

        Eclosoir eclosoir = eclosoirRepository.findByIdForUpdate(dto.getEclosoirId())
                .orElseThrow(() -> new ResourceNotFoundException("Eclosoir non trouvé"));
        if (eclosoir.getStatut() != StatutEclosoir.DISPONIBLE) {
            throw new ConflictException("Cet éclosoir n'est pas disponible (statut : "
                    + eclosoir.getStatut() + ")");
        }
        if (eclosionRepository
                .existsByEclosoirIdAndDateCollecteIsNullAndNombrePoussinIsNull(eclosoir.getId())) {
            throw new ConflictException("Une éclosion est déjà en cours dans cet éclosoir");
        }

        Eclosion eclosion = new Eclosion();
        eclosion.setDateDebutEclosion(debut);
        eclosion.setDateFinEclosion(debut.plusDays(espece.getDureeEclosion()));
        eclosion.setLot(lot);
        eclosion.setIncubation(incubation);
        eclosion.setEclosoir(eclosoir);

        // Les œufs quittent le chariot : incubation terminée => chariot libéré
        incubation.setStatut(Incubation.STATUT_TERMINEE);
        incubationRepository.save(incubation);
        eclosoir.setStatut(StatutEclosoir.EN_ECLOSION);
        eclosoirRepository.save(eclosoir);

        return convertirEnResponse(eclosionRepository.save(eclosion));
    }

    /** Collecte des poussins : nombre réel + date réelle, éclosoir -> EN_NETTOYAGE. */
    @Transactional
    public EclosionResponse collecterPoussins(Integer eclosionId, CollecteRequest dto) {

        autorisationService.exigerResponsableDeSection(
                AutorisationService.SECTION_ECLOSOIR);

        // Verrou sur l'éclosion : empêche deux collectes simultanées
        Eclosion eclosion = eclosionRepository.findByIdForUpdate(eclosionId)
                .orElseThrow(() -> new ResourceNotFoundException("Eclosion non trouvée"));

        if (eclosion.getDateCollecte() != null || eclosion.getNombrePoussin() != null) {
            throw new ConflictException(
                    "Les poussins de cette éclosion ont déjà été collectés");
        }

        LocalDate dateFinPrevue = eclosion.getDateFinEclosion();
        if (dateFinPrevue == null) {
            throw new ConflictException("L'éclosion n'a pas de date de fin prévue");
        }
        LocalDate aujourdhui = LocalDate.now();
        if (aujourdhui.isBefore(dateFinPrevue)) {
            throw new ConflictException("La collecte n'est pas possible avant la date de fin "
                    + "d'éclosion prévue (" + dateFinPrevue + ")");
        }

        if (eclosion.getEclosoir() == null) {
            throw new ConflictException("Cette éclosion n'est associée à aucun éclosoir");
        }
        Eclosoir eclosoir = eclosoirRepository
                .findByIdForUpdate(eclosion.getEclosoir().getId())
                .orElseThrow(() -> new ResourceNotFoundException("Eclosoir non trouvé"));

        if (eclosoir.getStatut() != StatutEclosoir.EN_ECLOSION) {
            throw new ConflictException("L'éclosoir n'est pas en éclosion (statut : "
                    + eclosoir.getStatut() + ")");
        }

        Incubation incubation = eclosion.getIncubation();
        if (incubation == null || incubation.getQuantiteOeufPlacee() == null) {
            throw new ConflictException(
                    "L'incubation associée n'a pas de quantité d'œufs définie");
        }
        if (dto.getNombrePoussin() > incubation.getQuantiteOeufPlacee()) {
            throw new BusinessException("Le nombre de poussins (" + dto.getNombrePoussin()
                    + ") ne peut pas dépasser le nombre d'œufs placés dans l'incubation ("
                    + incubation.getQuantiteOeufPlacee() + ")");
        }

        eclosion.setNombrePoussin(dto.getNombrePoussin());
        eclosion.setDateCollecte(aujourdhui);

        eclosoir.setStatut(StatutEclosoir.EN_NETTOYAGE);
        eclosoirRepository.save(eclosoir);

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
        Espece espece = lot != null ? lot.getEspece() : null;
        return new EclosionResponse(
                eclosion.getId(),
                eclosion.getDateDebutEclosion(),
                eclosion.getDateFinEclosion(),
                eclosion.getNombrePoussin(),
                lot != null ? lot.getId() : null,
                lot != null ? lot.getNumLot() : null,
                incubation != null ? incubation.getId() : null,
                eclosoir != null ? eclosoir.getId() : null,
                eclosoir != null ? eclosoir.getNomEclosoir() : null,
                eclosion.getDateCollecte(),
                eclosoir != null && eclosoir.getStatut() != null ? eclosoir.getStatut().name() : null,
                incubation != null ? incubation.getQuantiteOeufPlacee() : null,
                espece != null ? espece.getNomEspece() : null
        );
    }
}