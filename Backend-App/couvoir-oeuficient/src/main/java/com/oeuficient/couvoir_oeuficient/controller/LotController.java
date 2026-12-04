package com.oeuficient.couvoir_oeuficient.controller;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.LotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.LotResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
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
    public LotResponse creerLot(@Valid @RequestBody LotRequest dto) {
        return lotService.creerLot(dto);
    }

    @GetMapping
    public PageResponse<LotResponse> getLots(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return lotService.getAllLots(page, size);
    }
}