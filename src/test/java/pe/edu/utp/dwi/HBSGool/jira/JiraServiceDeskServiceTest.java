package pe.edu.utp.dwi.HBSGool.jira;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;
import pe.edu.utp.dwi.HBSGool.jira.config.JiraClientConfig;
import pe.edu.utp.dwi.HBSGool.jira.config.JiraProperties;
import pe.edu.utp.dwi.HBSGool.jira.dto.*;
import pe.edu.utp.dwi.HBSGool.jira.exception.JiraIntegrationException;
import pe.edu.utp.dwi.HBSGool.jira.service.JiraServiceDeskService;

import java.nio.charset.StandardCharsets;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class JiraServiceDeskServiceTest {

    private MockRestServiceServer server;
    private JiraServiceDeskService service;

    @BeforeEach
    void setUp() {
        JiraProperties properties = new JiraProperties();
        properties.setBaseUrl("https://example.atlassian.net/rest");
        properties.setEmail("bot@hbsgool.pe");
        properties.setApiToken("secret-token");
        properties.setServiceDeskId("2");
        properties.getRequestTypes().setIncident("19");
        properties.getRequestTypes().setChange("20");
        properties.getRequestTypes().setContinuity("23");

        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();

        RestClient client = new JiraClientConfig().jiraRestClient(builder, properties);
        service = new JiraServiceDeskService(client, properties);
    }

    @Test
    void createIncidentRequest_sendsExpectedPayloadAndBasicAuth() {
        String expectedAuth = "Basic " + Base64.getEncoder()
                .encodeToString("bot@hbsgool.pe:secret-token".getBytes(StandardCharsets.UTF_8));

        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/request"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header(HttpHeaders.AUTHORIZATION, expectedAuth))
                .andExpect(jsonPath("$.serviceDeskId").value("2"))
                .andExpect(jsonPath("$.requestTypeId").value("19"))
                .andExpect(jsonPath("$.requestFieldValues.summary").value("Error al confirmar pago"))
                .andExpect(jsonPath("$.requestFieldValues.description").value("1. Ir a Pagos\n2. Confirmar"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10069.id").value("10036"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10046.id").value("10021"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10004.id").value("10001"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "issueId": "10100",
                                  "issueKey": "HBS-19",
                                  "requestTypeId": "19",
                                  "serviceDeskId": "2",
                                  "currentStatus": { "status": "Waiting for support", "statusCategory": "NEW" }
                                }
                                """));

        IncidentRequestDTO dto = IncidentRequestDTO.builder()
                .summary("Error al confirmar pago")
                .description("1. Ir a Pagos\n2. Confirmar")
                .moduloAfectado(ModuloAfectado.PAGOS)
                .urgencia(Urgencia.HIGH)
                .impacto(Impacto.SIGNIFICANT)
                .build();

        JiraCustomerRequestResponse response = service.createIncidentRequest(dto);

        assertThat(response.issueKey()).isEqualTo("HBS-19");
        assertThat(response.requestTypeId()).isEqualTo("19");
        assertThat(response.currentStatus().status()).isEqualTo("Waiting for support");
        server.verify();
    }

    @Test
    void createIncidentRequestWithFiles_uploadsTemporaryAttachmentFirst() {
        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/servicedesk/2/attachTemporaryFile"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("X-Atlassian-Token", "no-check"))
                .andExpect(header("X-ExperimentalApi", "opt-in"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {
                                  "temporaryAttachments": [
                                    { "temporaryAttachmentId": "temp-123", "fileName": "captura.png" }
                                  ]
                                }
                                """));

        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/request"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.requestTypeId").value("19"))
                .andExpect(jsonPath("$.requestFieldValues.attachment[0]").value("temp-123"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                { "issueId": "10101", "issueKey": "HBS-20", "requestTypeId": "19", "serviceDeskId": "2" }
                                """));

        IncidentRequestDTO dto = IncidentRequestDTO.builder()
                .summary("Error con captura")
                .description("Adjunto pantalla")
                .moduloAfectado(ModuloAfectado.RESERVACIONES)
                .urgencia(Urgencia.MEDIUM)
                .impacto(Impacto.MODERATE)
                .build();

        MockMultipartFile file = new MockMultipartFile(
                "files", "captura.png", MediaType.IMAGE_PNG_VALUE, "png-bytes".getBytes(StandardCharsets.UTF_8));

        JiraCustomerRequestResponse response = service.createIncidentRequest(dto, List.of(file));

        assertThat(response.issueKey()).isEqualTo("HBS-20");
        server.verify();
    }

    @Test
    void createChangeRequest_formatsDatesAndCustomFields() {
        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/request"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.requestTypeId").value("20"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10069.id").value("10040"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10005.id").value("10005"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10004.id").value("10002"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10046.id").value("10022"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10007.id").value("10014"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10060").value("Desplegar en ventana nocturna"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10062").value("Pruebas E2E en staging"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10058").value("2026-12-15T09:00:00.000-0500"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10059").value("2026-12-16T18:00:00.000-0500"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                { "issueId": "10200", "issueKey": "HBS-21", "requestTypeId": "20", "serviceDeskId": "2" }
                                """));

        ChangeRequestDTO dto = ChangeRequestDTO.builder()
                .summary("Agregar tarifa nocturna en canchas")
                .moduloAfectado(ModuloAfectado.CANCHAS)
                .prioridadCambio(PrioridadCambio.NORMAL)
                .impacto(Impacto.MODERATE)
                .urgencia(Urgencia.MEDIUM)
                .razonCambio(RazonCambio.NEW_FUNCTIONALITY)
                .planImplementacion("Desplegar en ventana nocturna")
                .planPruebas("Pruebas E2E en staging")
                .fechaInicioDesarrollo(OffsetDateTime.of(2026, 12, 15, 9, 0, 0, 0, ZoneOffset.ofHours(-5)))
                .fechaFinDesarrollo(OffsetDateTime.of(2026, 12, 16, 18, 0, 0, 0, ZoneOffset.ofHours(-5)))
                .build();

        JiraCustomerRequestResponse response = service.createChangeRequest(dto);

        assertThat(response.issueKey()).isEqualTo("HBS-21");
        server.verify();
    }

    @Test
    void createChangeRequest_rejectsEndDateBeforeStartDate() {
        ChangeRequestDTO dto = ChangeRequestDTO.builder()
                .summary("Cambio con fechas inválidas")
                .moduloAfectado(ModuloAfectado.CANCHAS)
                .prioridadCambio(PrioridadCambio.STANDARD)
                .impacto(Impacto.MINOR)
                .urgencia(Urgencia.LOW)
                .razonCambio(RazonCambio.MAINTENANCE)
                .fechaInicioDesarrollo(OffsetDateTime.of(2026, 12, 16, 9, 0, 0, 0, ZoneOffset.ofHours(-5)))
                .fechaFinDesarrollo(OffsetDateTime.of(2026, 12, 15, 9, 0, 0, 0, ZoneOffset.ofHours(-5)))
                .build();

        assertThatThrownBy(() -> service.createChangeRequest(dto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("fecha de fin");
    }

    @Test
    void createAvailabilityRequest_allowsNullModuloForTotalOutage() {
        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/request"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(jsonPath("$.requestTypeId").value("23"))
                .andExpect(jsonPath("$.requestFieldValues.summary").value("Caída total del servidor"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10069").doesNotExist())
                .andExpect(jsonPath("$.requestFieldValues.customfield_10046.id").value("10020"))
                .andExpect(jsonPath("$.requestFieldValues.customfield_10004.id").value("10000"))
                .andRespond(withStatus(HttpStatus.CREATED)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                { "issueId": "10300", "issueKey": "HBS-23", "requestTypeId": "23", "serviceDeskId": "2" }
                                """));

        AvailabilityRequestDTO dto = AvailabilityRequestDTO.builder()
                .summary("Caída total del servidor")
                .moduloAfectado(null)
                .urgencia(Urgencia.CRITICAL)
                .impacto(Impacto.EXTENSIVE)
                .build();

        JiraCustomerRequestResponse response = service.createAvailabilityRequest(dto);

        assertThat(response.issueKey()).isEqualTo("HBS-23");
        server.verify();
    }

    @Test
    void jiraErrorResponse_throwsJiraIntegrationExceptionWithStatus() {
        server.expect(requestTo("https://example.atlassian.net/rest/servicedeskapi/request/HBS-999"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("{\"errorMessage\":\"Request not found\"}"));

        assertThatThrownBy(() -> service.getCustomerRequestByKey("HBS-999"))
                .isInstanceOf(JiraIntegrationException.class)
                .satisfies(ex -> {
                    JiraIntegrationException jie = (JiraIntegrationException) ex;
                    assertThat(jie.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
                    assertThat(jie.getRemoteBody()).contains("Request not found");
                });
    }
}
