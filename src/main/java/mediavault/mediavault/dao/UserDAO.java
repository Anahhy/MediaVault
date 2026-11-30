
package mediavault.mediavault.dao;

import mediavault.mediavault.models.User;
import org.mindrot.jbcrypt.BCrypt;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

public class UserDAO {

    private static final String FILE = "users.csv";
    private static final String HEADER = "id,name,email,password";

    public boolean register(String email, String password)
            throws SQLException {
        return register("", email, password);
    }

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


