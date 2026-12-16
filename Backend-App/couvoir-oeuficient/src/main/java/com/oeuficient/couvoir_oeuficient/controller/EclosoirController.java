package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.EclosoirRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.EclosoirResponse;
import com.oeuficient.couvoir_oeuficient.service.EclosoirService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/eclosoirs")
public class EclosoirController {

    private final EclosoirService eclosoirService;

    public EclosoirController(EclosoirService eclosoirService) {
        this.eclosoirService = eclosoirService;
    }

    @PostMapping
    public EclosoirResponse creerEclosoir(@Valid @RequestBody EclosoirRequest dto) {
        return eclosoirService.creerEclosoir(dto);
    }

    @PostMapping("/{id}/fin-nettoyage")
    public EclosoirResponse terminerNettoyage(@PathVariable Integer id) {
        return eclosoirService.terminerNettoyage(id);
    }

    @GetMapping
    public List<EclosoirResponse> getEclosoirs() {
        return eclosoirService.getAllEclosoirs();
    }
}