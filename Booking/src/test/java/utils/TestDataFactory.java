package utils;

import models.SearchData;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static SearchData createDefaultSearchData() {
        LocalDate checkIn = LocalDate.now().plusDays(14);
        LocalDate checkOut = LocalDate.now().plusDays(17);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        return new SearchData(
                "Warsaw",
                checkIn.format(formatter),
                checkOut.format(formatter),
                2,
                1
        );
    }
}