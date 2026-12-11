package pe.edu.utp.dwi.HBSGool.jira.service;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.utp.dwi.HBSGool.jira.config.JiraProperties;
import pe.edu.utp.dwi.HBSGool.jira.dto.*;
import pe.edu.utp.dwi.HBSGool.jira.dto.JiraCatalogOptionsResponse.OptionItem;
import pe.edu.utp.dwi.HBSGool.jira.dto.JiraCatalogOptionsResponse.RequestTypeIds;
import pe.edu.utp.dwi.HBSGool.jira.dto.JiraTemporaryAttachmentResponse.AddAttachmentRequest;
import pe.edu.utp.dwi.HBSGool.jira.dto.JiraTemporaryAttachmentResponse.AdditionalComment;
import pe.edu.utp.dwi.HBSGool.jira.dto.JiraTemporaryAttachmentResponse.TemporaryAttachment;
import pe.edu.utp.dwi.HBSGool.jira.exception.JiraIntegrationException;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.function.Supplier;

/**
 * Servicio encargado de comunicarse con la API REST de Jira Service Management
 * ({@code /rest/servicedeskapi/request} y endpoints asociados).
 */
@Service
public class JiraServiceDeskService {

    private static final String FIELD_SUMMARY = "summary";
    private static final String FIELD_DESCRIPTION = "description";
    private static final String FIELD_MODULO_AFECTADO = "customfield_10069";
    private static final String FIELD_URGENCIA = "customfield_10046";
    private static final String FIELD_IMPACTO = "customfield_10004";
    private static final String FIELD_PRIORIDAD_CAMBIO = "customfield_10005";
    private static final String FIELD_RAZON_CAMBIO = "customfield_10007";
    private static final String FIELD_PLAN_IMPLEMENTACION = "customfield_10060";
    private static final String FIELD_PLAN_PRUEBAS = "customfield_10062";
    private static final String FIELD_FECHA_INICIO_DESARROLLO = "customfield_10058";
    private static final String FIELD_FECHA_FIN_DESARROLLO = "customfield_10059";
    private static final String FIELD_ATTACHMENT = "attachment";

    private static final DateTimeFormatter JIRA_DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSZ");

    private final RestClient jiraRestClient;
    private final JiraProperties properties;

    public JiraServiceDeskService(
            @Qualifier("jiraRestClient") RestClient jiraRestClient,
            JiraProperties properties) {
        this.jiraRestClient = jiraRestClient;
        this.properties = properties;
    }

    /**
     * Crea un Reporte de Incidencia (Request Type ID 19).
     */
    public JiraCustomerRequestResponse createIncidentRequest(IncidentRequestDTO dto) {
        return createIncidentRequest(dto, null);
    }

    /**
     * Crea un Reporte de Incidencia (Request Type ID 19) adjuntando archivos opcionales.
     */
    public JiraCustomerRequestResponse createIncidentRequest(IncidentRequestDTO dto, List<MultipartFile> files) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put(FIELD_SUMMARY, dto.getSummary().trim());
        fields.put(FIELD_DESCRIPTION, dto.getDescription().trim());
        fields.put(FIELD_MODULO_AFECTADO, dto.getModuloAfectado().toJiraValue());
        fields.put(FIELD_URGENCIA, dto.getUrgencia().toJiraValue());
        fields.put(FIELD_IMPACTO, dto.getImpacto().toJiraValue());

        List<String> attachmentIds = resolveAttachmentIds(dto.getTemporaryAttachmentIds(), files);
        if (!attachmentIds.isEmpty()) {
            fields.put(FIELD_ATTACHMENT, attachmentIds);
        }

        return submitCustomerRequest(
                properties.getRequestTypes().getIncident(),
                fields,
                dto.getRaiseOnBehalfOf()
        );
    }

    /**
     * Crea una Solicitud de Cambios (Request Type ID 20).
     */
    public JiraCustomerRequestResponse createChangeRequest(ChangeRequestDTO dto) {
        return createChangeRequest(dto, null);
    }

    /**
     * Crea una Solicitud de Cambios (Request Type ID 20) adjuntando archivos opcionales.
     */
    public JiraCustomerRequestResponse createChangeRequest(ChangeRequestDTO dto, List<MultipartFile> files) {
        validateDevelopmentDates(dto.getFechaInicioDesarrollo(), dto.getFechaFinDesarrollo());

        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put(FIELD_SUMMARY, dto.getSummary().trim());
        fields.put(FIELD_MODULO_AFECTADO, dto.getModuloAfectado().toJiraValue());
        fields.put(FIELD_PRIORIDAD_CAMBIO, dto.getPrioridadCambio().toJiraValue());
        fields.put(FIELD_IMPACTO, dto.getImpacto().toJiraValue());
        fields.put(FIELD_URGENCIA, dto.getUrgencia().toJiraValue());
        fields.put(FIELD_RAZON_CAMBIO, dto.getRazonCambio().toJiraValue());

        putIfNotBlank(fields, FIELD_PLAN_IMPLEMENTACION, dto.getPlanImplementacion());
        putIfNotBlank(fields, FIELD_PLAN_PRUEBAS, dto.getPlanPruebas());
        putFormattedDate(fields, FIELD_FECHA_INICIO_DESARROLLO, dto.getFechaInicioDesarrollo());
        putFormattedDate(fields, FIELD_FECHA_FIN_DESARROLLO, dto.getFechaFinDesarrollo());

        List<String> attachmentIds = resolveAttachmentIds(dto.getTemporaryAttachmentIds(), files);
        if (!attachmentIds.isEmpty()) {
            fields.put(FIELD_ATTACHMENT, attachmentIds);
        }

        return submitCustomerRequest(
                properties.getRequestTypes().getChange(),
                fields,
                dto.getRaiseOnBehalfOf()
        );
    }

    /**
     * Crea un Reporte de Caída de Servicio / Disponibilidad (Request Type ID 23).
     */
    public JiraCustomerRequestResponse createAvailabilityRequest(AvailabilityRequestDTO dto) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put(FIELD_SUMMARY, dto.getSummary().trim());
        if (dto.getModuloAfectado() != null) {
            fields.put(FIELD_MODULO_AFECTADO, dto.getModuloAfectado().toJiraValue());
        }
        fields.put(FIELD_URGENCIA, dto.getUrgencia().toJiraValue());
        fields.put(FIELD_IMPACTO, dto.getImpacto().toJiraValue());

        return submitCustomerRequest(
                properties.getRequestTypes().getContinuity(),
                fields,
                dto.getRaiseOnBehalfOf()
        );
    }

    /**
     * Sube archivos temporales al Service Desk para asociarlos luego a una solicitud.
     */
    public JiraTemporaryAttachmentResponse uploadTemporaryAttachments(List<MultipartFile> files) {
        List<MultipartFile> validFiles = filterNonEmptyFiles(files);
        if (validFiles.isEmpty()) {
            return new JiraTemporaryAttachmentResponse(List.of());
        }

        MultiValueMap<String, Object> multipartBody = new LinkedMultiValueMap<>();
        for (MultipartFile file : validFiles) {
            multipartBody.add("file", toFilePart(file));
        }

        return executeJiraCall("subir adjuntos temporales", () -> jiraRestClient.post()
                .uri("/servicedeskapi/servicedesk/{serviceDeskId}/attachTemporaryFile",
                        properties.getServiceDeskId())
                .header("X-Atlassian-Token", "no-check")
                .header("X-ExperimentalApi", "opt-in")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(multipartBody)
                .retrieve()
                .body(JiraTemporaryAttachmentResponse.class));
    }

    /**
     * Adjunta archivos a una solicitud ya existente en Jira Service Management.
     */
    public Map<String, Object> attachFilesToRequest(
            String issueIdOrKey,
            List<MultipartFile> files,
            String comment,
            boolean isPublic) {
        JiraTemporaryAttachmentResponse uploaded = uploadTemporaryAttachments(files);
        List<String> tempIds = uploaded == null || uploaded.temporaryAttachments() == null
                ? List.of()
                : uploaded.temporaryAttachments().stream()
                .map(TemporaryAttachment::temporaryAttachmentId)
                .toList();

        if (tempIds.isEmpty()) {
            throw new IllegalArgumentException("Debe enviar al menos un archivo no vacío");
        }

        AdditionalComment additionalComment = comment != null && !comment.isBlank()
                ? new AdditionalComment(comment.trim())
                : null;
        AddAttachmentRequest payload = new AddAttachmentRequest(tempIds, isPublic, additionalComment);

        return executeJiraCall("adjuntar archivos al ticket " + issueIdOrKey, () -> jiraRestClient.post()
                .uri("/servicedeskapi/request/{issueIdOrKey}/attachment", issueIdOrKey)
                .header("X-ExperimentalApi", "opt-in")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {}));
    }

    /**
     * Lista las solicitudes del Service Desk configurado.
     */
    public JiraCustomerRequestPageResponse getCustomerRequests(int start, int limit) {
        return executeJiraCall("listar solicitudes", () -> jiraRestClient.get()
                .uri(uriBuilder -> uriBuilder
                        .path("/servicedeskapi/request")
                        .queryParam("serviceDeskId", properties.getServiceDeskId())
                        .queryParam("start", Math.max(0, start))
                        .queryParam("limit", Math.clamp(limit, 1, 100))
                        .build())
                .retrieve()
                .body(JiraCustomerRequestPageResponse.class));
    }

    /**
     * Obtiene el detalle de una solicitud por su ID o clave (ej. {@code HBS-12}).
     */
    public JiraCustomerRequestResponse getCustomerRequestByKey(String issueIdOrKey) {
        return executeJiraCall("consultar solicitud " + issueIdOrKey, () -> jiraRestClient.get()
                .uri("/servicedeskapi/request/{issueIdOrKey}", issueIdOrKey)
                .retrieve()
                .body(JiraCustomerRequestResponse.class));
    }

    /**
     * Obtiene la definición oficial de campos configurados en Jira para un tipo de solicitud.
     */
    public Map<String, Object> getRequestTypeFields(String requestTypeId) {
        return executeJiraCall("consultar campos del tipo " + requestTypeId, () -> jiraRestClient.get()
                .uri("/servicedeskapi/servicedesk/{serviceDeskId}/requesttype/{requestTypeId}/field",
                        properties.getServiceDeskId(), requestTypeId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {}));
    }

    /**
     * Devuelve los catálogos de opciones válidos e IDs configurados para poblar los formularios en Angular.
     */
    public JiraCatalogOptionsResponse getCatalogOptions() {
        return new JiraCatalogOptionsResponse(
                properties.getServiceDeskId(),
                new RequestTypeIds(
                        properties.getRequestTypes().getIncident(),
                        properties.getRequestTypes().getChange(),
                        properties.getRequestTypes().getContinuity()
                ),
                toOptionItems(ModuloAfectado.class),
                toOptionItems(Urgencia.class),
                toOptionItems(Impacto.class),
                toOptionItems(PrioridadCambio.class),
                toOptionItems(RazonCambio.class)
        );
    }

    private JiraCustomerRequestResponse submitCustomerRequest(
            String requestTypeId,
            Map<String, Object> fieldValues,
            String raiseOnBehalfOf) {
        String normalizedBehalf = raiseOnBehalfOf != null && !raiseOnBehalfOf.isBlank()
                ? raiseOnBehalfOf.trim()
                : null;

        JiraCreateRequestPayload payload = new JiraCreateRequestPayload(
                properties.getServiceDeskId(),
                requestTypeId,
                fieldValues,
                normalizedBehalf
        );

        return executeJiraCall("crear solicitud tipo " + requestTypeId, () -> jiraRestClient.post()
                .uri("/servicedeskapi/request")
                .contentType(MediaType.APPLICATION_JSON)
                .body(payload)
                .retrieve()
                .body(JiraCustomerRequestResponse.class));
    }

    private <T> T executeJiraCall(String actionDescription, Supplier<T> action) {
        try {
            return action.get();
        } catch (RestClientResponseException ex) {
            throw new JiraIntegrationException(
                    ex.getStatusCode(),
                    "Error de Jira al " + actionDescription + " (HTTP " + ex.getStatusCode().value() + ")",
                    ex.getResponseBodyAsString(),
                    ex
            );
        } catch (RestClientException ex) {
            throw new JiraIntegrationException(
                    HttpStatus.BAD_GATEWAY,
                    "No se pudo conectar con Jira al " + actionDescription + ": " + ex.getMessage(),
                    ex
            );
        }
    }

    private List<String> resolveAttachmentIds(List<String> providedIds, List<MultipartFile> files) {
        List<String> ids = new ArrayList<>();
        if (providedIds != null) {
            providedIds.stream()
                    .filter(Objects::nonNull)
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .forEach(ids::add);
        }

        List<MultipartFile> validFiles = filterNonEmptyFiles(files);
        if (!validFiles.isEmpty()) {
            JiraTemporaryAttachmentResponse uploaded = uploadTemporaryAttachments(validFiles);
            if (uploaded != null && uploaded.temporaryAttachments() != null) {
                uploaded.temporaryAttachments().stream()
                        .map(TemporaryAttachment::temporaryAttachmentId)
                        .filter(Objects::nonNull)
                        .forEach(ids::add);
            }
        }
        return ids;
    }

    private List<MultipartFile> filterNonEmptyFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }
        return files.stream()
                .filter(Objects::nonNull)
                .filter(file -> !file.isEmpty())
                .toList();
    }

    private HttpEntity<ByteArrayResource> toFilePart(MultipartFile file) {
        try {
            String filename = (file.getOriginalFilename() != null && !file.getOriginalFilename().isBlank())
                    ? file.getOriginalFilename()
                    : "attachment";
            ByteArrayResource resource = new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return filename;
                }
            };
            HttpHeaders headers = new HttpHeaders();
            MediaType mediaType = file.getContentType() != null
                    ? MediaType.parseMediaType(file.getContentType())
                    : MediaType.APPLICATION_OCTET_STREAM;
            headers.setContentType(mediaType);
            return new HttpEntity<>(resource, headers);
        } catch (IOException ex) {
            throw new IllegalArgumentException("No se pudo leer el archivo adjunto: " + file.getOriginalFilename(), ex);
        }
    }

    private void validateDevelopmentDates(OffsetDateTime start, OffsetDateTime end) {
        if (start != null && end != null && end.isBefore(start)) {
            throw new IllegalArgumentException(
                    "La fecha de fin del desarrollo no puede ser anterior a la fecha de inicio");
        }
    }

    private void putIfNotBlank(Map<String, Object> fields, String key, String value) {
        if (value != null && !value.isBlank()) {
            fields.put(key, value.trim());
        }
    }

    private void putFormattedDate(Map<String, Object> fields, String key, OffsetDateTime dateTime) {
        if (dateTime != null) {
            fields.put(key, JIRA_DATETIME_FORMATTER.format(dateTime));
        }
    }

    private <E extends Enum<E> & JiraSelectOption> List<OptionItem> toOptionItems(Class<E> enumClass) {
        return Arrays.stream(enumClass.getEnumConstants())
                .map(option -> new OptionItem(option.name(), option.getId(), option.getLabel()))
                .toList();
    }
}
