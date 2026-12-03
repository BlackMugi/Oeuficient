package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.oeuficient.couvoir_oeuficient.dto.request.EclosionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Eclosion;
import com.oeuficient.couvoir_oeuficient.service.EclosionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/eclosions")
public class EclosionController {

    private final EclosionService eclosionService;

    public EclosionController(EclosionService eclosionService) {
        this.eclosionService = eclosionService;
    }

    @PostMapping
    public Eclosion creerEclosion(@Valid @RequestBody EclosionRequest dto) {
        return eclosionService.creerEclosion(dto);
    }

    @GetMapping
    public PageResponse<Eclosion> getEclosions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return eclosionService.getAllEclosions(page, size);
    }
}