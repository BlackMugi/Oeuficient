package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.oeuficient.couvoir_oeuficient.dto.request.IncubationRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Incubation;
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
    public Incubation creerIncubation(@Valid @RequestBody IncubationRequest dto) {
        return incubationService.creerIncubation(dto);
    }

    @GetMapping
    public PageResponse<Incubation> getIncubations(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return incubationService.getAllIncubations(page, size);
    }
}