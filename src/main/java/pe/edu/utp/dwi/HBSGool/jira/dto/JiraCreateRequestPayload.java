package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.Map;

/**
 * Payload enviado al endpoint {@code POST /rest/servicedeskapi/request} de Jira Service Management.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record JiraCreateRequestPayload(
        String serviceDeskId,
        String requestTypeId,
        Map<String, Object> requestFieldValues,
        String raiseOnBehalfOf
) {
}
