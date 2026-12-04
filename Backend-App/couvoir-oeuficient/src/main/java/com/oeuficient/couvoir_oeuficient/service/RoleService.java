package com.oeuficient.couvoir_oeuficient.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.RoleRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.RoleResponse;
import com.oeuficient.couvoir_oeuficient.entity.Role;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.repository.RoleRepository;

@Service
public class RoleService {
    private final RoleRepository roleRepository;

    public RoleService(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    public RoleResponse creerRole(RoleRequest dto) {
        String nom = dto.getNomRole().toUpperCase();

        // On vérifie si le nom est unique (nom tel qu'il est stocké)
        if (roleRepository.existsByNomRole(nom)) {
            throw new ConflictException("Ce rôle existe déjà");
        }

        Role role = new Role();
        role.setNomRole(nom);

        return convertirEnResponse(roleRepository.save(role));
    }

    public List<RoleResponse> getAllRoles() {
        return roleRepository.findAll().stream()
                .map(this::convertirEnResponse)
                .toList();
    }

    private RoleResponse convertirEnResponse(Role role) {
        return new RoleResponse(role.getId(), role.getNomRole());
    }
}