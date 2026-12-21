package com.pavan.auth_server.configuration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.AuthorizationGrantType;
import org.springframework.security.oauth2.core.ClientAuthenticationMethod;
import org.springframework.security.oauth2.core.oidc.OidcScopes;
import org.springframework.security.oauth2.server.authorization.client.InMemoryRegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClient;
import org.springframework.security.oauth2.server.authorization.client.RegisteredClientRepository;
import org.springframework.security.oauth2.server.authorization.settings.ClientSettings;
import org.springframework.security.oauth2.server.authorization.settings.TokenSettings;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

@Configuration
public class ClientsConfig {

    @Bean
    RegisteredClientRepository registeredClientRepository (
            PasswordEncoder encoder,
            @Value("${app.clients.bruno.redirect-uris}") String[] brunoRedirectsUris,
            @Value("${app.clients.cli.secret}") String cliSecret){
             // 1) Interactive login from Bruno: authorization code + PKCE, public client (no secret)

            RegisteredClient bruno = RegisteredClient.withId(UUID.randomUUID().toString())
                .clientId("bruno-client")
                .clientAuthenticationMethod(ClientAuthenticationMethod.NONE)
                .authorizationGrantType(AuthorizationGrantType.AUTHORIZATION_CODE)
                .authorizationGrantType(AuthorizationGrantType.REFRESH_TOKEN)
                .redirectUris(uris-> uris.addAll(List.of(brunoRedirectsUris)))
                .scope(OidcScopes.OPENID)
                .scope(OidcScopes.PROFILE)
                .scope("shipment.read")
                .scope("shipment.write")
                .clientSettings(
                        ClientSettings.builder()
                                .requireProofKey(true) // PKCE mandatory
                                .requireAuthorizationConsent(false) // skip consent
                                .build())
                .tokenSettings(TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(30)).refreshTokenTimeToLive(Duration.ofHours(8)).build())
                .build();

            // 2) Machine-to-machine: client credentials (scripts, k6, service calls)
            RegisteredClient cli = RegisteredClient.withId(UUID.randomUUID().toString())
                    .clientId("shipment-cli")
                    .clientSecret(encoder.encode(cliSecret))
                    .clientAuthenticationMethod(ClientAuthenticationMethod.CLIENT_SECRET_BASIC)
                    .authorizationGrantType(AuthorizationGrantType.CLIENT_CREDENTIALS)
                    .scope("shipment.read")
                    .scope("shipment.write")
                    .tokenSettings(TokenSettings.builder().accessTokenTimeToLive(Duration.ofMinutes(15)).build())
                    .build();

            return new InMemoryRegisteredClientRepository(bruno, cli);
    }
}
