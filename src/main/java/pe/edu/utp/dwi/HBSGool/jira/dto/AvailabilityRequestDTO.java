package pe.edu.utp.dwi.HBSGool.jira.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Solicitud entrante desde Angular para crear un Reporte de Caída de Servicio / Disponibilidad (Request Type ID 23).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailabilityRequestDTO {

    @NotBlank(message = "La descripción (summary) es obligatoria")
    private String summary;

    /**
     * Módulo afectado (opcional; dejar vacío si fue una caída total).
     */
    private ModuloAfectado moduloAfectado;

    @NotNull(message = "La urgencia es obligatoria")
    private Urgencia urgencia;

    @NotNull(message = "El impacto es obligatorio")
    private Impacto impacto;

    /**
     * Correo o accountId opcional del usuario en cuyo nombre se crea el ticket.
     */
    private String raiseOnBehalfOf;
}
