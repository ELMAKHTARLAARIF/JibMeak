package com.jibmeak.authentication.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "app.keycloak")
public class KeycloakProperties {

    private String serverUrl;
    private String realm;
    private String clientId;
    private String clientSecret;

    public String getTokenUri() {
        return serverUrl
                + "/realms/" + realm
                + "/protocol/openid-connect/token";
    }

    public String getAdminUsersUri() {
        return serverUrl
                + "/admin/realms/" + realm
                + "/users";
    }
}
