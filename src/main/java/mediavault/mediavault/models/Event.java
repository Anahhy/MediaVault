package mediavault.mediavault.models;

import java.time.LocalDate;

public class Event {

    private int id;
    private int userId;
    private String artist;
    private String venue;
    private String city;
    private LocalDate eventDate;

    public Event(int id, int userId, String artist,
                 String venue, String city, LocalDate eventDate) {

        this.id = id;
        this.userId = userId;
        this.artist = artist;
        this.venue = venue;
        this.city = city;
        this.eventDate = eventDate;
    }

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getArtist() {
        return artist;
    }

    public String getVenue() {
        return venue;
    }

    public String getCity() {
        return city;
    }

    public LocalDate getEventDate() {
        return eventDate;
    }

    public void setArtist(String artist) {
        this.artist = artist;
    }

    public void setVenue(String venue) {
        this.venue = venue;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }
}
