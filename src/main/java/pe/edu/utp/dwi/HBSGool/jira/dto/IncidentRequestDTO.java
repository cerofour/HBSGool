package pe.edu.utp.dwi.HBSGool.jira.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * Solicitud entrante desde Angular para crear un Reporte de Incidencia (Request Type ID 19).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IncidentRequestDTO {

    @NotBlank(message = "La descripción breve (summary) es obligatoria")
    private String summary;

    @NotBlank(message = "Los pasos para replicar el error (description) son obligatorios")
    private String description;

    @NotNull(message = "El módulo afectado es obligatorio")
    private ModuloAfectado moduloAfectado;

    @NotNull(message = "La urgencia es obligatoria")
    private Urgencia urgencia;

    @NotNull(message = "El impacto es obligatorio")
    private Impacto impacto;

    /**
     * IDs de archivos temporales previamente subidos mediante /attachTemporaryFile.
     */
    private List<String> temporaryAttachmentIds;

    /**
     * Correo o accountId opcional del usuario en cuyo nombre se crea el ticket.
     */
    private String raiseOnBehalfOf;
}
