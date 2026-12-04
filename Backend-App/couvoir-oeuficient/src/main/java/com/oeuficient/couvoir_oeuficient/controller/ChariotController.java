package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.ChariotRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.ChariotResponse;
import com.oeuficient.couvoir_oeuficient.service.ChariotService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/chariots")
public class ChariotController {

    private final ChariotService chariotService;

    public ChariotController(ChariotService chariotService) {
        this.chariotService = chariotService;
    }

    @PostMapping
    public ChariotResponse creerChariot(@Valid @RequestBody ChariotRequest dto) {
        return chariotService.creerChariot(dto);
    }

    @GetMapping
    public List<ChariotResponse> getChariots() {
        return chariotService.getAllChariots();
    }
}