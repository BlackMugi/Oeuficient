package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.AnnonceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.AnnonceResponse;
import com.oeuficient.couvoir_oeuficient.entity.Annonce;
import com.oeuficient.couvoir_oeuficient.entity.User;
import com.oeuficient.couvoir_oeuficient.repository.AnnonceRepository;
import com.oeuficient.couvoir_oeuficient.repository.UserRepository;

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
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        Annonce annonce = new Annonce();
        annonce.setType(request.getType());
        annonce.setTitre(request.getTitre());
        annonce.setDescription(request.getDescription());
        annonce.setDateAnnonce(request.getDateAnnonce());
        annonce.setUser(user);

        Annonce annonceEnregistree = annonceRepository.save(annonce);

        return convertirEnResponse(annonceEnregistree);
    }

    public List<AnnonceResponse> getAllAnnonces() {
        return annonceRepository.findAll()
                .stream()
                .map(this::convertirEnResponse)
                .toList();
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
