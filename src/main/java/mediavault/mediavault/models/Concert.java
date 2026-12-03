package mediavault.mediavault.models;

import java.time.LocalDate;

/**
 * A concert. This is an Event with no extra fields of its own.
 */
public class Concert extends Event {

    /**
     * Creates a concert.
     *
     * @param id        the id of the concert
     * @param userId    the id of the user who owns the concert
     * @param artist    the artist or act
     * @param venue     the venue
     * @param city      the city
     * @param eventDate the date of the concert
     */
    public Concert(int id, int userId, String artist,
                   String venue, String city, LocalDate eventDate) {

        super(id, userId, artist, venue, city, eventDate);
    }
}