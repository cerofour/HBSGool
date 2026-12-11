package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Opciones válidas para {@code customfield_10004} (Impacto).
 */
@Getter
@RequiredArgsConstructor
public enum Impacto implements JiraSelectOption {

    EXTENSIVE("10000", "Extensive / Widespread"),
    SIGNIFICANT("10001", "Significant / Large"),
    MODERATE("10002", "Moderate / Limited"),
    MINOR("10003", "Minor / Localized");

    private final String id;
    private final String label;

    @JsonCreator
    public static Impacto fromValue(String value) {
        return JiraSelectOption.resolveOption(Impacto.class, value);
    }
}
