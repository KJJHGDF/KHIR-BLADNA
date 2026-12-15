package com.khirbladna.api.model;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Statut de publication d'un produit local")
public enum StatutProduit {
    PUBLIE,
    INDISPONIBLE
}
