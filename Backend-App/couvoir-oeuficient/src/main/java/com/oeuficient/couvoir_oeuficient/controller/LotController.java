package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.oeuficient.couvoir_oeuficient.dto.request.LotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.entity.Lot;
import com.oeuficient.couvoir_oeuficient.service.LotService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/lots")
public class LotController {

    private final LotService lotService;

    public LotController(LotService lotService) {
        this.lotService = lotService;
    }

    @PostMapping
    public Lot creerLot(@Valid @RequestBody LotRequest dto) {
        return lotService.creerLot(dto);
    }

    @GetMapping
    public PageResponse<Lot> getLots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return lotService.getAllLots(page, size);
    }
}