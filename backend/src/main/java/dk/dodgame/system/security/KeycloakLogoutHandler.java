package dk.dodgame.system.security;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Slf4j
@Component
public class KeycloakLogoutHandler implements LogoutHandler {

  private final RestClient restClient;

  public KeycloakLogoutHandler(RestClient.Builder restClientBuilder) {
    this.restClient = restClientBuilder.build();
  }

  @Override
  public void logout(HttpServletRequest request, HttpServletResponse response, Authentication auth) {
    logoutFromKeycloak((OidcUser) auth.getPrincipal());
  }

  private void logoutFromKeycloak(OidcUser user) {
    String endSessionEndpoint = user.getIssuer() + "/protocol/openid-connect/logout";
    UriComponentsBuilder builder = UriComponentsBuilder
        .fromUriString(endSessionEndpoint)
        .queryParam("id_token_hint", user.getIdToken().getTokenValue());

    var logoutResponse = restClient.get().uri(builder.toUriString()).retrieve().toBodilessEntity();
    if (logoutResponse.getStatusCode().is2xxSuccessful()) {
      log.info("Successfully logged out from Keycloak");
    } else {
      log.error("Could not propagate logout to Keycloak");
    }
  }
}

