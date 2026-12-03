package mediavault.mediavault.models;

import java.time.LocalDate;

/**
 * A media item in a user's library, such as a movie, book, game or album.
 * Holds the title, type, genre, platform, status, release year and notes.
 * Each item belongs to one user.
 */
public class Media {

    private int id;
    private int userId;
    private String title;
    private String type;
    private String genre;
    private String platform;
    private String status;
    private Integer releaseYear;
    private String notes;
    private LocalDate dateAdded;

    /**
     * Creates a media item. The date added is set to today's date.
     *
     * @param id          the id of the item
     * @param userId      the id of the user who owns the item
     * @param title       the title
     * @param type        the media type, for example Movies or Music
     * @param genre       the genre
     * @param platform    the platform it is on, for example Spotify
     * @param status      the status, for example Completed
     * @param releaseYear the release year, or null if not given
     * @param notes       the user's notes
     */
    public Media(int id, int userId, String title, String type,
                 String genre, String platform, String status,
                 Integer releaseYear, String notes) {

        this.id = id;
        this.userId = userId;
        this.title = title;
        this.type = type;
        this.genre = genre;
        this.platform = platform;
        this.status = status;
        this.releaseYear = releaseYear;
        this.notes = notes;
        this.dateAdded = LocalDate.now();
    }

    /**
     * Returns the id of the item.
     *
     * @return the id of the item
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the id of the user who owns the item.
     *
     * @return the id of the user who owns the item
     */
    public int getUserId() {
        return userId;
    }

    /**
     * Returns the title.
     *
     * @return the title
     */
    public String getTitle() {
        return title;
    }

    /**
     * Returns the media type.
     *
     * @return the media type
     */
    public String getType() {
        return type;
    }

    /**
     * Returns the genre.
     *
     * @return the genre
     */
    public String getGenre() {
        return genre;
    }

    /**
     * Returns the platform.
     *
     * @return the platform
     */
    public String getPlatform() {
        return platform;
    }

    /**
     * Returns the status.
     *
     * @return the status
     */
    public String getStatus() {
        return status;
    }

    /**
     * Returns the release year, or null if none was given.
     *
     * @return the release year, or null if none was given
     */
    public Integer getReleaseYear() {
        return releaseYear;
    }

    /**
     * Returns the user's notes.
     *
     * @return the user's notes
     */
    public String getNotes() {
        return notes;
    }

    /**
     * Returns the date this object was created. It is set to today's date and is
     * not saved in the CSV file, so an item loaded from the file gets the date
     * it was loaded.
     *
     * @return the date added
     */
    public LocalDate getDateAdded() {
        return dateAdded;
    }

    /**
     * Sets the id of the item.
     *
     * @param id the new value
     */
    public void setId(int id) {
        this.id = id;
    }

    /**
     * Sets the title.
     *
     * @param title the new value
     */
    public void setTitle(String title) {
        this.title = title;
    }

    /**
     * Sets the media type.
     *
     * @param type the new value
     */
    public void setType(String type) {
        this.type = type;
    }

    /**
     * Sets the genre.
     *
     * @param genre the new value
     */
    public void setGenre(String genre) {
        this.genre = genre;
    }

    /**
     * Sets the platform.
     *
     * @param platform the new value
     */
    public void setPlatform(String platform) {
        this.platform = platform;
    }

    /**
     * Sets the status.
     *
     * @param status the new value
     */
    public void setStatus(String status) {
        this.status = status;
    }

    /**
     * Sets the release year (may be null).
     *
     * @param releaseYear the new value
     */
    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    /**
     * Sets the user's notes.
     *
     * @param notes the new value
     */
    public void setNotes(String notes) {
        this.notes = notes;
    }

    /**
     * Sets the date added.
     *
     * @param dateAdded the new value
     */
    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }
}