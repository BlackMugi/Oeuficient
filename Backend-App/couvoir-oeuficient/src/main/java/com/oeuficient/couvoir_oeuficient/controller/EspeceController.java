package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.EspeceRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EspeceResponse;
import com.oeuficient.couvoir_oeuficient.service.EspeceService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/especes")
public class EspeceController {

    private final EspeceService especeService;

    public EspeceController(EspeceService especeService) {
        this.especeService = especeService;
    }

    @PostMapping
    public EspeceResponse creerEspece(@Valid @RequestBody EspeceRequest dto) {
        return especeService.creerEspece(dto);
    }

    @GetMapping
    public List<EspeceResponse> getEspeces() {
        return especeService.getAllEspeces();
    }
}