package pe.edu.utp.dwi.HBSGool.jira.dto;

import java.util.Arrays;
import java.util.Map;

/**
 * Contrato común para opciones de campos tipo select en Jira Service Management.
 */
public interface JiraSelectOption {

    String getId();

    String getLabel();

    /**
     * Convierte esta opción al formato esperado por {@code requestFieldValues} en Jira.
     */
    default Map<String, String> toJiraValue() {
        return Map.of("id", getId());
    }

    /**
     * Resuelve una constante de enumeración aceptando su ID de Jira, su etiqueta o su nombre enum.
     */
    static <E extends Enum<E> & JiraSelectOption> E resolveOption(Class<E> enumType, String rawValue) {
        if (rawValue == null || rawValue.isBlank()) {
            return null;
        }
        String normalized = rawValue.trim();
        return Arrays.stream(enumType.getEnumConstants())
                .filter(option -> option.getId().equalsIgnoreCase(normalized)
                        || option.getLabel().equalsIgnoreCase(normalized)
                        || option.name().equalsIgnoreCase(normalized))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "Valor inválido '" + rawValue + "' para " + enumType.getSimpleName()));
    }
}
