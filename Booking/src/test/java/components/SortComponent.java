package components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.BasePage;

public class SortComponent extends BasePage {

    private final By cookieAcceptButton = By.id("onetrust-accept-btn-handler");
    private final By signInPopupCloseButton = By.xpath("//button[@aria-label='Dismiss sign-in info.']");
    private final By propertyCard = By.cssSelector("[data-testid='property-card']");

    private final By sortButton = By.cssSelector("[data-testid='sorters-dropdown-trigger']");
    private final By sortButtonFallback = By.xpath("//button[contains(.,'Sort by') or contains(.,'Our top picks')]");
    private final By lowestPriceOption = By.xpath(
            "//*[self::button or self::div or self::span][contains(.,'Price (lowest first)') or contains(.,'Lowest price first')]"
    );

    public SortComponent(WebDriver driver) {
        super(driver);
    }

    public void sortByLowestPrice() {
        closeTransientOverlays();

        int resultsBeforeSort = getResultsCount();

        if (!clickIfPresent(sortButton, 5)) {
            clickIfPresent(sortButtonFallback, 5);
        }

        if (!clickIfPresent(lowestPriceOption, 5)) {
            jsClickIfPresent(lowestPriceOption, 5);
        }

        hardWait(3000);
        closeTransientOverlays();

        wait.until(driver -> {
            try {
                return getResultsCount() > 0;
            } catch (Exception e) {
                return false;
            }
        });

        System.out.println("Results before sort: " + resultsBeforeSort);
        System.out.println("Results after sort: " + getResultsCount());
        System.out.println("Current URL after sort: " + driver.getCurrentUrl());
    }

    private int getResultsCount() {
        return driver.findElements(propertyCard).size();
    }

    private void closeTransientOverlays() {
        clickIfPresent(cookieAcceptButton, 2);
        clickIfPresent(signInPopupCloseButton, 2);
    }
}