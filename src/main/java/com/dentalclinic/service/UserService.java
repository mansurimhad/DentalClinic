package com.dentalclinic.service;

import com.dentalclinic.dao.UserDAO;
import com.dentalclinic.models.User;
import org.mindrot.jbcrypt.BCrypt;

public class UserService {

    private final UserDAO userDAO = new UserDAO();

    public boolean register(String fullName, String email,
                            String password, String birthDate) {

        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPasswordHash(hashedPassword);
        user.setBirthDate(java.time.LocalDate.parse(birthDate));
        user.setRole("User");
        user.setBlocked(false);

        return userDAO.registerUser(user);
    }
}