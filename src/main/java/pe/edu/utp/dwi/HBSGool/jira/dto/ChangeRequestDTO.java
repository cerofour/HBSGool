package pe.edu.utp.dwi.HBSGool.jira.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

/**
 * Solicitud entrante desde Angular para crear una Solicitud de Cambios (Request Type ID 20).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ChangeRequestDTO {

    @NotBlank(message = "La descripción breve del cambio (summary) es obligatoria")
    private String summary;

    @NotNull(message = "El módulo afectado es obligatorio")
    private ModuloAfectado moduloAfectado;

    @NotNull(message = "La prioridad del cambio es obligatoria")
    private PrioridadCambio prioridadCambio;

    @NotNull(message = "El impacto es obligatorio")
    private Impacto impacto;

    @NotNull(message = "La urgencia es obligatoria")
    private Urgencia urgencia;

    @NotNull(message = "La razón del cambio es obligatoria")
    private RazonCambio razonCambio;

    private String planImplementacion;

    private String planPruebas;

    private OffsetDateTime fechaInicioDesarrollo;

    private OffsetDateTime fechaFinDesarrollo;

    /**
     * IDs de archivos temporales previamente subidos mediante /attachTemporaryFile.
     */
    private List<String> temporaryAttachmentIds;

    /**
     * Correo o accountId opcional del usuario en cuyo nombre se crea el ticket.
     */
    private String raiseOnBehalfOf;
}
