package dk.dodgame.selenium.helpers;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class LanguageHelper {

  public static final String ENGLISH = "en";
  public static final String DANISH = "da";
  private final NavigationHelper navigationHelper;

  public LanguageHelper(WebDriver driver) {
    this.navigationHelper = new NavigationHelper(driver);
  }

  public void setLanguage(String language) {
    navigationHelper.waitAndClick(By.xpath("//button[@id='rfs-btn']"));
    if(language.equalsIgnoreCase("en") || language.equalsIgnoreCase("gb")){
      navigationHelper.waitAndClick(By.xpath("//li[@id='rfs-GB']"));
    } else if(language.equalsIgnoreCase("da") || language.equalsIgnoreCase("dk")){
      navigationHelper.waitAndClick(By.xpath("//li[@id='rfs-DK']"));
    } else {
      throw new RuntimeException("Language not supported");
    }
  }
}
