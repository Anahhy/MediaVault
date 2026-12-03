package mediavault.mediavault.models;

import java.time.LocalDate;

/**
 * An event in a user's calendar, such as a concert. Holds the artist, venue,
 * city and date. Each event belongs to one user.
 */
public class Event {

    private int id;
    private int userId;
    private String artist;
    private String venue;
    private String city;
    private LocalDate eventDate;

    /**
     * Creates an event.
     *
     * @param id        the id of the event
     * @param userId    the id of the user who owns the event
     * @param artist    the artist or act
     * @param venue     the venue
     * @param city      the city
     * @param eventDate the date of the event
     */
    public Event(int id, int userId, String artist,
                 String venue, String city, LocalDate eventDate) {

        this.id = id;
        this.userId = userId;
        this.artist = artist;
        this.venue = venue;
        this.city = city;
        this.eventDate = eventDate;
    }

    /**
     * Returns the id of the event.
     *
     * @return the id of the event
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the id of the user who owns the event.
     *
     * @return the id of the user who owns the event
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the artist or act.
     *
     * @return the artist or act
     */
    public String getArtist() {
        return artist;
    }

    /**
     * Returns the venue.
     *
     * @return the venue
     */
    public String getVenue() {
        return venue;
    }

    /**
     * Returns the city.
     *
     * @return the city
     */
    public String getCity() {
        return city;
    }

    /**
     * Returns the date of the event.
     *
     * @return the date of the event
     */
    public LocalDate getEventDate() {
        return eventDate;
    }

    /**
     * Sets the artist or act.
     *
     * @param artist the new value
     */
    public void setArtist(String artist) {
        this.artist = artist;
    }

    /**
     * Sets the venue.
     *
     * @param venue the new value
     */
    public void setVenue(String venue) {
        this.venue = venue;
    }

    /**
     * Sets the city.
     *
     * @param city the new value
     */
    public void setCity(String city) {
        this.city = city;
    }

    /**
     * Sets the date of the event.
     *
     * @param eventDate the new value
     */
    public void setEventDate(LocalDate eventDate) {
        this.eventDate = eventDate;
    }
}