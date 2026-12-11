package pe.edu.utp.dwi.HBSGool.jira;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import pe.edu.utp.dwi.HBSGool.auth.CustomUserDetailsService;
import pe.edu.utp.dwi.HBSGool.auth.JwtUtil;
import pe.edu.utp.dwi.HBSGool.configuration.CORSConfiguration;
import pe.edu.utp.dwi.HBSGool.configuration.SecurityConfiguration;
import pe.edu.utp.dwi.HBSGool.jira.controller.JiraServiceDeskController;
import pe.edu.utp.dwi.HBSGool.jira.dto.*;
import pe.edu.utp.dwi.HBSGool.jira.exception.JiraExceptionHandler;
import pe.edu.utp.dwi.HBSGool.jira.service.JiraServiceDeskService;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(JiraServiceDeskController.class)
@Import({SecurityConfiguration.class, CORSConfiguration.class, JiraExceptionHandler.class})
class JiraServiceDeskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JiraServiceDeskService jiraService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    private String mockJwtUser(String token, String email, String role) {
        when(jwtUtil.extractUsername(token)).thenReturn(email);
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(customUserDetailsService.loadUserByUsername(email)).thenReturn(
                User.withUsername(email)
                        .password("encoded")
                        .authorities(List.of(new SimpleGrantedAuthority(role)))
                        .build()
        );
        return "Bearer " + token;
    }

    @Test
    void createIncident_withoutAuth_isForbiddenOrUnauthorized() throws Exception {
        mockMvc.perform(post("/api/jira/requests/incident")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().is4xxClientError());
    }

    @Test
    void createIncident_asRegularUser_returnsForbidden() throws Exception {
        String auth = mockJwtUser("user-token", "cliente@hbsgool.pe", "ROLE_USER");

        mockMvc.perform(post("/api/jira/requests/incident")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "summary": "Fallo en reserva",
                                  "description": "Paso 1",
                                  "moduloAfectado": "10037",
                                  "urgencia": "High",
                                  "impacto": "MODERATE"
                                }
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void createIncident_asCashier_acceptsIdsAndLabels_returnsCreated() throws Exception {
        String auth = mockJwtUser("cashier-token", "cajero@hbsgool.pe", "ROLE_CASHIER");
        JiraCustomerRequestResponse mockResponse = new JiraCustomerRequestResponse(
                "10100", "HBS-10", "19", "2", null, null, null,
                new JiraCustomerRequestResponse.JiraStatusDTO("Waiting for support", "NEW", null),
                Map.of("web", "https://example.atlassian.net/servicedesk/customer/portal/2/HBS-10")
        );
        when(jiraService.createIncidentRequest(any(IncidentRequestDTO.class))).thenReturn(mockResponse);

        mockMvc.perform(post("/api/jira/requests/incident")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "summary": "Error en caja",
                                  "description": "No cierra sesión de cajero",
                                  "moduloAfectado": "Sesión de Cajero",
                                  "urgencia": "10021",
                                  "impacto": "MODERATE"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.issueKey").value("HBS-10"))
                .andExpect(jsonPath("$.requestTypeId").value("19"));

        verify(jiraService).createIncidentRequest(any(IncidentRequestDTO.class));
    }

    @Test
    void createIncidentMultipart_asAdmin_returnsCreated() throws Exception {
        String auth = mockJwtUser("admin-token", "admin@hbsgool.pe", "ROLE_ADMIN");
        JiraCustomerRequestResponse mockResponse = new JiraCustomerRequestResponse(
                "10105", "HBS-15", "19", "2", null, null, null, null, null);
        when(jiraService.createIncidentRequest(any(IncidentRequestDTO.class), any())).thenReturn(mockResponse);

        MockMultipartFile dataPart = new MockMultipartFile(
                "data",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                """
                {
                  "summary": "Error con archivo",
                  "description": "Ver captura",
                  "moduloAfectado": "PAGOS",
                  "urgencia": "CRITICAL",
                  "impacto": "EXTENSIVE"
                }
                """.getBytes(StandardCharsets.UTF_8));
        MockMultipartFile filePart = new MockMultipartFile(
                "files", "error.png", MediaType.IMAGE_PNG_VALUE, "img".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/api/jira/requests/incident/multipart")
                        .file(dataPart)
                        .file(filePart)
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.issueKey").value("HBS-15"));
    }

    @Test
    void createAvailability_invalidOption_returnsBadRequest() throws Exception {
        String auth = mockJwtUser("admin-token", "admin@hbsgool.pe", "ROLE_ADMIN");

        mockMvc.perform(post("/api/jira/requests/availability")
                        .header(HttpHeaders.AUTHORIZATION, auth)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "summary": "Caída",
                                  "urgencia": "INVALID_URGENCY",
                                  "impacto": "EXTENSIVE"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void getOptions_asAdmin_returnsCatalog() throws Exception {
        String auth = mockJwtUser("admin-token", "admin@hbsgool.pe", "ROLE_ADMIN");
        when(jiraService.getCatalogOptions()).thenReturn(new JiraCatalogOptionsResponse(
                "2",
                new JiraCatalogOptionsResponse.RequestTypeIds("19", "20", "23"),
                List.of(new JiraCatalogOptionsResponse.OptionItem("PAGOS", "10036", "Pagos")),
                List.of(), List.of(), List.of(), List.of()
        ));

        mockMvc.perform(get("/api/jira/requests/options")
                        .header(HttpHeaders.AUTHORIZATION, auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.serviceDeskId").value("2"))
                .andExpect(jsonPath("$.requestTypes.incident").value("19"))
                .andExpect(jsonPath("$.requestTypes.change").value("20"))
                .andExpect(jsonPath("$.requestTypes.continuity").value("23"))
                .andExpect(jsonPath("$.modulosAfectados[0].id").value("10036"));
    }
}
