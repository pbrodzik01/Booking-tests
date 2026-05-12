package tests;

import base.BaseTest;
import models.SearchData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.PropertyDetailsPage;
import pages.SearchResultsPage;
import utils.RetryAnalyzer;
import utils.TestDataFactory;

public class FilterAndSortTests extends BaseTest {

    private HomePage homePage;
    private SearchData searchData;

    @BeforeMethod(alwaysRun = true)
    public void openHomePage() {
        homePage = new HomePage(driver).open();
        searchData = TestDataFactory.createDefaultSearchData();
    }

    @Test(groups = {"regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_filter_by_price() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        int resultsBeforeFilter = searchResultsPage.getResultsCount();
        searchResultsPage.applyFirstAvailablePriceFilter().scrollResults(1);
        int resultsAfterFilter = searchResultsPage.getResultsCount();

        Assert.assertTrue(resultsBeforeFilter > 0, "Results before filter should exist.");
        Assert.assertTrue(resultsAfterFilter > 0, "Results after applying price filter should still exist.");
    }

    @Test(groups = {"regression"})
    public void test_sort_results() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        searchResultsPage.sortByLowestPrice();

        Assert.assertTrue(
                searchResultsPage.getResultsCount() > 0,
                "Results should still be visible after sorting."
        );
    }

    @Test(groups = {"regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_filter_by_star_rating() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        int resultsBeforeFilter = searchResultsPage.getResultsCount();
        searchResultsPage.applyFourStarFilter().scrollResults(1);
        int resultsAfterFilter = searchResultsPage.getResultsCount();

        Assert.assertTrue(resultsBeforeFilter > 0, "Results before star filter should exist.");
        Assert.assertTrue(resultsAfterFilter > 0, "Results after star filter should still exist.");
    }

    @Test(groups = {"regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_apply_review_score_filter() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        int resultsBeforeFilter = searchResultsPage.getResultsCount();
        searchResultsPage.applyReviewScoreFilter().scrollResults(1);
        int resultsAfterFilter = searchResultsPage.getResultsCount();

        Assert.assertTrue(resultsBeforeFilter > 0, "Results before review score filter should exist.");
        Assert.assertTrue(resultsAfterFilter > 0, "Results after review score filter should still exist.");
    }

    @Test(groups = {"smoke", "regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_open_property_details() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        String firstTitleFromResults = searchResultsPage.getFirstResultTitle();
        PropertyDetailsPage propertyDetailsPage = searchResultsPage.openFirstPropertyDetails();

        Assert.assertTrue(propertyDetailsPage.isAt(), "Property details page should be opened.");
        Assert.assertFalse(propertyDetailsPage.getPropertyTitle().isEmpty(), "Property title should not be empty.");
        Assert.assertTrue(driver.getCurrentUrl().contains("booking.com"), "Details page URL should contain booking.com.");

        System.out.println("Title from results page: " + firstTitleFromResults);
        System.out.println("Title from details page: " + propertyDetailsPage.getPropertyTitle());
        System.out.println("Details page URL: " + driver.getCurrentUrl());
    }

    @Test(groups = {"smoke", "regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_map_button_is_visible() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should be opened.");
        Assert.assertTrue(searchResultsPage.isMapButtonVisible(), "Map button should be visible on results page.");
    }

    @Test(groups = {"smoke", "regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_search_box_is_visible_on_results_page() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should be opened.");
        Assert.assertTrue(searchResultsPage.isSearchBoxVisible(), "Search box should be visible on results page.");
    }

    @Test(groups = {"regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_change_destination_on_results_page() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        searchResultsPage.changeDestination("Berlin");

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should still be opened after destination change.");
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Results should exist after changing destination.");
        Assert.assertTrue(
                searchResultsPage.getCurrentDestinationValue().toLowerCase().contains("berlin"),
                "Search box should contain the changed destination."
        );
    }

    @Test(groups = {"smoke", "regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_results_have_titles_and_locations() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should be opened.");
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Results should not be empty.");
        Assert.assertTrue(searchResultsPage.visibleCardsHaveTitles(), "Visible cards should contain titles.");
        Assert.assertTrue(searchResultsPage.visibleCardsHaveLocations(), "Visible cards should contain locations.");
    }

    @Test(groups = {"regression"}, retryAnalyzer = RetryAnalyzer.class)
    public void test_load_more_results_after_scroll() {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        int resultsBeforeScroll = searchResultsPage.getResultsCount();
        int resultsAfterScroll = searchResultsPage.getResultsCountAfterScrolling(3);

        Assert.assertTrue(resultsBeforeScroll > 0, "Results before scrolling should exist.");
        Assert.assertTrue(resultsAfterScroll >= resultsBeforeScroll, "Results count should not decrease after scrolling.");
        Assert.assertTrue(searchResultsPage.visibleCardsHaveTitles(), "Results should still contain visible titles after scrolling.");
    }
}