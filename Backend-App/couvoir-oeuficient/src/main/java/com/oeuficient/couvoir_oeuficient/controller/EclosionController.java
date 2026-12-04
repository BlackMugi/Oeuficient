package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.EclosionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EclosionResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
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
    public EclosionResponse creerEclosion(@Valid @RequestBody EclosionRequest dto) {
        return eclosionService.creerEclosion(dto);
    }

    @GetMapping
    public PageResponse<EclosionResponse> getEclosions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return eclosionService.getAllEclosions(page, size);
    }
}