package mediavault.mediavault.dao;

import mediavault.mediavault.models.User;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Data access class for user accounts, stored in data/users.csv
 * (columns: id, name, email, password). Handles registering, logging in,
 * looking up and deleting users. Passwords are stored as BCrypt hashes; an
 * old plain-text password is converted to a hash the first time its owner
 * logs in.
 */
public class UserDAO {

    private static final String FILE = "users.csv";
    private static final String HEADER = "id,name,email,password";

    /**
     * Registers a new user who has no name.
     *
     * @param email    the new user's email
     * @param password the new user's password
     * @return true if the user was saved, false if the email is already used
     * @throws SQLException if the email or password is missing, or the file
     *                      cannot be read or written
     */
    public boolean register(String email, String password)
            throws SQLException {
        return register("", email, password);
    }

    /**
     * Registers a new user. The password is hashed with BCrypt and the new
     * user gets the next free id.
     *
     * @param name     the user's name (may be empty)
     * @param email    the user's email
     * @param password the user's password
     * @return true if the user was saved, false if an account with this email
     *         already exists
     * @throws SQLException if the name, email or password is null, the email or
     *                      password is blank, or the file cannot be read or written
     */
    public boolean register(String name, String email, String password)
            throws SQLException {

        if (name == null || email == null || password == null
                || email.isBlank() || password.isBlank()) {
            throw new SQLException("Please complete all required fields.");
        }

        if (emailExists(email)) {
            return false;
        }

        try {
            List<String[]> rows = CSVUtil.read(FILE, HEADER);
            int newId = 1;

            for (String[] row : rows) {
                if (row.length > 0) {
                    try {
                        newId = Math.max(newId,
                                Integer.parseInt(row[0]) + 1);
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            rows.add(new String[]{
                    String.valueOf(newId),
                    name.trim(),
                    email.trim(),
                    BCrypt.hashpw(password, BCrypt.gensalt())
            });

            CSVUtil.write(FILE, HEADER, rows);
            return true;

        } catch (IOException e) {
            throw new SQLException("Could not register user.", e);
        }
    }

    /**
     * Checks whether an account with this email already exists, ignoring
     * upper and lower case.
     *
     * @param email the email to look for
     * @return true if the email is registered; false if it is not, or if the
     *         email is null or blank
     * @throws SQLException if the file cannot be read
     */
    public boolean emailExists(String email) throws SQLException {

        if (email == null || email.isBlank()) {
            return false;
        }

        try {
            for (String[] row : CSVUtil.read(FILE, HEADER)) {
                if (row.length > 2
                        && row[2].equalsIgnoreCase(email.trim())) {
                    return true;
                }
            }
            return false;

        } catch (IOException e) {
            throw new SQLException("Could not check email.", e);
        }
    }

    /**
     * Checks an email and password. A stored password that starts with a
     * BCrypt prefix is verified with BCrypt. Any other stored password is
     * compared as plain text and, if it matches, is replaced with a hash in the
     * file.
     *
     * @param email    the email entered by the user
     * @param password the password entered by the user
     * @return the matching User, or null if the email or password is wrong
     * @throws SQLException if the file cannot be read or written, or a stored
     *                      user id is not a number
     */
    public User login(String email, String password)
            throws SQLException {

        if (email == null || password == null) {
            return null;
        }

        try {
            List<String[]> rows = CSVUtil.read(FILE, HEADER);

            for (String[] row : rows) {

                if (row.length < 4
                        || !row[2].equalsIgnoreCase(email.trim())) {
                    continue;
                }

                String storedPassword = row[3];
                boolean validPassword;

                if (storedPassword.startsWith("$2a$")
                        || storedPassword.startsWith("$2b$")
                        || storedPassword.startsWith("$2y$")) {

                    try {
                        validPassword = BCrypt.checkpw(
                                password, storedPassword);
                    } catch (IllegalArgumentException e) {
                        validPassword = false;
                    }

                } else {
                    validPassword = storedPassword.equals(password);

                    if (validPassword) {
                        row[3] = BCrypt.hashpw(
                                password, BCrypt.gensalt());
                        CSVUtil.write(FILE, HEADER, rows);
                    }
                }

                if (validPassword) {
                    return new User(
                            Integer.parseInt(row[0]),
                            row[1],
                            row[2]
                    );
                }
            }

            return null;

        } catch (IOException | NumberFormatException e) {
            throw new SQLException("Could not log in.", e);
        }
    }

    /**
     * Finds a user by id.
     *
     * @param userId the id of the user
     * @return the user, or null if no user has that id
     * @throws SQLException if the file cannot be read
     */
    public User getUserById(int userId) throws SQLException {

        try {
            for (String[] row : CSVUtil.read(FILE, HEADER)) {

                if (row.length >= 3) {
                    try {
                        if (Integer.parseInt(row[0]) == userId) {
                            return new User(userId, row[1], row[2]);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            return null;

        } catch (IOException e) {
            throw new SQLException("Could not read user.", e);
        }
    }

    /**
     * Deletes a user together with all of that user's media and events.
     *
     * @param userId the id of the user to delete
     * @return true if the user was deleted, false if no user has that id
     * @throws SQLException if a file cannot be read or written
     */
    public boolean deleteUser(int userId) throws SQLException {

        try {
            List<String[]> rows = CSVUtil.read(FILE, HEADER);

            boolean removed = rows.removeIf(row -> {
                try {
                    return row.length > 0
                            && Integer.parseInt(row[0]) == userId;
                } catch (NumberFormatException e) {
                    return false;
                }
            });

            if (!removed) {
                return false;
            }

            CSVUtil.write(FILE, HEADER, rows);

            new MediaDAO().deleteAllMediaForUser(userId);
            new EventDAO().deleteAllEventsForUser(userId);

            return true;

        } catch (IOException e) {
            throw new SQLException("Could not delete user.", e);
        }
    }
}