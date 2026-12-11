package pe.edu.utp.dwi.HBSGool.jira.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import pe.edu.utp.dwi.HBSGool.jira.dto.*;
import pe.edu.utp.dwi.HBSGool.jira.service.JiraServiceDeskService;

import java.util.List;
import java.util.Map;

/**
 * Controlador REST para que el frontend Angular envíe y consulte solicitudes
 * en Jira Service Management (Incidencias, Cambios y Caída de Servicio).
 */
@RestController
@RequestMapping("/api/jira/requests")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN', 'CASHIER')")
@Tag(name = "Jira Service Management", description = "Endpoints para crear y consultar solicitudes en Jira Service Desk")
public class JiraServiceDeskController {

    private final JiraServiceDeskService jiraService;

    @Operation(summary = "Crear Reporte de Incidencia (Tipo 19)")
    @PostMapping("/incident")
    public ResponseEntity<JiraCustomerRequestResponse> createIncident(
            @Valid @RequestBody IncidentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.createIncidentRequest(request));
    }

    @Operation(summary = "Crear Reporte de Incidencia con archivos adjuntos (Tipo 19)")
    @PostMapping(value = "/incident/multipart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JiraCustomerRequestResponse> createIncidentWithFiles(
            @RequestPart("data") @Valid IncidentRequestDTO request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.createIncidentRequest(request, files));
    }

    @Operation(summary = "Crear Solicitud de Cambios (Tipo 20)")
    @PostMapping("/change")
    public ResponseEntity<JiraCustomerRequestResponse> createChange(
            @Valid @RequestBody ChangeRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.createChangeRequest(request));
    }

    @Operation(summary = "Crear Solicitud de Cambios con archivos adjuntos (Tipo 20)")
    @PostMapping(value = "/change/multipart", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JiraCustomerRequestResponse> createChangeWithFiles(
            @RequestPart("data") @Valid ChangeRequestDTO request,
            @RequestPart(value = "files", required = false) List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.createChangeRequest(request, files));
    }

    @Operation(summary = "Crear Reporte de Caída de Servicio / Disponibilidad (Tipo 23)")
    @PostMapping("/availability")
    public ResponseEntity<JiraCustomerRequestResponse> createAvailability(
            @Valid @RequestBody AvailabilityRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.createAvailabilityRequest(request));
    }

    @Operation(summary = "Subir archivos temporales al Service Desk de Jira")
    @PostMapping(value = "/attachments/temporary", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<JiraTemporaryAttachmentResponse> uploadTemporaryAttachments(
            @RequestPart("files") List<MultipartFile> files) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(jiraService.uploadTemporaryAttachments(files));
    }

    @Operation(summary = "Adjuntar archivos a una solicitud existente en Jira")
    @PostMapping(value = "/{issueIdOrKey}/attachments", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Map<String, Object>> attachFilesToRequest(
            @PathVariable String issueIdOrKey,
            @RequestPart("files") List<MultipartFile> files,
            @RequestPart(value = "comment", required = false) String comment,
            @RequestParam(value = "isPublic", defaultValue = "true") boolean isPublic) {
        return ResponseEntity.ok(jiraService.attachFilesToRequest(issueIdOrKey, files, comment, isPublic));
    }

    @Operation(summary = "Listar solicitudes del Service Desk")
    @GetMapping
    public ResponseEntity<JiraCustomerRequestPageResponse> listRequests(
            @RequestParam(defaultValue = "0") int start,
            @RequestParam(defaultValue = "25") int limit) {
        return ResponseEntity.ok(jiraService.getCustomerRequests(start, limit));
    }

    @Operation(summary = "Consultar el detalle de una solicitud por ID o clave")
    @GetMapping("/{issueIdOrKey}")
    public ResponseEntity<JiraCustomerRequestResponse> getRequestByKey(@PathVariable String issueIdOrKey) {
        return ResponseEntity.ok(jiraService.getCustomerRequestByKey(issueIdOrKey));
    }

    @Operation(summary = "Obtener la definición de campos desde Jira para un requestTypeId")
    @GetMapping("/types/{requestTypeId}/fields")
    public ResponseEntity<Map<String, Object>> getRequestTypeFields(@PathVariable String requestTypeId) {
        return ResponseEntity.ok(jiraService.getRequestTypeFields(requestTypeId));
    }

    @Operation(summary = "Obtener catálogo de opciones válidas para formularios Angular")
    @GetMapping("/options")
    public ResponseEntity<JiraCatalogOptionsResponse> getCatalogOptions() {
        return ResponseEntity.ok(jiraService.getCatalogOptions());
    }
}
