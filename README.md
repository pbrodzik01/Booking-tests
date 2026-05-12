## Booking.com Selenium Mini Framework

A UI test automation mini-framework built with Java, Selenium WebDriver, TestNG, and Maven for testing selected hotel search scenarios on Booking.com.

## Project Goal

The goal of this project is to demonstrate practical test automation techniques on a dynamic public website.  
The framework focuses on handling real-world UI challenges such as:
- dynamic search suggestions
- calendar interaction
- overlays and popups
- filters and sorting
- scrolling and lazy-loaded results
- opening property details in a new tab
- reusable page objects and components

## Tech Stack

- Java 17
- Selenium WebDriver
- TestNG
- Maven
- WebDriverManager

## Framework Features

The project includes:
- Page Object Model
- reusable component-based architecture
- DataProvider for data-driven tests
- smoke and regression test groups
- retry logic
- configurable browser, headless mode, and timeouts
- automatic screenshots on failure
- `config.properties` support
- `TestListener` for basic test reporting in console

## Project Structure
```text
src/test/java
├── base
│   └── BaseTest.java
├── components
│   ├── CalendarComponent.java
│   ├── FiltersComponent.java
│   ├── SearchBoxComponent.java
│   └── SortComponent.java
├── models
│   └── SearchData.java
├── pages
│   ├── BasePage.java
│   ├── HomePage.java
│   ├── PropertyDetailsPage.java
│   └── SearchResultsPage.java
├── tests
│   ├── FilterAndSortTests.java
│   └── SearchTests.java
└── utils
    ├── ConfigReader.java
    ├── DriverFactory.java
    ├── RetryAnalyzer.java
    ├── ScreenshotUtils.java
    ├── SearchDataProvider.java
    ├── TestDataFactory.java
    └── TestListener.java

src/test/resources
├── config.properties
└── testng.xml
```

## Test Coverage

The framework currently includes scenarios such as:

## Search scenarios
- `test_search_with_destination_only`
- `test_search_with_dates`
- `test_validate_results_list`

## Filters and results scenarios
- `test_filter_by_price`
- `test_sort_results`
- `test_filter_by_star_rating`
- `test_apply_review_score_filter`
- `test_map_button_is_visible`
- `test_search_box_is_visible_on_results_page`
- `test_change_destination_on_results_page`
- `test_results_have_titles_and_locations`
- `test_load_more_results_after_scroll`

## Property details scenario
- `test_open_property_details`

## Architecture Overview

The framework uses a combination of Page Objects and Components.

## Pages

Pages represent high-level application screens:
- `HomePage`
- `SearchResultsPage`
- `PropertyDetailsPage`

## Components

Components represent reusable UI sections that can be used across pages:
- `SearchBoxComponent`
- `CalendarComponent`
- `FiltersComponent`
- `SortComponent`
This approach keeps the page classes cleaner and makes the project easier to scale.

## Configuration

Project settings are stored in:
```text
src/test/resources/config.properties
```
Example configuration:
```properties
base.url=https://www.booking.com/
browser=chrome
headless=false
explicit.wait=12
page.load.timeout=40
screenshot.path=target/screenshots
```
## Running Tests

Run all tests:
```bash
mvn clean test
```
Run tests in headless mode:
```bash
mvn clean test -Dheadless=true
```
Run tests in Edge:
```bash
mvn clean test -Dbrowser=edge
```
Run tests in Edge headless mode:
```bash
mvn clean test -Dbrowser=edge -Dheadless=true
```
## Screenshots on Failure

When a test fails, a screenshot is automatically saved to:
```text
target/screenshots
```
## Notes About Booking.com

This project uses a live public website, so some UI elements may change over time.  
Because of that, occasional locator updates may be required.
The framework was designed to be resilient against common dynamic UI issues, but Booking.com may still introduce layout, selector, 
or anti-bot related changes that affect test stability.

## Why This Project Is Valuable

This project is useful as a portfolio piece because it demonstrates:
- automation of a dynamic real-world website
- handling unstable UI behavior
- reusable framework design
- practical Selenium skills beyond simple demo applications
- a clean test structure suitable for further extension

## Possible Future Improvements

- Planned or possible next steps:
- GitHub Actions CI pipeline
- richer HTML reports
- smoke/regression execution profiles
- parallel execution
- cross-browser improvements
- more filters and detail page validations
- 
## Author
Patrycja Brodzik
