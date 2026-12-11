package pe.edu.utp.dwi.HBSGool.jira.exception;

import lombok.Getter;
import org.springframework.http.HttpStatusCode;

/**
 * Excepción lanzada cuando falla la comunicación o validación con la API de Jira Service Management.
 */
@Getter
public class JiraIntegrationException extends RuntimeException {

    private final HttpStatusCode statusCode;
    private final String remoteBody;

    public JiraIntegrationException(HttpStatusCode statusCode, String message, String remoteBody, Throwable cause) {
        super(message, cause);
        this.statusCode = statusCode;
        this.remoteBody = remoteBody;
    }

    public JiraIntegrationException(HttpStatusCode statusCode, String message, Throwable cause) {
        this(statusCode, message, null, cause);
    }
}
