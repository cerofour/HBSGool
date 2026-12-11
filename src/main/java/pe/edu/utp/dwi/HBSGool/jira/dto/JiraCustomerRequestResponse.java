package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.List;
import java.util.Map;

/**
 * Representación de una solicitud de cliente devuelta por Jira Service Management.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraCustomerRequestResponse(
        String issueId,
        String issueKey,
        String requestTypeId,
        String serviceDeskId,
        JiraDateDTO createdDate,
        Map<String, Object> reporter,
        List<Map<String, Object>> requestFieldValues,
        JiraStatusDTO currentStatus,
        @JsonProperty("_links") Map<String, String> links
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JiraDateDTO(
            String iso8601,
            String jira,
            String friendly,
            Long epochMillis
    ) {
    }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record JiraStatusDTO(
            String status,
            String statusCategory,
            JiraDateDTO statusDate
    ) {
    }
}
