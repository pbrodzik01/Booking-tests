package pages;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class PropertyDetailsPage extends BasePage {

    private final By propertyTitle = By.xpath("//h2 | //h1");
    private final By galleryOrMainContent = By.xpath("//*[contains(@data-testid,'property-gallery')] | //main | //h1 | //h2");

    public PropertyDetailsPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        wait.until(driver -> driver.getCurrentUrl().contains("hotel")
                || driver.getCurrentUrl().contains("property")
                || driver.getCurrentUrl().contains("booking.com"));
        waitForVisibility(galleryOrMainContent);
    }

    public boolean isAt() {
        String url = driver.getCurrentUrl().toLowerCase();
        return (url.contains("hotel") || url.contains("property") || url.contains("booking.com"))
                && isDisplayed(galleryOrMainContent, 8);
    }

    public String getPropertyTitle() {
        return getText(propertyTitle);
    }
}