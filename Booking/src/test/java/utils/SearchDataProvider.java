package utils;

import models.SearchData;
import org.testng.annotations.DataProvider;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class SearchDataProvider {

    @DataProvider(name = "destinationOnlyData")
    public static Object[][] destinationOnlyData() {
        return new Object[][]{
                {"Warsaw"},
                {"Berlin"},
                {"Prague"}
        };
    }

    @DataProvider(name = "searchDataSet")
    public static Object[][] searchDataSet() {
        return new Object[][]{
                {createSearchData("Warsaw", 14, 17)},
                {createSearchData("Berlin", 18, 21)},
                {createSearchData("Prague", 22, 25)}
        };
    }

    private static SearchData createSearchData(String destination, int checkInOffset, int checkOutOffset) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        LocalDate checkIn = LocalDate.now().plusDays(checkInOffset);
        LocalDate checkOut = LocalDate.now().plusDays(checkOutOffset);

        return new SearchData(
                destination,
                checkIn.format(formatter),
                checkOut.format(formatter),
                2,
                1
        );
    }
}