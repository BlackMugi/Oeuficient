package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.oeuficient.couvoir_oeuficient.dto.request.AnnonceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.AnnonceResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.service.AnnonceService;

import jakarta.validation.Valid;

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
    public PageResponse<AnnonceResponse> getAnnonces(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return annonceService.getAllAnnonces(page, size);
    }
}