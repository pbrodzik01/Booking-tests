package pages;

import components.CalendarComponent;
import components.SearchBoxComponent;
import models.SearchData;
import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;

public class HomePage extends BasePage {

    private final String url = "https://www.booking.com/";

    private final By cookieAcceptButton = By.id("onetrust-accept-btn-handler");
    private final By cookieAcceptButtonFallback = By.xpath("//button[contains(.,'Accept') or contains(.,'I agree')]");

    private final By signInPopupCloseButton = By.xpath("//button[@aria-label='Dismiss sign-in info.']");
    private final By signInPopupCloseButtonFallback = By.xpath("//button[contains(@aria-label,'Close') or contains(@aria-label,'Dismiss')]");

    private final By destinationInput = By.name("ss");
    private final By destinationInputFallback = By.cssSelector("input[name='ss']");

    public HomePage(WebDriver driver) {
        super(driver);
    }

    public HomePage open() {
        driver.get(url);
        acceptCookiesIfPresent();
        closeSignInPopupIfPresent();
        waitUntilLoaded();
        return this;
    }

    public void waitUntilLoaded() {
        if (isDisplayed(destinationInput, 8)) {
            waitForVisibility(destinationInput);
        } else {
            waitForVisibility(destinationInputFallback);
        }
    }

    public HomePage acceptCookiesIfPresent() {
        if (!clickIfPresent(cookieAcceptButton, 3)) {
            clickIfPresent(cookieAcceptButtonFallback, 3);
        }
        return this;
    }

    public HomePage closeSignInPopupIfPresent() {
        if (!clickIfPresent(signInPopupCloseButton, 2)) {
            clickIfPresent(signInPopupCloseButtonFallback, 2);
        }
        return this;
    }

    public SearchResultsPage searchWithDestinationOnly(String destination) {
        acceptCookiesIfPresent();
        closeSignInPopupIfPresent();

        SearchBoxComponent searchBox = new SearchBoxComponent(driver);
        searchBox.enterDestination(destination);
        searchBox.chooseFirstSuggestion(destination);
        searchBox.submitSearch();

        SearchResultsPage searchResultsPage = new SearchResultsPage(driver);
        searchResultsPage.waitUntilLoaded();

        System.out.println("Current URL after destination-only search: " + driver.getCurrentUrl());

        return searchResultsPage;
    }

    public SearchResultsPage search(SearchData data) {
        acceptCookiesIfPresent();
        closeSignInPopupIfPresent();

        SearchBoxComponent searchBox = new SearchBoxComponent(driver);
        CalendarComponent calendar = new CalendarComponent(driver);

        searchBox.enterDestination(data.getDestination());
        searchBox.chooseFirstSuggestion(data.getDestination());

        calendar.openDatePicker();
        calendar.selectDate(data.getCheckInDate());
        calendar.selectDate(data.getCheckOutDate());
        calendar.closeCalendarIfOpen();

        if (!calendar.areDatesSelected()) {
            throw new RuntimeException("Dates were not selected correctly before clicking Search.");
        }

        System.out.println("Clicking search button...");
        searchBox.submitSearch();

        SearchResultsPage searchResultsPage = new SearchResultsPage(driver);
        searchResultsPage.waitUntilLoaded();

        System.out.println("Current URL after search: " + driver.getCurrentUrl());

        return searchResultsPage;
    }
}