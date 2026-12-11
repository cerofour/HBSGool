package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Opciones válidas para {@code customfield_10069} (Módulo Afectado).
 */
@Getter
@RequiredArgsConstructor
public enum ModuloAfectado implements JiraSelectOption {

    PAGOS("10036", "Pagos"),
    RESERVACIONES("10037", "Reservaciones"),
    CUENTAS("10038", "Cuentas"),
    SESION_CAJERO("10039", "Sesión de Cajero"),
    CANCHAS("10040", "Canchas");

    private final String id;
    private final String label;

    @JsonCreator
    public static ModuloAfectado fromValue(String value) {
        return JiraSelectOption.resolveOption(ModuloAfectado.class, value);
    }
}
