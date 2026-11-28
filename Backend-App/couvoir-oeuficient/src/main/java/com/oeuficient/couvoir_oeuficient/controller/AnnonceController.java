package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.AnnonceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.AnnonceResponse;
import com.oeuficient.couvoir_oeuficient.service.AnnonceService;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/annonces")
public class AnnonceController {

    private final AnnonceService annonceService;

    public AnnonceController(AnnonceService annonceService) {
        this.annonceService = annonceService;
    }

    @PostMapping
    public AnnonceResponse creerAnnonce(@Valid @RequestBody AnnonceRequest request) {
        return annonceService.creerAnnonce(request);
    }

    @GetMapping
    public List<AnnonceResponse> getAnnonces() {
        return annonceService.getAllAnnonces();
    }
}