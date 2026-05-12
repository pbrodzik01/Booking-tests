package pages;

import components.FiltersComponent;
import components.SearchBoxComponent;
import components.SortComponent;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.StaleElementReferenceException;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;

import java.util.List;
import java.util.Set;

public class SearchResultsPage extends BasePage {

    private final By cookieAcceptButton = By.id("onetrust-accept-btn-handler");
    private final By signInPopupCloseButton = By.xpath("//button[@aria-label='Dismiss sign-in info.']");

    private final By propertyCard = By.cssSelector("[data-testid='property-card']");
    private final By propertyTitle = By.cssSelector("[data-testid='title']");
    private final By propertyLocation = By.cssSelector("[data-testid='address']");
    private final By propertyLocationFallback = By.xpath(".//*[contains(@data-testid,'address') or contains(@class,'address')]");

    private final By resultsHeader = By.tagName("h1");

    private final By firstPropertyLink = By.xpath("(//*[@data-testid='property-card']//a[.//*[@data-testid='title']])[1]");
    private final By mapButton = By.xpath("//*[contains(.,'Show on map') or contains(.,'Map')]");
    private final By searchBoxOnResults = By.name("ss");
    private final By searchButtonOnResults = By.cssSelector("button[type='submit']");

    private final By priceFilterSection = By.xpath(
            "//*[contains(.,'Your budget') or contains(.,'Price per night') or contains(.,'Price')]"
    );

    public SearchResultsPage(WebDriver driver) {
        super(driver);
    }

    public void waitUntilLoaded() {
        waitForUrlContains("searchresults");
        closeTransientOverlays();
        waitForNumberOfElementsMoreThan(propertyCard, 0);
    }

    public boolean isAt() {
        return driver.getCurrentUrl().contains("searchresults")
                && driver.findElements(propertyCard).size() > 0;
    }

    public SearchResultsPage closeTransientOverlays() {
        clickIfPresent(cookieAcceptButton, 2);
        clickIfPresent(signInPopupCloseButton, 2);
        return this;
    }

    public int getResultsCount() {
        return driver.findElements(propertyCard).size();
    }

    public String getResultsHeaderText() {
        return getText(resultsHeader);
    }

    public boolean resultsHeaderContains(String text) {
        return getResultsHeaderText().toLowerCase().contains(text.toLowerCase());
    }

    public String getFirstResultTitle() {
        List<WebElement> cards = driver.findElements(propertyCard);

        for (WebElement card : cards) {
            try {
                List<WebElement> titles = card.findElements(propertyTitle);
                if (!titles.isEmpty()) {
                    String titleText = titles.get(0).getText().trim();
                    if (!titleText.isEmpty()) {
                        return titleText;
                    }
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }

        return "";
    }

    public boolean visibleCardsHaveTitles() {
        List<WebElement> cards = driver.findElements(propertyCard);

        if (cards.isEmpty()) {
            return false;
        }

        int checkedCards = 0;

        for (WebElement card : cards) {
            try {
                List<WebElement> titles = card.findElements(propertyTitle);
                if (!titles.isEmpty() && !titles.get(0).getText().trim().isEmpty()) {
                    checkedCards++;
                }

                if (checkedCards >= 5) {
                    break;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }

        return checkedCards > 0;
    }

    public boolean visibleCardsHaveLocations() {
        List<WebElement> cards = driver.findElements(propertyCard);

        if (cards.isEmpty()) {
            return false;
        }

        int checkedCards = 0;

        for (WebElement card : cards) {
            try {
                List<WebElement> locations = card.findElements(propertyLocation);

                if (locations.isEmpty()) {
                    locations = card.findElements(propertyLocationFallback);
                }

                if (!locations.isEmpty() && !locations.get(0).getText().trim().isEmpty()) {
                    checkedCards++;
                }

                if (checkedCards >= 5) {
                    break;
                }
            } catch (StaleElementReferenceException ignored) {
            }
        }

        return checkedCards > 0;
    }

    public SearchResultsPage scrollResults(int times) {
        for (int i = 0; i < times; i++) {
            scrollDown(1800);
            hardWait(1200);
        }
        return this;
    }

    public SearchResultsPage applyFirstAvailablePriceFilter() {
        closeTransientOverlays();

        if (!isDisplayed(priceFilterSection, 5)) {
            scrollResults(1);
        }

        if (isDisplayed(priceFilterSection, 5)) {
            scrollIntoView(priceFilterSection);
            hardWait(1000);
        }

        int resultsBeforeFilter = getResultsCount();

        boolean clicked = clickFirstAvailablePriceFilterOption();

        if (!clicked) {
            throw new RuntimeException("Could not click first available price filter.");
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

        System.out.println("Results before price filter: " + resultsBeforeFilter);
        System.out.println("Results after price filter: " + getResultsCount());

        return this;
    }

    private boolean clickFirstAvailablePriceFilterOption() {
        By sectionLocator = By.xpath(
                "(//*[contains(.,'Your budget') or contains(.,'Price per night') or contains(.,'Price')]" +
                        "/ancestor::*[self::div or self::section][1])[1]"
        );

        List<WebElement> sections = driver.findElements(sectionLocator);

        if (sections.isEmpty()) {
            return false;
        }

        WebElement section = sections.get(0);

        List<By> candidateLocators = List.of(
                By.xpath(".//label[.//input[@type='checkbox']]"),
                By.xpath(".//*[@role='checkbox']"),
                By.xpath(".//button"),
                By.xpath(".//*[self::div or self::span][contains(.,'$') or contains(.,'US$') or contains(.,'PLN') or contains(.,'€')]")
        );

        for (By locator : candidateLocators) {
            List<WebElement> candidates = section.findElements(locator);

            for (WebElement candidate : candidates) {
                try {
                    if (!candidate.isDisplayed() || !candidate.isEnabled()) {
                        continue;
                    }

                    String text = candidate.getText().trim();
                    if (text.isEmpty()) {
                        continue;
                    }

                    ((JavascriptExecutor) driver).executeScript(
                            "arguments[0].scrollIntoView({block:'center'});",
                            candidate
                    );
                    hardWait(300);

                    try {
                        candidate.click();
                    } catch (Exception e) {
                        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", candidate);
                    }

                    System.out.println("Clicked price filter option: " + text);
                    return true;

                } catch (Exception ignored) {
                }
            }
        }

        return false;
    }

    public SearchResultsPage sortByLowestPrice() {
        new SortComponent(driver).sortByLowestPrice();
        return this;
    }

    public boolean isMapButtonVisible() {
        return isDisplayed(mapButton, 5);
    }

    public boolean isSearchBoxVisible() {
        return isDisplayed(searchBoxOnResults, 5);
    }

    public String getCurrentDestinationValue() {
        return getValue(searchBoxOnResults);
    }

    public SearchResultsPage changeDestination(String newDestination) {
        closeTransientOverlays();

        SearchBoxComponent searchBox = new SearchBoxComponent(driver);

        String oldUrl = driver.getCurrentUrl();
        String oldFirstTitle = getFirstResultTitle();

        searchBox.enterDestination(newDestination);
        searchBox.chooseFirstSuggestion(newDestination);
        click(searchButtonOnResults);

        hardWait(3000);
        closeTransientOverlays();

        wait.until(driver -> {
            try {
                return getResultsCount() > 0
                        && searchBox.getDestinationValue().toLowerCase().contains(newDestination.toLowerCase())
                        && (!driver.getCurrentUrl().equals(oldUrl) || !getFirstResultTitle().equals(oldFirstTitle));
            } catch (Exception e) {
                return false;
            }
        });

        System.out.println("Destination changed to: " + searchBox.getDestinationValue());
        System.out.println("Current URL after destination change: " + driver.getCurrentUrl());

        return this;
    }

    public SearchResultsPage applyFourStarFilter() {
        new FiltersComponent(driver).applyFourStarFilter();
        return this;
    }

    public SearchResultsPage applyFiveStarFilter() {
        new FiltersComponent(driver).applyFiveStarFilter();
        return this;
    }

    public SearchResultsPage applyReviewScoreFilter() {
        new FiltersComponent(driver).applyReviewScoreFilter();
        return this;
    }

    public int getResultsCountAfterScrolling(int scrollTimes) {
        int initialCount = getResultsCount();
        scrollResults(scrollTimes);
        hardWait(2000);
        int afterScrollCount = getResultsCount();

        System.out.println("Results before scrolling: " + initialCount);
        System.out.println("Results after scrolling: " + afterScrollCount);

        return afterScrollCount;
    }

    public PropertyDetailsPage openFirstPropertyDetails() {
        closeTransientOverlays();

        String originalWindow = driver.getWindowHandle();
        Set<String> existingWindows = driver.getWindowHandles();

        if (!clickIfPresent(firstPropertyLink, 5)) {
            if (!jsClickIfPresent(firstPropertyLink, 5)) {
                throw new RuntimeException("Could not click first property link.");
            }
        }

        wait.until(driver -> driver.getWindowHandles().size() > existingWindows.size());

        for (String windowHandle : driver.getWindowHandles()) {
            if (!windowHandle.equals(originalWindow)) {
                driver.switchTo().window(windowHandle);
                break;
            }
        }

        PropertyDetailsPage propertyDetailsPage = new PropertyDetailsPage(driver);
        propertyDetailsPage.waitUntilLoaded();
        return propertyDetailsPage;
    }

    public boolean urlContainsDates(String checkInDate, String checkOutDate) {
        String currentUrl = driver.getCurrentUrl();
        return currentUrl.contains("checkin=" + checkInDate)
                && currentUrl.contains("checkout=" + checkOutDate);
    }
}