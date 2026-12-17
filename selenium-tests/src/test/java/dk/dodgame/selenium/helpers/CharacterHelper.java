package dk.dodgame.selenium.helpers;

import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;

import org.openqa.selenium.*;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import com.github.javafaker.Faker;

public class CharacterHelper {

	private final WebDriver driver;
	private final NavigationHelper navigationHelper;

	private WebDriverWait wait;
	private Faker faker;


	public CharacterHelper(WebDriver webDriver) {
		this.driver = webDriver;
		this.navigationHelper = new NavigationHelper(driver);
		this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
		this.faker = new Faker();
	}

	public void createCharacter(String name, boolean hero, String ageGroup, String raceName) {
		WebDriverWait creationWait = new WebDriverWait(driver, Duration.ofSeconds(30));
		navigationHelper.gotoCharacters();
		navigationHelper.waitAndClick(By.cssSelector("button[aria-label='add']"));

		By dialogTitle = By.id("create-character-title");
		creationWait.until(ExpectedConditions.visibilityOfElementLocated(dialogTitle));
		navigationHelper.findElement(By.cssSelector("[role='dialog'] input[name='characterName']")).sendKeys(name);
		if (hero) {
			navigationHelper.waitAndClick(By.xpath("//div[@role='dialog']//label[.//input[@name='hero']]"));
		}
		selectCreateOption("create-character-age", ageGroup);
		selectCreateOption("create-character-race", raceName);
		navigationHelper.waitAndClick(By.cssSelector("[role='dialog'] button[type='submit']"));
		creationWait.until(ExpectedConditions.invisibilityOfElementLocated(dialogTitle));

		String cardTitle = name.length() > 15 ? name.substring(0, 15) + "..." : name;
		creationWait.withMessage("Character card did not appear for " + name)
				.until(browser -> browser.findElements(By.cssSelector("a[href*='/characters/'] .MuiCardHeader-title"))
						.stream().anyMatch(title -> cardTitle.equals(title.getText())));
	}

	private void selectCreateOption(String fieldId, String label) {
		navigationHelper.waitAndClick(By.id(fieldId));
		navigationHelper.waitAndClick(By.xpath("//*[@role='listbox']//*[@role='option'][normalize-space(.)='" + label + "']"));
	}

	public void deleteCharacter(String name) {
		By characterName = By.xpath("//span[text()='" + name + "']");
		By deleteButton = By.xpath("//span[text()='" + name
				+ "']/ancestor::div[contains(@class, 'MuiPaper-root')][1]//button[@title='Delete']");
		navigationHelper.waitAndClick(deleteButton);
		new WebDriverWait(driver, Duration.ofSeconds(30))
				.until(ExpectedConditions.invisibilityOfElementLocated(characterName));
	}

	public void renameCharacter(String oldName, String newName) {
		selectCharacter(oldName);
		WebElement nameField = driver.findElement(By.xpath("//span[text()='Name']"));
		nameField.click();
		WebElement nameInputField = driver.switchTo().activeElement();
		nameInputField.sendKeys(newName);
		nameInputField.sendKeys(Keys.ENTER);
		navigationHelper.gotoCharacters();
		navigationHelper.wait(300);
	}

	public void activateCharacter(String name) {
		WebElement namedCardSpan = navigationHelper.findElement(By.xpath("//span[text()='" + name + "']"));
		assertTrue(namedCardSpan.findElement(By.xpath("ancestor::a/div[2]")).getText().contains("Starting Silver"));
		namedCardSpan.findElement(By.xpath("//button[@title='Activate']")).click();
		navigationHelper.wait(500);
		assertTrue(namedCardSpan.findElement(By.xpath("ancestor::a/div[2]")).getText().contains("Total Hit Points"));
	}

	public void buySkill(String skillCategory, String skillName, String fvValue) {
		WebElement addSkillButton = navigationHelper.findElement(By.xpath(
				"//div[span[text()='Base Skill Points']]/following-sibling::button[contains(@class, 'MuiButtonBase-root')]"));
		addSkillButton.click();
		WebElement filterDropdownInput = driver.findElement(
				By.xpath("//div[text()='1. Set Filter']/following-sibling::div//input[@role='combobox']"));

		filterDropdownInput.click();
		filterDropdownInput.sendKeys(skillCategory);
		filterDropdownInput.sendKeys(Keys.ENTER);
		WebElement skillDropdownInput = driver.findElement(
				By.xpath("//div[text()='2. Choose Skill']/following-sibling::div//input[@role='combobox']"));
		skillDropdownInput.click();
		skillDropdownInput.sendKeys(skillName);
		skillDropdownInput.sendKeys(Keys.TAB);
		if ("primary.weapon".equalsIgnoreCase(skillName)) {
			skillDropdownInput.sendKeys(Keys.TAB);
			WebElement weaponDropdownInput = driver.switchTo().activeElement();
			weaponDropdownInput.sendKeys("short.sword");
			weaponDropdownInput.sendKeys(Keys.TAB);
		}

		if ("secondary.weapon".equalsIgnoreCase(skillName)) {
			skillDropdownInput.sendKeys(Keys.TAB);
			WebElement weaponDropdownInput = driver.switchTo().activeElement();
			weaponDropdownInput.sendKeys("short.sword");
			weaponDropdownInput.sendKeys(Keys.TAB);
		}

		WebElement fvToBuy = driver.findElement(By.xpath("//input[@name='modifier']"));
		fvToBuy.click();
		fvToBuy.sendKeys(fvValue);

		WebElement buyButton = driver.findElement(By.xpath("//button[text()='Buy']"));
		navigationHelper.wait(300);
		if (buyButton.isEnabled()) {
			navigationHelper.waitAndClick(By.xpath("//button[text()='Buy']"));
		} else {
			navigationHelper.waitAndClick(By.xpath("//button[text()='Cancel']"));
		}
		navigationHelper.wait(300);
	}

	public void buySkills() {
		SkillInfo[] skillsToBuy = {
				new SkillInfo("combat", "primary.weapon", "15"),
				new SkillInfo("combat", "secondary.weapon", "15"),
				new SkillInfo("B", "Acrobatics", "5"),
				new SkillInfo("A", "fst", "15"),
				new SkillInfo("knowledge", "astrology", "10"),
				new SkillInfo("combat", "fast.draw", "10"),
				new SkillInfo("thieving", "sneak", "8"),
				new SkillInfo("communication", "bargain", "8"),
				new SkillInfo("thieving", "jump", "7"),
				new SkillInfo("thieving", "pick.locks", "6"),
				new SkillInfo("outdoor", "camouflage", "5"),
				new SkillInfo("outdoor", "animal.training", "5")};
		for (SkillInfo skill : skillsToBuy) {
			if (getRemainingSP() < 10) {
				break;
			}
			buySkill(skill.category, skill.skillName, skill.points);
		}
	}

	public void selectCharacter(String name) {
		WebElement namedCardSpan = driver.findElement(By.xpath("//span[text()='" + name + "']"));
		WebElement containerDiv = namedCardSpan.findElement(
				By.xpath(".//ancestor::div[contains(@class, 'MuiPaper-root')][1]"));
		containerDiv.click();
	}

	public String getRandomBo() {
		return faker.name().firstName();
	}

	public int getRemainingSP() {
		navigationHelper.wait(500);
		String remainingSP = driver.findElement(By.xpath("//div[span[text()='Base Skill Points']]/p")).getText();
		return Integer.parseInt(remainingSP);
	}

	public int getCurrentSilver() {
		navigationHelper.wait(500);
		String silver = driver.findElement(By.xpath("//th[contains(text(), 'Silver')]/following-sibling::th")).getText();
		return Integer.parseInt(silver);
	}

	public void deleteSkill(String skillName) {
		driver.findElement(By.xpath("//td[contains(text(), '" + skillName + "')]/following-sibling::td[3]")).click();
	}

	public void buyWeapon(String weaponKey) {
		navigationHelper.waitAndClick(By.cssSelector("button[title='Buy Weapon/Shield']"));
		navigationHelper.waitAndClick(By.cssSelector("#select[role='combobox']"));
		navigationHelper.waitAndClick(By.cssSelector("[role='option'][data-value='" + weaponKey + "']"));
		WebElement silver = wait.until(ExpectedConditions.elementToBeClickable(By.name("silver")));
		silver.click();
		silver.sendKeys("25");
		wait.until(ExpectedConditions.elementToBeClickable(By.xpath("//button[text()='Buy']"))).click();
	}

	public void sellWeapon(String weaponKey) {
		navigationHelper.waitAndClick(By.xpath("//td[contains(text(), '" + weaponKey + "')]/following-sibling::td[8]"));
	}
}
