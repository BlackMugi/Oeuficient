package com.oeuficient.couvoir_oeuficient.controller;

import java.util.List;

import org.springframework.web.bind.annotation.*;

import com.oeuficient.couvoir_oeuficient.dto.request.RoleRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.RoleResponse;
import com.oeuficient.couvoir_oeuficient.service.RoleService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    private final RoleService roleService;

    public RoleController(RoleService roleService) {
        this.roleService = roleService;
    }

    @PostMapping
    public RoleResponse creerRole(@Valid @RequestBody RoleRequest dto) {
        return roleService.creerRole(dto);
    }

    @GetMapping
    public List<RoleResponse> getRoles() {
        return roleService.getAllRoles();
    }
}