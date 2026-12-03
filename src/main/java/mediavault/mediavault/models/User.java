package mediavault.mediavault.models;

/**
 * A user account. Holds the id, name and email of the logged-in user. The
 * password is never kept in this class.
 */
public class User {

    private int id;
    private String name;
    private String email;


    /**
     * Creates a user who has no name.
     *
     * @param id    the id of the user
     * @param email the email of the user
     */
    public User(int id, String email) {
        this(id, "", email);
    }


    /**
     * Creates a user.
     *
     * @param id    the id of the user
     * @param name  the name of the user
     * @param email the email of the user
     */
    public User(int id, String name, String email) {
        this.id = id;
        this.name = name;
        this.email = email;
    }

    /**
     * Returns the id of the user.
     *
     * @return the id of the user
     */
    public int getId() {
        return id;
    }

    /**
     * Returns the name of the user.
     *
     * @return the name of the user
     */
    public String getName() {
        return name;
    }

    /**
     * Returns the email of the user.
     *
     * @return the email of the user
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the name of the user.
     *
     * @param name the new value
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Sets the email of the user.
     *
     * @param email the new value
     */
    public void setEmail(String email) {
        this.email = email;
    }
}