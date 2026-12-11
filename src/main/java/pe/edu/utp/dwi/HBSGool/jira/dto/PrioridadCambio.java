package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Opciones válidas para {@code customfield_10005} (Prioridad del Cambio).
 */
@Getter
@RequiredArgsConstructor
public enum PrioridadCambio implements JiraSelectOption {

    STANDARD("10004", "Standard"),
    NORMAL("10005", "Normal"),
    EMERGENCY("10006", "Emergency");

    private final String id;
    private final String label;

    @JsonCreator
    public static PrioridadCambio fromValue(String value) {
        return JiraSelectOption.resolveOption(PrioridadCambio.class, value);
    }
}
