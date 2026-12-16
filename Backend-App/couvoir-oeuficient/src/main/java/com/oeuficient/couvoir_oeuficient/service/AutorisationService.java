package com.oeuficient.couvoir_oeuficient.service;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.AuthenticationCredentialsNotFoundException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.oeuficient.couvoir_oeuficient.entity.User;
import com.oeuficient.couvoir_oeuficient.repository.UserRepository;

@Service
public class AutorisationService {

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_RESPONSABLE = "RESPONSABLE";
    public static final String SECTION_COUVOIR = "COUVOIR";
    public static final String SECTION_ECLOSOIR = "ECLOSOIR";

    private final UserRepository userRepository;

    public AutorisationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Utilisateur authentifié, relu en base (rôle et section jamais lus depuis la requête). */
    public User getUtilisateurCourant() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new AuthenticationCredentialsNotFoundException("Authentification requise");
        }

        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AuthenticationCredentialsNotFoundException(
                        "Utilisateur authentifié introuvable"));
    }

    /**
     * ADMIN : autorisé. RESPONSABLE : autorisé uniquement dans la section donnée.
     * Tout autre rôle (EMPLOYEE, MAINTENANCE...) : refusé (403).
     */
    public void exigerResponsableDeSection(String nomSection) {
        User utilisateur = getUtilisateurCourant();
        String role = utilisateur.getRole() != null
                ? utilisateur.getRole().getNomRole() : null;

        if (ROLE_ADMIN.equalsIgnoreCase(role)) {
            return;
        }

        boolean autorise = ROLE_RESPONSABLE.equalsIgnoreCase(role)
                && utilisateur.getSection() != null
                && nomSection.equalsIgnoreCase(utilisateur.getSection().getNomSection());

        if (!autorise) {
            throw new AccessDeniedException(
                    "Opération réservée aux responsables de la section " + nomSection);
        }
    }
}