
package service;

import com.moodify.dao.UserDAO;
import com.moodify.model.User;

public class UserService {

    private UserDAO userDAO = new UserDAO();

    public String register(String username, String email, String password) {

        // Validate empty fields
        if (username == null || username.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.trim().isEmpty()) {

            return "All fields are required!";
        }

        // Validate email
        if (!email.contains("@") || !email.contains(".")) {
            return "Invalid email address!";
        }

        // Validate password length
        if (password.length() < 6) {
            return "Password must contain at least 6 characters!";
        }

        User user = new User(username, email, password);

        boolean success = userDAO.registerUser(user);

        if (success) {
            return "Registration successful!";
        }

        return "Registration failed! Email may already exist.";
    }
}
