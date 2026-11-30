package mediavault.mediavault.models;

import java.time.LocalDate;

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

    public int getId() {
        return id;
    }

    public int getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public String getType() {
        return type;
    }

    public String getGenre() {
        return genre;
    }

    public String getPlatform() {
        return platform;
    }

    public String getStatus() {
        return status;
    }

    public Integer getReleaseYear() {
        return releaseYear;
    }

    public String getNotes() {
        return notes;
    }

    public LocalDate getDateAdded() {
        return dateAdded;
    }

    public void setId(int id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setType(String type) {
        this.type = type;
    }

    public void setGenre(String genre) {
        this.genre = genre;
    }

    public void setPlatform(String platform) {
        this.platform = platform;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setReleaseYear(Integer releaseYear) {
        this.releaseYear = releaseYear;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public void setDateAdded(LocalDate dateAdded) {
        this.dateAdded = dateAdded;
    }
}