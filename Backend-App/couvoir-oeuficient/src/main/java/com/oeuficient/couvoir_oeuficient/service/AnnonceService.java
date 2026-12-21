package com.oeuficient.couvoir_oeuficient.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.AnnonceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.AnnonceResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Annonce;
import com.oeuficient.couvoir_oeuficient.entity.User;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.AnnonceRepository;
import com.oeuficient.couvoir_oeuficient.repository.UserRepository;
import com.oeuficient.couvoir_oeuficient.util.PageUtils;

@Service
public class AnnonceService {

    private final AnnonceRepository annonceRepository;
    private final UserRepository userRepository;

    public AnnonceService(
            AnnonceRepository annonceRepository,
            UserRepository userRepository) {
        this.annonceRepository = annonceRepository;
        this.userRepository = userRepository;
    }

    public AnnonceResponse creerAnnonce(AnnonceRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé"));

        Annonce annonce = new Annonce();
        annonce.setType(request.getType());
        annonce.setTitre(request.getTitre());
        annonce.setDescription(request.getDescription());
        annonce.setDateAnnonce(request.getDateAnnonce());
        annonce.setUser(user);

        Annonce annonceEnregistree = annonceRepository.save(annonce);

        return convertirEnResponse(annonceEnregistree);
    }

    public PageResponse<AnnonceResponse> getAllAnnonces(int page, int size) {
        // Date de l'annonce la plus récente d'abord, puis id décroissant
        Pageable pageable = PageUtils.of(
                page,
                size,
                Sort.by(Sort.Order.desc("dateAnnonce"), Sort.Order.desc("id"))
        );

        Page<AnnonceResponse> resultat = annonceRepository
                .findAll(pageable)
                .map(this::convertirEnResponse);

        return PageResponse.from(resultat);
    }

    private AnnonceResponse convertirEnResponse(Annonce annonce) {
        return new AnnonceResponse(
                annonce.getId(),
                annonce.getType(),
                annonce.getTitre(),
                annonce.getDescription(),
                annonce.getDateAnnonce()
        );
    }
}