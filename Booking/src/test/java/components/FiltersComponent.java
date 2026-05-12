package components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.BasePage;

public class FiltersComponent extends BasePage {

    private final By cookieAcceptButton = By.id("onetrust-accept-btn-handler");
    private final By signInPopupCloseButton = By.xpath("//button[@aria-label='Dismiss sign-in info.']");
    private final By propertyCard = By.cssSelector("[data-testid='property-card']");

    private final By fourStarFilter = By.xpath(
            "//label[contains(.,'4 stars') or contains(.,'4 star')] | //*[@role='checkbox' and contains(.,'4 stars')]"
    );
    private final By fiveStarFilter = By.xpath(
            "//label[contains(.,'5 stars') or contains(.,'5 star')] | //*[@role='checkbox' and contains(.,'5 stars')]"
    );

    private final By reviewScoreSection = By.xpath("//*[contains(.,'Review score')]");
    private final By firstReviewScoreOption = By.xpath(
            "(//*[contains(.,'Review score')]/ancestor::*[self::div or self::section][1]//*[self::label or self::div][.//input or @role='checkbox'])[1]"
    );

    public FiltersComponent(WebDriver driver) {
        super(driver);
    }

    public void applyFourStarFilter() {
        applyStarFilter(fourStarFilter, "4 stars");
    }

    public void applyFiveStarFilter() {
        applyStarFilter(fiveStarFilter, "5 stars");
    }

    public void applyReviewScoreFilter() {
        closeTransientOverlays();

        if (!isDisplayed(reviewScoreSection, 5)) {
            scrollDown(1800);
            hardWait(1200);
        }

        if (isDisplayed(reviewScoreSection, 5)) {
            scrollIntoView(reviewScoreSection);
        }

        int resultsBeforeFilter = getResultsCount();

        if (!clickIfPresent(firstReviewScoreOption, 5)) {
            if (!jsClickIfPresent(firstReviewScoreOption, 5)) {
                throw new RuntimeException("Could not click review score filter.");
            }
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

        System.out.println("Results before review score filter: " + resultsBeforeFilter);
        System.out.println("Results after review score filter: " + getResultsCount());
    }

    private void applyStarFilter(By starFilterLocator, String filterName) {
        closeTransientOverlays();

        if (!isDisplayed(starFilterLocator, 5)) {
            scrollDown(1800);
            hardWait(1200);
        }

        if (isDisplayed(starFilterLocator, 5)) {
            scrollIntoView(starFilterLocator);
        }

        int resultsBeforeFilter = getResultsCount();

        if (!clickIfPresent(starFilterLocator, 5)) {
            if (!jsClickIfPresent(starFilterLocator, 5)) {
                throw new RuntimeException("Could not click star rating filter: " + filterName);
            }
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

        System.out.println("Results before star filter: " + resultsBeforeFilter);
        System.out.println("Results after star filter: " + getResultsCount());
    }

    private int getResultsCount() {
        return driver.findElements(propertyCard).size();
    }

    private void closeTransientOverlays() {
        clickIfPresent(cookieAcceptButton, 2);
        clickIfPresent(signInPopupCloseButton, 2);
    }
}