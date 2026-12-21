package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.CouvoirMaintenanceRequest;
import com.oeuficient.couvoir_oeuficient.dto.request.CouvoirRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.CouvoirResponse;
import com.oeuficient.couvoir_oeuficient.service.CouvoirService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/couvoirs")
public class CouvoirController {

    private final CouvoirService couvoirService;

    public CouvoirController(CouvoirService couvoirService) {
        this.couvoirService = couvoirService;
    }

    @PostMapping
    public CouvoirResponse creerCouvoir(@Valid @RequestBody CouvoirRequest dto) {
        return couvoirService.creerCouvoir(dto);
    }

    @PatchMapping("/{id}/maintenance")
    public CouvoirResponse changerMaintenance(@PathVariable Integer id,
                                              @Valid @RequestBody CouvoirMaintenanceRequest dto) {
        return couvoirService.changerMaintenance(id, dto);
    }

    @GetMapping
    public List<CouvoirResponse> getCouvoirs() {
        return couvoirService.getAllCouvoirs();
    }
}