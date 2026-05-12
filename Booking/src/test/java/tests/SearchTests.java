package tests;

import base.BaseTest;
import models.SearchData;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.HomePage;
import pages.SearchResultsPage;
import utils.SearchDataProvider;
import utils.TestDataFactory;

public class SearchTests extends BaseTest {

    private HomePage homePage;
    private SearchData defaultSearchData;

    @BeforeMethod(alwaysRun = true)
    public void openHomePage() {
        homePage = new HomePage(driver).open();
        defaultSearchData = TestDataFactory.createDefaultSearchData();
    }

    @Test(
            dataProvider = "destinationOnlyData",
            dataProviderClass = SearchDataProvider.class,
            groups = {"smoke", "regression"}
    )
    public void test_search_with_destination_only(String destination) {
        SearchResultsPage searchResultsPage = homePage.searchWithDestinationOnly(destination);

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Results count: " + searchResultsPage.getResultsCount());

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should be opened.");
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Search results should not be empty.");
    }

    @Test(
            dataProvider = "searchDataSet",
            dataProviderClass = SearchDataProvider.class,
            groups = {"smoke", "regression"}
    )
    public void test_search_with_dates(SearchData searchData) {
        SearchResultsPage searchResultsPage = homePage.search(searchData);

        System.out.println("Current URL: " + driver.getCurrentUrl());
        System.out.println("Results count: " + searchResultsPage.getResultsCount());

        Assert.assertTrue(searchResultsPage.isAt(), "Search results page should be opened.");
        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Results should not be empty.");
    }

    @Test(groups = {"regression"})
    public void test_validate_results_list() {
        SearchResultsPage searchResultsPage = homePage.search(defaultSearchData);
        searchResultsPage.scrollResults(2);

        Assert.assertTrue(searchResultsPage.getResultsCount() > 0, "Results list should not be empty.");
        Assert.assertTrue(searchResultsPage.visibleCardsHaveTitles(), "Visible property cards should contain titles.");
        Assert.assertFalse(searchResultsPage.getFirstResultTitle().isEmpty(), "First result title should not be empty.");
    }
}