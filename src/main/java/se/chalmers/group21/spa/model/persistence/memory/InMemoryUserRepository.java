package se.chalmers.group21.spa.model.persistence.memory;

import se.chalmers.group21.spa.model.user.UserRepository;
import se.chalmers.group21.spa.model.user.User;

import java.util.*;

/**
 * This repository is used to run our program locally or in memory. It creates stores and changes the values on
 * users only in memory.
 *
 *@author Carl Juréus
 */

public class InMemoryUserRepository implements UserRepository {
    private final Map<UUID, User> users = new HashMap<>();

    @Override
    public void saveUser(User user) {
        if (findByUsername(user.getUsername()) != null) {
            throw new IllegalStateException("duplicate key: " + user.getUsername());
        }
        users.put(user.getUserId(), user);
    }

    @Override
    public User findUserById(UUID id) { return users.get(id); }

    @Override
    public User findByUsername(String username) {
        return users.values().stream()
                .filter(u -> u.getUsername().equals(username))
                .findFirst().orElse(null);
    }

    @Override
    public void updateUsername(UUID user, String newUsername) {
        users.get(user).changeUsername(newUsername);
    }
}