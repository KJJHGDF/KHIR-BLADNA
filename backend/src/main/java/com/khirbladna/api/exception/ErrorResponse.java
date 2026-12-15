package com.khirbladna.api.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_EMPTY)
@Schema(description = "Structure standardisée des erreurs retournées par l'API")
public class ErrorResponse {

    @Schema(description = "Horodatage ISO-8601 de l'erreur", example = "2026-12-15T16:45:00Z")
    private Instant timestamp;

    @Schema(description = "Code statut HTTP", example = "400")
    private int status;

    @Schema(description = "Code erreur métier", example = "VALIDATION_INVALIDE")
    private String code;

    @Schema(description = "Message explicatif principal", example = "Les données fournies ne respectent pas les règles métier.")
    private String message;

    @Schema(description = "Détails complémentaires sur les champs ou erreurs")
    private List<String> details;

    public ErrorResponse() {
    }

    public ErrorResponse(int status, String code, String message, List<String> details) {
        this.timestamp = Instant.now();
        this.status = status;
        this.code = code;
        this.message = message;
        this.details = details;
    }

    public Instant getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(Instant timestamp) {
        this.timestamp = timestamp;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<String> getDetails() {
        return details;
    }

    public void setDetails(List<String> details) {
        this.details = details;
    }
}
