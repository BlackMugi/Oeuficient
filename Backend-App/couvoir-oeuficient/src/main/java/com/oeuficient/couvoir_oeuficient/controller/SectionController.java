package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.SectionRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.SectionResponse;
import com.oeuficient.couvoir_oeuficient.service.SectionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/sections")
public class SectionController {

    private final SectionService sectionService;

    public SectionController(SectionService sectionService) {
        this.sectionService = sectionService;
    }

    @PostMapping
    public SectionResponse creerSection(@Valid @RequestBody SectionRequest dto) {
        return sectionService.creerSection(dto);
    }

    @GetMapping
    public List<SectionResponse> getSections() {
        return sectionService.getAllSections();
    }
}