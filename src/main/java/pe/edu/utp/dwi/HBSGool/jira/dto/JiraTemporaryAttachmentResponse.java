package pe.edu.utp.dwi.HBSGool.jira.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * Respuesta de {@code POST /rest/servicedeskapi/servicedesk/{serviceDeskId}/attachTemporaryFile}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JiraTemporaryAttachmentResponse(
        List<TemporaryAttachment> temporaryAttachments
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record TemporaryAttachment(
            String temporaryAttachmentId,
            String fileName
    ) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AddAttachmentRequest(
            List<String> temporaryAttachmentIds,
            @com.fasterxml.jackson.annotation.JsonProperty("public")
            Boolean isPublic,
            AdditionalComment additionalComment
    ) {
    }

    public record AdditionalComment(String body) {
    }
}
