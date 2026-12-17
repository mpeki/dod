package dk.dodgame.selenium.helpers;

import static java.lang.Thread.sleep;

import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.ElementNotInteractableException;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class NavigationHelper {

  private final WebDriver driver;
  public NavigationHelper(WebDriver driver) {
    this.driver = driver;
  }

  public void goHome() {
    waitAndClick(By.cssSelector("a[role='tab'][href$='/home']"));
  }

  public void gotoCharacters() {
    String overviewUrl = "/characters/?(?:[?#].*)?$";
    if (!ExpectedConditions.urlMatches(overviewUrl).apply(driver)) {
      waitAndClick(By.cssSelector("a[role='tab'][href$='/characters']"));
      new WebDriverWait(driver, Duration.ofSeconds(30)).until(ExpectedConditions.urlMatches(overviewUrl));
    }
  }

  public void wait(int millis) {
    try {
      sleep(millis);
    } catch (InterruptedException e) {
      throw new RuntimeException(e);
    }
  }

  public WebElement findElement(By locator) {
    try {
      return driver.findElement(locator);
    } catch (Exception e){
      return driver.findElement(waitFor(locator));
    }
  }

  public By waitFor(By locator) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30), Duration.ofSeconds(1));
    wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    wait.until(ExpectedConditions.elementToBeClickable(locator));
    return locator;
  }

  public void waitAndClick(By locator) {
    WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(30), Duration.ofMillis(250));
    wait.withMessage(() -> "Could not click " + locator + " on " + driver.getCurrentUrl())
        .ignoring(ElementNotInteractableException.class, StaleElementReferenceException.class)
        .until(browser -> {
          WebElement element = ExpectedConditions.elementToBeClickable(locator).apply(browser);
          if (element == null || "true".equals(element.getDomAttribute("aria-disabled"))) {
            return false;
          }
          element.click();
          return true;
        });
  }
}
