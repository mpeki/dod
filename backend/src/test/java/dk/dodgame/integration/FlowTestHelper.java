package dk.dodgame.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import lombok.extern.slf4j.Slf4j;

import dk.dodgame.data.CharacterDTO;
import dk.dodgame.data.RaceDTO;
import dk.dodgame.data.SkillDTO;
import dk.dodgame.domain.changerequest.model.ChangeRequest;
import dk.dodgame.domain.changerequest.model.ChangeStatus;
import dk.dodgame.domain.changerequest.model.ChangeStatusLabel;
import dk.dodgame.domain.changerequest.model.ChangeType;
import dk.dodgame.domain.character.model.AgeGroup;
import dk.dodgame.domain.character.model.BaseTraitName;
import dk.dodgame.domain.character.model.CharacterState;
import dk.dodgame.domain.skill.SkillService;
import dk.dodgame.domain.skill.model.Category;

@Slf4j
public class FlowTestHelper {

	private final String serviceUrl;
	private final HttpHeaders headers;
	private final HttpClient httpClient;
	private final ObjectMapper mapper;

	public FlowTestHelper(String authUrl, String serviceUrl, HttpHeaders headers) {
		this.serviceUrl = serviceUrl;
		this.mapper = new ObjectMapper()
				.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
		httpClient = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
		try {
			headers.setBearerAuth(getAuthToken(authUrl));
		} catch (JsonProcessingException e) {
			throw new RuntimeException(e);
		}
		this.headers = headers;
	}

	String getAuthToken(String authUrl) throws JsonProcessingException {

		String authRequest = "username=msp&password=msp123&client_id=dodgame-api&grant_type=password";
		HttpHeaders requestHeaders = new HttpHeaders();
		requestHeaders.set("Content-Type", "application/x-www-form-urlencoded");
		
		// Use Map instead of String to properly deserialize the JSON response
		ResponseEntity<Map> authResponse = send("POST", authUrl, requestHeaders, authRequest, Map.class);

		assertEquals(HttpStatus.OK, authResponse.getStatusCode());
		assertNotNull(authResponse.getBody());

		// Extract access token directly from the map
		String authToken = (String) authResponse.getBody().get("access_token");
		assertNotNull(authToken, "Access token not found in response");

		log.info("Auth response: {}", authToken);
		return authToken;
	}

	void assertDeleted(String charId) {
		String getCharacterUrl = serviceUrl + "/char/" + charId;
		HttpClientErrorException thrown = Assertions.assertThrows(
				HttpClientErrorException.class, () -> get(getCharacterUrl, Void.class));
		assertEquals(HttpStatus.NOT_FOUND, thrown.getStatusCode());
	}

	CharacterDTO createNewCharacter(String name, boolean isHero) {
		return createNewCharacter(name, isHero, HttpStatus.OK, true);
	}

	String[] createManyCharacters(int numChar, String race) {
		String bulkCreateCharactersUrl = serviceUrl + "/char/bulk/create/" + numChar + "/" + race;
		ResponseEntity<String[]> createdResponse = post(bulkCreateCharactersUrl, null, String[].class);
		return createdResponse.getBody();
	}

	CharacterDTO createNewCharacter(String name, boolean isHero, HttpStatus expectedStatus, boolean doAsserts) {
		String createCharacterUrl = serviceUrl + "/char";
		CharacterDTO character = CharacterDTO
				.builder()
				.name(name)
				.race(RaceDTO.builder().name("human").build())
				.ageGroup(AgeGroup.MATURE)
				.hero(isHero)
				.build();

		ResponseEntity<CharacterDTO> createdResponse = post(createCharacterUrl, character, CharacterDTO.class);

		assertEquals(expectedStatus, createdResponse.getStatusCode());
		if (doAsserts) {
			assertNotNull(createdResponse.getBody());
			assertEquals(CharacterState.INIT_COMPLETE, createdResponse.getBody().getState());
		}

		return createdResponse.getBody();
	}

	CharacterDTO getCharById(String charId) {
		String getCharacterUrl = serviceUrl + "/char/" + charId;
		ResponseEntity<CharacterDTO> getResponse = get(getCharacterUrl, CharacterDTO.class);
		assertEquals(HttpStatus.OK, getResponse.getStatusCode());
		return getResponse.getBody();
	}

	CharacterDTO buyHeroPoints(String charId, int amountToBuy) {
		String changeCharUrl = serviceUrl + "/change/char/" + charId;

		ChangeRequest increaseHeroPoints = ChangeRequest
				.builder()
				.changeDescription("Increase hero points")
				.changeType(ChangeType.HERO_POINTS)
				.modifier(amountToBuy)
				.build();

		ResponseEntity<ChangeRequest> changeResponse = post(changeCharUrl, increaseHeroPoints, ChangeRequest.class);
		assertEquals(HttpStatus.OK, changeResponse.getStatusCode());
		assertNotNull(changeResponse.getBody());
		assertEquals(ChangeStatus.APPROVED, changeResponse.getBody().getStatus());
		assertEquals(ChangeStatusLabel.OK_HERO_POINTS_INCREASE, changeResponse.getBody().getStatusLabel());
		return getCharById(charId);
	}

	CharacterDTO buyBaseTraitIncrease(String charId, BaseTraitName baseTrait, int pointToBuy) {
		String changeCharUrl = serviceUrl + "/change/char/" + charId;
		ChangeRequest increaseBaseTrait = ChangeRequest
				.builder()
				.changeDescription("Increase base trait STRENGTH")
				.changeType(ChangeType.BASE_TRAIT)
				.modifier(pointToBuy)
				.changeKey(baseTrait)
				.build();

		ResponseEntity<ChangeRequest> changeResponse = post(changeCharUrl, increaseBaseTrait, ChangeRequest.class);
		assertEquals(HttpStatus.OK, changeResponse.getStatusCode());
		assertNotNull(changeResponse.getBody());
		assertEquals(ChangeStatus.APPROVED, changeResponse.getBody().getStatus());
		assertEquals(ChangeStatusLabel.OK_BASE_TRAIT_MODIFICATION, changeResponse.getBody().getStatusLabel());
		return getCharById(charId);
	}

	int buySkills(String charId) throws InterruptedException {
		int numSkillsBought = 0;
		for (SkillDTO skill : fetchAvailableSkills()) {

			int fvToBuy = skill.getCategory() == Category.A ? 15 : 3;
			CharacterDTO fetchedChar = getCharById(charId);
			ResponseEntity<ChangeRequest> buySkillResponse = buySkill(charId, skill, fvToBuy);
			assertNotNull(buySkillResponse.getBody());
			if (SkillService.calculateNewSkillPrice(fetchedChar, skill, fvToBuy) > fetchedChar.getBaseSkillPoints()) {
				assertEquals(ChangeStatus.REJECTED, buySkillResponse.getBody().getStatus());
				assertEquals(ChangeStatusLabel.INSUFFICIENT_SKILL_POINTS, buySkillResponse.getBody().getStatusLabel());
				break;
			} else {
				assertEquals(ChangeStatus.APPROVED, buySkillResponse.getBody().getStatus());
				assertEquals(ChangeStatusLabel.OK_SKILL_BOUGHT, buySkillResponse.getBody().getStatusLabel());
				numSkillsBought++;
			}
		}
		return numSkillsBought;
	}

	ResponseEntity<ChangeRequest> buySkill(String charId, SkillDTO skill, int fvToBuy) {
		String changeCharUrl = serviceUrl + "/change/char/" + charId;

		ChangeRequest buySkillRequest = ChangeRequest
				.builder()
				.changeDescription("Buy another skill...")
				.changeType(ChangeType.NEW_SKILL)
				.modifier(fvToBuy)
				.changeKey(skill.getKey())
				.build();
		//Buy skills
		ResponseEntity<ChangeRequest> buySkillResponse = post(changeCharUrl, buySkillRequest, ChangeRequest.class);

		assertEquals(HttpStatus.OK, buySkillResponse.getStatusCode());
		return buySkillResponse;
	}

	SkillDTO[] fetchAvailableSkills() {
		String fetchSkillsUrl = serviceUrl + "/skill";
		ResponseEntity<SkillDTO[]> skillsResponse = get(fetchSkillsUrl, SkillDTO[].class);
		return skillsResponse.getBody();
	}

	ResponseEntity<ChangeRequest> makeCharacterReadyToPlay(String charId) {
		String changeCharUrl = serviceUrl + "/change/char/" + charId;
		ChangeRequest readyForPlayRequest = ChangeRequest
				.builder()
				.changeDescription("Ready to play")
				.changeType(ChangeType.CHARACTER_READY_TO_PLAY)
				.changeKey(CharacterState.READY_TO_PLAY)
				.build();

		ResponseEntity<ChangeRequest> response = post(changeCharUrl, readyForPlayRequest, ChangeRequest.class);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		return response;
	}

	void deleteCharacter(String charId) {
		String deleteCharacterUrl = serviceUrl + "/char/" + charId;
		send("DELETE", deleteCharacterUrl, headers, null, Void.class);
		//Make sure it is gone!
		assertDeleted(charId);
	}

	public CharacterDTO[] fetchAllCharacters() {
		String fetchAllCharactersUrl = serviceUrl + "/char";

		ResponseEntity<CharacterDTO[]> skillsResponse = get(fetchAllCharactersUrl, CharacterDTO[].class);

		return skillsResponse.getBody();
	}

	private <T> ResponseEntity<T> get(String url, Class<T> responseType) {
		return send("GET", url, headers, null, responseType);
	}

	private <T> ResponseEntity<T> post(String url, Object body, Class<T> responseType) {
		return send("POST", url, headers, body, responseType);
	}

	private <T> ResponseEntity<T> send(String method, String url, HttpHeaders requestHeaders,
			Object body, Class<T> responseType) {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create(url));
		requestHeaders.forEach((name, values) -> values.forEach(value -> request.header(name, value)));
		try {
			HttpRequest.BodyPublisher publisher;
			if (body == null) {
				publisher = HttpRequest.BodyPublishers.noBody();
			} else if (body instanceof String text
					&& requestHeaders.getContentType() != null
					&& requestHeaders.getContentType().isCompatibleWith(
							org.springframework.http.MediaType.APPLICATION_FORM_URLENCODED)) {
				publisher = HttpRequest.BodyPublishers.ofString(text);
			} else {
				if (requestHeaders.getContentType() == null) {
					request.header(HttpHeaders.CONTENT_TYPE, "application/json");
				}
				publisher = HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(body));
			}
			HttpResponse<byte[]> response = httpClient.send(
					request.method(method, publisher).build(), HttpResponse.BodyHandlers.ofByteArray());
			HttpStatusCode status = HttpStatusCode.valueOf(response.statusCode());
			HttpHeaders responseHeaders = new HttpHeaders();
			response.headers().map().forEach(responseHeaders::put);
			byte[] responseBody = response.body();
			if (status.is4xxClientError()) {
				throw HttpClientErrorException.create(status, status.toString(), responseHeaders, responseBody,
						StandardCharsets.UTF_8);
			}
			if (status.is5xxServerError()) {
				throw HttpServerErrorException.create(status, status.toString(), responseHeaders, responseBody,
						StandardCharsets.UTF_8);
			}
			T responseValue = responseBody.length == 0 || responseType == Void.class
					? null : mapper.readValue(responseBody, responseType);
			return ResponseEntity.status(status).headers(responseHeaders).body(responseValue);
		} catch (IOException e) {
			throw new RuntimeException("HTTP request failed: " + method + " " + url, e);
		} catch (InterruptedException e) {
			Thread.currentThread().interrupt();
			throw new RuntimeException("HTTP request interrupted: " + method + " " + url, e);
		}
	}
}
