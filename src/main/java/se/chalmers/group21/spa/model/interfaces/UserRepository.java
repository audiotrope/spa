package se.chalmers.group21.spa.model.interfaces;

import se.chalmers.group21.spa.model.User.User;

import java.util.UUID;

/**
 * This interface defines the functions used in the different user repositors regarding saving, changing and deleting
 * users. It also provides a method to find a user by its user-ID or username since usernames are unique.
 * I use this to separate the maneger from the repository implementation.
 *
 *@author Carl Juréus
 */

public interface UserRepository {
    public void saveUser(User User);
    public User findUserById(UUID userId);
    public User findByUsername(String username);
    public void updateUsername(UUID user, String newUsername);
}
