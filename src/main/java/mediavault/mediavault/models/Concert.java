package mediavault.mediavault.models;

import java.time.LocalDate;

public class Concert extends Event {

    public Concert(int id, int userId, String artist,
                   String venue, String city, LocalDate eventDate) {

        super(id, userId, artist, venue, city, eventDate);
    }
}