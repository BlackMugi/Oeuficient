package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.IncubationRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.IncubationResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.service.IncubationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/incubations")
public class IncubationController {

    private final IncubationService incubationService;

    public IncubationController(IncubationService incubationService) {
        this.incubationService = incubationService;
    }

    @PostMapping
    public IncubationResponse creerIncubation(@Valid @RequestBody IncubationRequest dto) {
        return incubationService.creerIncubation(dto);
    }

    @GetMapping
    public PageResponse<IncubationResponse> getIncubations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return incubationService.getAllIncubations(page, size);
    }
}