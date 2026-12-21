package dk.dodgame.selenium;

import static dk.dodgame.selenium.helpers.AuthenticationHelper.logout;
import static org.junit.jupiter.api.Assertions.*;

import dk.dodgame.selenium.helpers.AuthenticationHelper;
import dk.dodgame.selenium.helpers.CharacterHelper;
import dk.dodgame.selenium.helpers.LanguageHelper;
import dk.dodgame.selenium.helpers.NavigationHelper;
import io.github.artsok.RepeatedIfExceptionsTest;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.interactions.Actions;
import org.openqa.selenium.Keys;
import org.openqa.selenium.logging.LogType;
import org.openqa.selenium.logging.LoggingPreferences;
import org.openqa.selenium.remote.RemoteWebDriver;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.URL;
import java.time.Duration;
import java.util.logging.Level;

@ExtendWith(ScreenshotOnFailureExtension.class)
@Tag("integration")
class CharacterTest {

    static JavascriptExecutor js;
    private static WebDriver driver;
    private CharacterHelper characterHelper;
    private NavigationHelper navigationHelper;
    private LanguageHelper languageHelper;

    private static final String APP_HOME_URL = "http://ui:80/home";
    private static final By SIGNED_IN = By.cssSelector("#auth-tab:is([aria-label='Logout'], [aria-label='Log ud'])");
    private static final String AGE_GROUP_OLD = "Old";
    private static final String AGE_GROUP_YOUNG = "Young";
    private static final String RACE_HUMAN = "Human";
    private static final String RACE_DWARF = "Dwarf";
    private static final int TEST_NUM_RETRY = 3;
    private static final int TEST_MIN_SUCCESS = 1;

    @BeforeAll
    static void setUp() throws MalformedURLException, URISyntaxException {

		// Check if tests should run locally or against Selenium Hub
		String runMode = System.getProperty("seleniumRunMode", "local"); // Default to "local" if not specified
		String headlessMode = System.getProperty("headlessMode", "true"); // Default to "true" if not specified

        ChromeOptions options = new ChromeOptions();
        options.addArguments("--window-size=1920,1080");
        LoggingPreferences logging = new LoggingPreferences();
        logging.enable(LogType.BROWSER, Level.SEVERE);
        options.setCapability("goog:loggingPrefs", logging);

        // Only add headless argument if headlessMode is "true"
        if ("true".equalsIgnoreCase(headlessMode)) {
            options.addArguments("--headless");
        }

        if ("hub".equalsIgnoreCase(runMode)) {
            URL hubUrl = new URI("http://localhost:4444/wd/hub").toURL();
            driver = new RemoteWebDriver(hubUrl, options);
        } else {
            driver = new ChromeDriver(options);
        }

        AuthenticationHelper authenticationHelper = new AuthenticationHelper(driver);

        driver.manage().timeouts().implicitlyWait(Duration.ofMillis(1000));
        js = (JavascriptExecutor) driver;

        driver.get(APP_HOME_URL);

        // Maximize window when not in headless mode
        if (!"true".equalsIgnoreCase(headlessMode)) {
            driver.manage().window().maximize();
        }
        ScreenshotOnFailureExtension.setDriver(driver);
        authenticationHelper.createRandomUserAndLogin();
        new NavigationHelper(driver).waitFor(SIGNED_IN);

    }

    @AfterAll
    static void tearDown() {
        if (driver != null) {
            try {
                driver.get(APP_HOME_URL);
                logout(driver);
            } finally {
                driver.quit();
            }
        }
    }

    @BeforeEach
    void beforeEach() {
        driver.get(APP_HOME_URL);
        characterHelper = new CharacterHelper(driver);
        navigationHelper = new NavigationHelper(driver);
        languageHelper = new LanguageHelper(driver);
        navigationHelper.waitFor(SIGNED_IN);
        languageHelper.setLanguage(LanguageHelper.ENGLISH);
    }

    @Test
    @DisplayName("Retain language and authentication on reload, and render the grid and print sheet")
    void verifyUpgradedBrowserFlows() {
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        driver.manage().logs().get(LogType.BROWSER);

        languageHelper.setLanguage(LanguageHelper.DANISH);
        By danishCharactersTab = By.xpath("//a[normalize-space(.)='Karakterer']");
        navigationHelper.waitFor(danishCharactersTab);
        driver.get("http://ui:80/items");
        navigationHelper.waitFor(danishCharactersTab);
        wait.until(browser -> !browser.findElements(By.cssSelector("[role='grid'] [role='row'][data-id]")).isEmpty());
        assertTrue(driver.getCurrentUrl().endsWith("/items"));

        languageHelper.setLanguage(LanguageHelper.ENGLISH);
        String charName = characterHelper.getRandomBo();
        navigationHelper.gotoCharacters();
        characterHelper.createCharacter(charName, true, AGE_GROUP_OLD, RACE_HUMAN);
        navigationHelper.findElement(By.xpath("//span[text()='" + charName + "']"));
        characterHelper.selectCharacter(charName);
        wait.until(browser -> !browser.findElements(By.cssSelector("#character-panel:not([hidden]) .MuiPaper-root")).isEmpty());
        String characterUrl = driver.getCurrentUrl();
        driver.navigate().refresh();
        wait.until(browser -> !browser.findElements(By.cssSelector("#character-panel:not([hidden]) .MuiPaper-root")).isEmpty());
        assertEquals(characterUrl, driver.getCurrentUrl());

        // Check the rendered print preview instead of invoking Chrome's native print dialog.
        navigationHelper.waitAndClick(By.cssSelector("button[title='print']"));
        wait.until(browser -> Boolean.TRUE.equals(js.executeScript("""
                const dialog = document.querySelector('.MuiDialog-root');
                return dialog && Array.from(dialog.querySelectorAll('input'))
                  .some(input => input.value === arguments[0]);
                """, charName)));
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        wait.until(browser -> browser.findElements(By.cssSelector(".MuiDialog-root")).isEmpty());
        navigationHelper.gotoCharacters();
        characterHelper.deleteCharacter(charName);

        var uncaughtErrors = driver.manage().logs().get(LogType.BROWSER).getAll().stream()
                .filter(entry -> entry.getMessage().contains("Uncaught"))
                .toList();
        assertTrue(uncaughtErrors.isEmpty(), uncaughtErrors::toString);
    }

    @Test
    @DisplayName("Create a Hunter with profession skills")
    void createHunter() {
        String name = characterHelper.getRandomBo();
        characterHelper.createCharacter(name, true, AGE_GROUP_OLD, RACE_HUMAN, "Hunter");
        characterHelper.selectCharacter(name);
        navigationHelper.findElement(By.xpath("//p[normalize-space(.)='Hunter']"));
        navigationHelper.findElement(By.xpath("//td[normalize-space(.)='Hunting']"));
        navigationHelper.waitAndClick(By.cssSelector("button[title='print']"));
        WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30));
        wait.until(browser -> browser.findElements(By.cssSelector("[role='dialog'] input")).stream()
                .anyMatch(input -> "Hunter".equals(input.getDomProperty("value"))));
        new Actions(driver).sendKeys(Keys.ESCAPE).perform();
        wait.until(browser -> browser.findElements(By.cssSelector("[role='dialog']")).isEmpty());
        navigationHelper.gotoCharacters();
        characterHelper.deleteCharacter(name);
    }

    //  @RepeatedTest(value = TEST_NUM_RETRY, failureThreshold = TEST_FAIL_THRESHOLD)
    @DisplayName("Create and delete character.")
    @RepeatedIfExceptionsTest(name = "Rerun failed test. {currentRepetition}/{totalRepetitions}", repeats = TEST_NUM_RETRY, minSuccess = TEST_MIN_SUCCESS)
    void createAndDeleteCharacter() {
        String charName = characterHelper.getRandomBo();
        navigationHelper.gotoCharacters();
        characterHelper.createCharacter(charName, true, AGE_GROUP_OLD, RACE_HUMAN);
        WebElement nameSpan = navigationHelper.findElement(By.xpath("//span[text()='" + charName + "']"));
        assertEquals(charName, nameSpan.getText());
        characterHelper.deleteCharacter(charName);
        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + charName + "']")));
    }

    @DisplayName("Create, rename, and delete character.")
    @RepeatedIfExceptionsTest(name = "Rerun failed test. {currentRepetition}/{totalRepetitions}", repeats = TEST_NUM_RETRY, minSuccess = TEST_MIN_SUCCESS)
    void createRenameAndDeleteCharacter() {
        String oldBo = characterHelper.getRandomBo();
        String newBo = characterHelper.getRandomBo();
        navigationHelper.gotoCharacters();
        characterHelper.createCharacter(oldBo, true, AGE_GROUP_OLD, RACE_HUMAN);
        String matchString = oldBo.length() > 10 ? oldBo.substring(0, 10) : oldBo;
        assertEquals(oldBo, navigationHelper.findElement(By.xpath("//span[starts-with(text(), '" + matchString + "')]")).getText());
        characterHelper.renameCharacter(oldBo, newBo);
        matchString = newBo.length() > 10 ? newBo.substring(0, 10) : newBo;
        assertEquals(newBo, navigationHelper.findElement(By.xpath("//span[starts-with(text(), '" + matchString + "')]")).getText());

        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + oldBo + "']")));

        characterHelper.deleteCharacter(newBo);

        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + newBo + "']")));
    }

    @DisplayName("Create a character, buy and remove skill, delete the character.")
    @RepeatedIfExceptionsTest(name = "Rerun failed test. {currentRepetition}/{totalRepetitions}", repeats = TEST_NUM_RETRY, minSuccess = TEST_MIN_SUCCESS)
    void createBuySkillRemoveSkillAndDeleteCharacter() {
        String bo = characterHelper.getRandomBo();
        navigationHelper.gotoCharacters();
        characterHelper.createCharacter(bo, true, AGE_GROUP_OLD, RACE_HUMAN);
        String matchString = bo.length() > 10 ? bo.substring(0, 10) : bo;
        assertEquals(bo, navigationHelper.findElement(By.xpath("//span[text()='" + matchString + "']")).getText());

        characterHelper.selectCharacter(bo);

        int spBefore = characterHelper.getRemainingSP();
        characterHelper.buySkill("B", "Acrobatics", "5");
        int spAfter = characterHelper.getRemainingSP();
        assertTrue(spAfter < spBefore);
        characterHelper.deleteSkill("Acrobatics");
        spAfter = characterHelper.getRemainingSP();
        assertEquals(spBefore, spAfter);
        navigationHelper.gotoCharacters();
        characterHelper.deleteCharacter(bo);
        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + matchString + "']")));
    }

    @DisplayName("Create, activate and delete a character,")
    @RepeatedIfExceptionsTest(name = "Rerun failed test. {currentRepetition}/{totalRepetitions}", repeats = TEST_NUM_RETRY, minSuccess = TEST_MIN_SUCCESS)
    void createCharacterAndBuySkillsAndActivate() {
        String bo = characterHelper.getRandomBo();
        characterHelper.createCharacter(bo, true, AGE_GROUP_YOUNG, RACE_HUMAN);
        String matchString = bo.length() > 10 ? bo.substring(0, 10) : bo;
        assertEquals(bo, driver.findElement(By.xpath("//span[text()='" + matchString + "']")).getText());
        characterHelper.selectCharacter(bo);
        assertEquals(260, characterHelper.getRemainingSP());
        characterHelper.buySkills();
        int remainingSP = characterHelper.getRemainingSP();
        assertTrue(remainingSP < 10, "Remaining SP: " + remainingSP);
        navigationHelper.gotoCharacters();
        characterHelper.activateCharacter(bo);
        characterHelper.deleteCharacter(bo);

        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + matchString + "']")));

        navigationHelper.goHome();
    }

    @DisplayName("Create, buy weapon, and delete character")
    @RepeatedIfExceptionsTest(name = "Rerun failed test. {currentRepetition}/{totalRepetitions}", repeats = TEST_NUM_RETRY, minSuccess = TEST_MIN_SUCCESS)
    void createBuyWeaponSellWeaponAndDeleteCharacter() {
        String bo = characterHelper.getRandomBo();
        navigationHelper.gotoCharacters();

        characterHelper.createCharacter(bo, true, AGE_GROUP_OLD, RACE_HUMAN);
        navigationHelper.gotoCharacters();

        String matchString = bo.length() > 10 ? bo.substring(0, 10) : bo;
        assertEquals(bo, driver.findElement(By.xpath("//span[text()='" + matchString + "']")).getText());

        characterHelper.selectCharacter(bo);
        characterHelper.selectSheetTab("health");
        int startingFunds = characterHelper.getFundsInSilver();
        characterHelper.buyWeapon("hammer");
        assertEquals(startingFunds - 25, characterHelper.getFundsInSilver());
        characterHelper.sellWeapon("hammer");
        assertEquals(startingFunds, characterHelper.getFundsInSilver());
        characterHelper.selectSheetTab("character");
        navigationHelper.gotoCharacters();
        characterHelper.deleteCharacter(bo);

        assertThrows(
                org.openqa.selenium.NoSuchElementException.class,
                () -> driver.findElement(By.xpath("//span[text()='" + matchString + "']")));
    }
}
