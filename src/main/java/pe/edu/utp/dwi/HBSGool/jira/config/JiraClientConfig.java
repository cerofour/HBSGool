package pe.edu.utp.dwi.HBSGool.jira.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

import java.nio.charset.StandardCharsets;

/**
 * Configuración del cliente HTTP {@link RestClient} autenticado contra Jira Service Management.
 */
@Configuration
@EnableConfigurationProperties(JiraProperties.class)
public class JiraClientConfig {

    @Bean("jiraRestClient")
    public RestClient jiraRestClient(RestClient.Builder builder, JiraProperties properties) {
        String normalizedBaseUrl = properties.getBaseUrl().replaceAll("/+$", "");

        return builder
                .baseUrl(normalizedBaseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeaders(headers -> headers.setBasicAuth(
                        properties.getEmail(),
                        properties.getApiToken(),
                        StandardCharsets.UTF_8
                ))
                .build();
    }
}
