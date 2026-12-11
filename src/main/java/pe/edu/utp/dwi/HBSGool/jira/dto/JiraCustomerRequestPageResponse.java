package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;

/**
 * Respuesta paginada de {@code GET /rest/servicedeskapi/request}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraCustomerRequestPageResponse(
        Integer size,
        Integer start,
        Integer limit,
        Boolean isLastPage,
        List<JiraCustomerRequestResponse> values
) {
}
