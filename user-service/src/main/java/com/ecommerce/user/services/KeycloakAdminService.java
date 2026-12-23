package com.ecommerce.user.services;

import com.ecommerce.user.dto.UserRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.net.URI;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class KeycloakAdminService {

    private final RestTemplate restTemplate = new RestTemplate();
    @Value("${keycloak.admin.user}")
    private String adminName;
    @Value("${keycloak.admin.password}")
    private String adminPassword;
    @Value("${keycloak.admin.serverUrl}")
    private String keycloakServerUrl;
    @Value("${keycloak.admin.realm}")
    private String realm;
    @Value("${keycloak.admin.clientId}")
    private String clientId;
    @Value("${keycloak.admin.clientUidId}")
    private String clientUidId;

    public String getAdminTokenAccess() {
        // Admin token is requested from the master realm token endpoint
        String tokenUrl = String.format("%s/realms/ecommerce-application/protocol/openid-connect/token", keycloakServerUrl);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

        MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
        body.add("client_id", clientId != null ? clientId : "admin-cli");
        body.add("username", adminName);
        body.add("password", adminPassword);
        body.add("grant_type", "password");

        HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(body, headers);

        @SuppressWarnings("unchecked") ResponseEntity<Map> response = restTemplate.postForEntity(tokenUrl, request, Map.class);

        if (response.getStatusCode().is2xxSuccessful() && response.getBody() != null) {
            return (String) response.getBody().get("access_token");
        }

        throw new IllegalStateException("Failed to obtain admin token from Keycloak");
    }

    public String createUser(String token, UserRequest userRequest) {
        String userUrl = String.format("%s/admin/realms/%s/users", keycloakServerUrl, realm);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(token);

        System.out.println("Requets user: " + userRequest);

        // Define user attributes
        Map<String, Object> userPayload = new HashMap<>();
        userPayload.put("username", userRequest.getFirstName());
        userPayload.put("email", userRequest.getEmail());
        userPayload.put("firstName", userRequest.getFirstName());
        userPayload.put("lastName", userRequest.getLastName());
        userPayload.put("enabled", true);

        // Set user credentials
        if (userRequest.getPassword() != null && !userRequest.getPassword().isBlank()) {
            Map<String, Object> credential = new HashMap<>();
            credential.put("type", "password");
            credential.put("value", userRequest.getPassword());
            credential.put("temporary", false);
            userPayload.put("credentials", List.of(credential));
        }

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(userPayload, headers);

            ResponseEntity<Void> response = restTemplate.exchange(userUrl, HttpMethod.POST, request, Void.class);

            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("Failed to create user. Status: " + response.getStatusCode());
            }

            URI location = response.getHeaders().getLocation();
            if (location == null) {
                throw new RuntimeException("Keycloak did not return location header: " + response.getBody());
            }

            String path = location.getPath();
            return path.substring(path.lastIndexOf("/") + 1);

    }

    private Map<String, Object> getRealmRoleRepresentation(String token, String roleName) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> entity = new HttpEntity<>(headers);

        String url = keycloakServerUrl + "/admin/realms/" + realm + "/clients/" + clientUidId + "/roles/" + roleName;
        ResponseEntity<Map> response = restTemplate.exchange(url, HttpMethod.GET, entity, Map.class);
        return response.getBody();
    }

    public void assignRealmRoleToUSer(String username, String roleName, String userId) {
        String token = getAdminTokenAccess();
        Map<String, Object> roleRep = getRealmRoleRepresentation(token, roleName);

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<List<Map<String, Object>>> entity = new HttpEntity<>(List.of(roleRep), headers);
        String url = keycloakServerUrl + "/admin/realms/" + realm + "/users/" + userId + "/role-mappings/clients/" + clientUidId;

        ResponseEntity<Void> response = restTemplate.exchange(url, HttpMethod.POST, entity, Void.class);

        if (!response.getStatusCode().is2xxSuccessful()) {
            throw new RuntimeException("Failed to assign role " + roleName + " to user " + username + " :HTTP  " + response.getStatusCode()

            );
        }
    }
}