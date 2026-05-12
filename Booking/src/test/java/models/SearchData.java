package models;

public class SearchData {

    private final String destination;
    private final String checkInDate;
    private final String checkOutDate;
    private final int adults;
    private final int rooms;

    public SearchData(String destination, String checkInDate, String checkOutDate, int adults, int rooms) {
        this.destination = destination;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.adults = adults;
        this.rooms = rooms;
    }

    public String getDestination() {
        return destination;
    }

    public String getCheckInDate() {
        return checkInDate;
    }

    public String getCheckOutDate() {
        return checkOutDate;
    }

    public int getAdults() {
        return adults;
    }

    public int getRooms() {
        return rooms;
    }
}