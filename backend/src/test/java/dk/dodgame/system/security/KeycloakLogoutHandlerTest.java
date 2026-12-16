package dk.dodgame.system.security;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.RETURNS_DEEP_STUBS;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import dk.dodgame.system.security.KeycloakLogoutHandler;
import java.time.Instant;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.oidc.OidcIdToken;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.web.client.RestClient;

@Tag("regression")
class KeycloakLogoutHandlerTest {

  private RestClient restClient;
  private KeycloakLogoutHandler keycloakLogoutHandler;
  private Authentication authentication;
  @BeforeEach
  public void setUp() {
    restClient = mock(RestClient.class, RETURNS_DEEP_STUBS);
    RestClient.Builder builder = mock(RestClient.Builder.class);
    when(builder.build()).thenReturn(restClient);
    keycloakLogoutHandler = new KeycloakLogoutHandler(builder);
    authentication = mock(Authentication.class);
  }

  @Test
  void testLogoutSuccessFromKeycloak() {
    // Mocking OidcUser and OidcIdToken
    String issuer = "http://keycloak-instance/auth/realms/test";
    Map<String, Object> claims = new HashMap<>();
    claims.put("sub", "1234567890");
    claims.put("iss", issuer);
    claims.put("customClaim", "claimValue");
    OidcIdToken idToken = new OidcIdToken("testToken", Instant.now(), Instant.now().plusSeconds(60), claims);
    OidcUserAuthority authority = new OidcUserAuthority(idToken, null);
    OidcUser oidcUser = new DefaultOidcUser(Collections.singleton(authority), idToken);

    when(authentication.getPrincipal()).thenReturn(oidcUser);
    when(restClient.get().uri(anyString()).retrieve().toBodilessEntity()).thenReturn(ResponseEntity.ok().build());

    keycloakLogoutHandler.logout(null, null, authentication);

    // Capture the constructed URL
    ArgumentCaptor<String> urlCaptor = ArgumentCaptor.forClass(String.class);
    verify(restClient.get(), times(2)).uri(urlCaptor.capture());

    String actualUrl = urlCaptor.getAllValues().get(1);
    assertTrue(actualUrl.startsWith(issuer + "/protocol/openid-connect/logout"));
    assertTrue(actualUrl.contains("id_token_hint=testToken"));

  }

  @Test
  void testRestClientBuilderIsNull() {
    assertThrows(NullPointerException.class, () -> new KeycloakLogoutHandler(null));
  }

  @Test
  void testLogoutErrorFromKeycloak() {
    // Mocking OidcUser and OidcIdToken
    Map<String, Object> claims = new HashMap<>();
    claims.put("sub", "1234567890");
    claims.put("customClaim", "claimValue");
    OidcIdToken idToken = new OidcIdToken("testToken", Instant.now(), Instant.now().plusSeconds(60), claims);
    OidcUserAuthority authority = new OidcUserAuthority(idToken, null);
    OidcUser oidcUser = new DefaultOidcUser(Collections.singleton(authority), idToken);

    when(authentication.getPrincipal()).thenReturn(oidcUser);
    when(restClient.get().uri(anyString()).retrieve().toBodilessEntity()).thenReturn(ResponseEntity.badRequest().build());

    keycloakLogoutHandler.logout(null, null, authentication);

    verify(restClient.get(), times(2)).uri(anyString());
  }
}
