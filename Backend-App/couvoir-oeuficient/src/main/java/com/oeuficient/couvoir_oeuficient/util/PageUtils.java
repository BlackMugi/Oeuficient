package com.oeuficient.couvoir_oeuficient.util;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

public final class PageUtils {

    private static final int TAILLE_MAX = 50;

    private PageUtils() {
    }

    /** Page la plus récente en premier (id décroissant). */
    public static Pageable plusRecentEnPremier(int page, int size) {
        return of(page, size, Sort.by(Sort.Order.desc("id")));
    }

    public static Pageable of(int page, int size, Sort sort) {
        int pageValide = Math.max(page, 0);
        int tailleValide = Math.min(Math.max(size, 1), TAILLE_MAX);
        return PageRequest.of(pageValide, tailleValide, sort);
    }
}