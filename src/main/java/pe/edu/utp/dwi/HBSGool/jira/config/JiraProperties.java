package pe.edu.utp.dwi.HBSGool.jira.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Propiedades de configuración para la integración con Jira Service Management.
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "integration.jira")
public class JiraProperties {

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String email;

    @NotBlank
    private String apiToken;

    @NotBlank
    private String serviceDeskId;

    @Valid
    @NotNull
    private RequestTypes requestTypes = new RequestTypes();

    /**
     * Identificadores de los tipos de solicitud configurados en Jira Service Management.
     */
    @Getter
    @Setter
    public static class RequestTypes {

        @NotBlank
        private String incident;

        @NotBlank
        private String change;

        @NotBlank
        private String continuity;
    }
}
