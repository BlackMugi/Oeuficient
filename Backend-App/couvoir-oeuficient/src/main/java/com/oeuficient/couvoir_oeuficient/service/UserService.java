package com.oeuficient.couvoir_oeuficient.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.dto.request.UserRequest;
import com.oeuficient.couvoir_oeuficient.dto.response.PageResponse;
import com.oeuficient.couvoir_oeuficient.dto.response.UserResponse;
import com.oeuficient.couvoir_oeuficient.entity.Role;
import com.oeuficient.couvoir_oeuficient.entity.Section;
import com.oeuficient.couvoir_oeuficient.entity.User;
import com.oeuficient.couvoir_oeuficient.exception.BusinessException;
import com.oeuficient.couvoir_oeuficient.exception.ConflictException;
import com.oeuficient.couvoir_oeuficient.exception.ResourceNotFoundException;
import com.oeuficient.couvoir_oeuficient.repository.RoleRepository;
import com.oeuficient.couvoir_oeuficient.repository.SectionRepository;
import com.oeuficient.couvoir_oeuficient.repository.UserRepository;
import com.oeuficient.couvoir_oeuficient.util.PageUtils;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final SectionRepository sectionRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository,
                       RoleRepository roleRepository,
                       SectionRepository sectionRepository,
                       PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.sectionRepository = sectionRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse creerUser(UserRequest dto) {
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new ConflictException("Cet email est déjà utilisé");
        }

        Role role = roleRepository.findById(dto.getRoleId())
                .orElseThrow(() -> new ResourceNotFoundException("Rôle non trouvé"));

        User user = new User();
        user.setNom(dto.getNom());
        user.setPrenom(dto.getPrenom());
        user.setEmail(dto.getEmail());

        // Hashage du mot de passe avant l'enregistrement
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);
        user.setPhotoUrl(dto.getPhotoUrl());

        // Affecter la section seulement si ce n'est pas un admin
        if (!role.getNomRole().equalsIgnoreCase("ADMIN")) {
            if (dto.getSectionId() == null) {
                throw new BusinessException("La section est obligatoire pour ce rôle");
            }
            Section section = sectionRepository.findById(dto.getSectionId())
                    .orElseThrow(() -> new ResourceNotFoundException("Section non trouvée"));
            user.setSection(section);
        } else {
            user.setSection(null);
        }

        return convertirEnResponse(userRepository.save(user));
    }

    public PageResponse<UserResponse> getAllUsers(int page, int size) {
        return PageResponse.from(
                userRepository.findAll(PageUtils.plusRecentEnPremier(page, size))
                        .map(this::convertirEnResponse)
        );
    }

    // Le mot de passe n'est jamais copié dans la réponse
    private UserResponse convertirEnResponse(User user) {
        Role role = user.getRole();
        Section section = user.getSection();
        return new UserResponse(
                user.getId(),
                user.getNom(),
                user.getPrenom(),
                user.getEmail(),
                user.getPhotoUrl(),
                role != null ? role.getId() : null,
                role != null ? role.getNomRole() : null,
                section != null ? section.getId() : null,
                section != null ? section.getNomSection() : null
        );
    }
}