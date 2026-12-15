package com.khirbladna.api.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Catégories autorisées pour les produits locaux tunisiens")
public enum CategorieProduit {
    DATTES,
    HUILE_OLIVE,
    ARTISANAT,
    AUTRE
}
