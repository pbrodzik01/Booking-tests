package components;

import org.openqa.selenium.By;
import org.openqa.selenium.WebDriver;
import pages.BasePage;

public class SearchBoxComponent extends BasePage {

    private final By destinationInput = By.name("ss");
    private final By destinationInputFallback = By.cssSelector("input[name='ss']");
    private final By firstSuggestion = By.cssSelector("[data-testid='autocomplete-result']");
    private final By firstSuggestionFallback = By.xpath("(//*[@role='listbox']//*[self::li or self::div])[1]");
    private final By searchButton = By.cssSelector("button[type='submit']");

    public SearchBoxComponent(WebDriver driver) {
        super(driver);
    }

    public void enterDestination(String destination) {
        System.out.println("Entering destination: " + destination);

        if (isDisplayed(destinationInput, 5)) {
            clearAndType(destinationInput, destination);
        } else {
            clearAndType(destinationInputFallback, destination);
        }

        hardWait(1500);
    }

    public void chooseFirstSuggestion(String destination) {
        boolean suggestionClicked = clickIfPresent(firstSuggestion, 4);
        if (!suggestionClicked) {
            suggestionClicked = clickIfPresent(firstSuggestionFallback, 4);
        }

        if (!suggestionClicked) {
            throw new RuntimeException("Could not select destination suggestion for: " + destination);
        }

        hardWait(700);
    }

    public void submitSearch() {
        click(searchButton);
    }

    public String getDestinationValue() {
        if (isDisplayed(destinationInput, 3)) {
            return getValue(destinationInput);
        }
        return getValue(destinationInputFallback);
    }
}