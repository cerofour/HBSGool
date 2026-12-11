package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Opciones válidas para {@code customfield_10007} (Razón del Cambio).
 */
@Getter
@RequiredArgsConstructor
public enum RazonCambio implements JiraSelectOption {

    REPAIR("10011", "Repair"),
    UPGRADE("10012", "Upgrade"),
    MAINTENANCE("10013", "Maintenance"),
    NEW_FUNCTIONALITY("10014", "New functionality"),
    OTHER("10015", "Other");

    private final String id;
    private final String label;

    @JsonCreator
    public static RazonCambio fromValue(String value) {
        return JiraSelectOption.resolveOption(RazonCambio.class, value);
    }
}
