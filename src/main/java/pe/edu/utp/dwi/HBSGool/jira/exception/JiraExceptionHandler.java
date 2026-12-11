package pe.edu.utp.dwi.HBSGool.jira.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.support.MissingServletRequestPartException;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Manejador de errores específico para los endpoints de integración con Jira.
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice(basePackages = "pe.edu.utp.dwi.HBSGool.jira")
public class JiraExceptionHandler {

    @ExceptionHandler(JiraIntegrationException.class)
    public ResponseEntity<Map<String, Object>> handleJiraIntegration(JiraIntegrationException ex) {
        int status = ex.getStatusCode() != null ? ex.getStatusCode().value() : HttpStatus.BAD_GATEWAY.value();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", ex.getMessage());
        body.put("status", status);
        body.put("timestamp", LocalDateTime.now());
        if (ex.getRemoteBody() != null && !ex.getRemoteBody().isBlank()) {
            body.put("jiraResponse", ex.getRemoteBody());
        }
        return ResponseEntity.status(status).body(body);
    }

    @ExceptionHandler({IllegalArgumentException.class, HttpMessageNotReadableException.class, MissingServletRequestPartException.class})
    public ResponseEntity<Map<String, Object>> handleBadRequest(Exception ex) {
        String message = ex.getCause() != null && ex.getCause().getCause() instanceof IllegalArgumentException iae
                ? iae.getMessage()
                : ex.getMessage();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", message);
        body.put("status", HttpStatus.BAD_REQUEST.value());
        body.put("timestamp", LocalDateTime.now());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(body);
    }
}
