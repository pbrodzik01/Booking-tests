package components;

import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import pages.BasePage;

import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;

public class CalendarComponent extends BasePage {

    private final By dateFieldPrimary = By.cssSelector("[data-testid='searchbox-dates-container']");
    private final By dateFieldCheckInButton = By.xpath("//button[contains(.,'Check-in date')]");
    private final By dateFieldCheckOutButton = By.xpath("//button[contains(.,'Check-out date')]");
    private final By dateFieldFallback = By.xpath("//*[contains(.,'Check-in') or contains(.,'Check-out')]");

    private final By datesContainer = By.cssSelector("[data-testid='searchbox-dates-container']");
    private final By datesContainerFallback = By.xpath("//*[contains(.,'Check-in') or contains(.,'Check-out')]");

    private final By nextMonthButton = By.xpath("//button[@aria-label='Next month']");
    private final By pageBody = By.tagName("body");

    public CalendarComponent(WebDriver driver) {
        super(driver);
    }

    public void openDatePicker() {
        System.out.println("Opening date picker...");

        boolean opened = false;

        if (!opened) opened = clickIfPresent(dateFieldPrimary, 2);
        if (!opened) opened = clickIfPresent(dateFieldCheckInButton, 2);
        if (!opened) opened = clickIfPresent(dateFieldCheckOutButton, 2);
        if (!opened) opened = clickIfPresent(dateFieldFallback, 2);

        if (!opened) opened = jsClickIfPresent(dateFieldPrimary, 2);
        if (!opened) opened = jsClickIfPresent(dateFieldCheckInButton, 2);
        if (!opened) opened = jsClickIfPresent(dateFieldCheckOutButton, 2);
        if (!opened) opened = jsClickIfPresent(dateFieldFallback, 2);

        if (!opened) {
            throw new RuntimeException("Could not click any date picker trigger.");
        }

        hardWait(1000);
    }

    public void selectDate(String date) {
        System.out.println("Selecting date: " + date);

        LocalDate targetDate = LocalDate.parse(date);

        for (int attempt = 0; attempt < 12; attempt++) {
            reopenDatePickerIfNeeded();

            if (clickDateByDataDate(date)) {
                System.out.println("Clicked date by data-date: " + date);
                hardWait(800);
                return;
            }

            if (clickDateByAriaLabel(targetDate)) {
                System.out.println("Clicked date by aria-label: " + date);
                hardWait(800);
                return;
            }

            System.out.println("Date not visible yet, clicking next month...");
            boolean nextClicked = clickIfPresent(nextMonthButton, 2);
            if (!nextClicked) {
                nextClicked = jsClickIfPresent(nextMonthButton, 2);
            }

            if (!nextClicked) {
                reopenDatePickerIfNeeded();
                nextClicked = clickIfPresent(nextMonthButton, 2);
                if (!nextClicked) {
                    nextClicked = jsClickIfPresent(nextMonthButton, 2);
                }
            }

            if (!nextClicked) {
                break;
            }

            hardWait(900);
        }

        throw new RuntimeException("Could not select date: " + date);
    }

    private void reopenDatePickerIfNeeded() {
        if (driver.findElements(By.cssSelector("[data-date]")).isEmpty()) {
            openDatePicker();
            return;
        }

        boolean anyVisible = false;
        List<WebElement> elements = driver.findElements(By.cssSelector("[data-date]"));

        for (WebElement element : elements) {
            try {
                if (element.isDisplayed()) {
                    anyVisible = true;
                    break;
                }
            } catch (Exception ignored) {
            }
        }

        if (!anyVisible) {
            openDatePicker();
        }
    }

    private boolean clickDateByDataDate(String date) {
        By dateLocator = By.cssSelector("[data-date='" + date + "']");
        List<WebElement> elements = driver.findElements(dateLocator);

        for (WebElement element : elements) {
            try {
                if (element.isDisplayed() && element.isEnabled()) {
                    scrollToElement(element);

                    try {
                        element.click();
                    } catch (Exception e) {
                        jsClickElement(element);
                    }

                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        return false;
    }

    private boolean clickDateByAriaLabel(LocalDate targetDate) {
        String monthLong = targetDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
        String monthShort = targetDate.getMonth().getDisplayName(TextStyle.SHORT, Locale.ENGLISH);
        String day = String.valueOf(targetDate.getDayOfMonth());
        String year = String.valueOf(targetDate.getYear());

        By ariaLocator = By.xpath(
                "//*[" +
                        "(@aria-label and contains(@aria-label,'" + monthLong + "') and contains(@aria-label,'" + day + "') and contains(@aria-label,'" + year + "'))" +
                        " or " +
                        "(@aria-label and contains(@aria-label,'" + monthShort + "') and contains(@aria-label,'" + day + "') and contains(@aria-label,'" + year + "'))" +
                        "]"
        );

        List<WebElement> elements = driver.findElements(ariaLocator);

        for (WebElement element : elements) {
            try {
                if (element.isDisplayed() && element.isEnabled()) {
                    scrollToElement(element);

                    try {
                        element.click();
                    } catch (Exception e) {
                        jsClickElement(element);
                    }

                    return true;
                }
            } catch (Exception ignored) {
            }
        }

        return false;
    }

    private void scrollToElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript(
                "arguments[0].scrollIntoView({block:'center'});",
                element
        );
        hardWait(200);
    }

    private void jsClickElement(WebElement element) {
        ((JavascriptExecutor) driver).executeScript("arguments[0].click();", element);
    }

    public boolean areDatesSelected() {
        String text;

        if (isDisplayed(datesContainer, 3)) {
            text = getText(datesContainer);
        } else {
            text = getText(datesContainerFallback);
        }

        System.out.println("Date field text: " + text);

        return !text.toLowerCase().contains("check-in")
                && !text.toLowerCase().contains("check-out")
                && !text.trim().isEmpty();
    }

    public void closeCalendarIfOpen() {
        try {
            driver.findElement(pageBody).sendKeys(Keys.ESCAPE);
            hardWait(700);
        } catch (Exception ignored) {
        }
    }
}