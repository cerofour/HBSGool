package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Opciones válidas para {@code customfield_10046} (Urgencia).
 */
@Getter
@RequiredArgsConstructor
public enum Urgencia implements JiraSelectOption {

    CRITICAL("10020", "Critical"),
    HIGH("10021", "High"),
    MEDIUM("10022", "Medium"),
    LOW("10023", "Low");

    private final String id;
    private final String label;

    @JsonCreator
    public static Urgencia fromValue(String value) {
        return JiraSelectOption.resolveOption(Urgencia.class, value);
    }
}
