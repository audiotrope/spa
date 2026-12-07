package se.chalmers.group21.spa.model.User;


import se.chalmers.group21.spa.model.interfaces.UserRepository;

import java.util.UUID;

public class UserManager {
    private final UserRepository repo;

    public UserManager(UserRepository repo){
        this.repo = repo;
    }
    public User createUser(String username){
        String trimmed = username.trim();
        if (repo.findByUsername(trimmed) != null) {
            throw new IllegalStateException("Användarnamnet är upptaget");
        }
        User user = new User(trimmed);
        repo.saveUser(user);
        return user;
    }
    public User changeUsername(UUID id, String newName) {
        User user = repo.findUserById(id);
        if (user == null) {
            throw new IllegalArgumentException("Användaren finns inte");
        }

        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Användarnamnet får inte vara tomt");
        }
        String trimmed = newName.trim();
        if (repo.findByUsername(trimmed) != null ){
            throw  new IllegalArgumentException("Användarnamnet är upptaget");
        }
        repo.updateUsername(id, trimmed);
        return repo.findUserById(id);
    }
    public User findByUsername(String username){
        return repo.findByUsername(username);
    }
    public User getUser(UUID UserId){
        User user = repo.findUserById(UserId);
        if (user == null)throw new IllegalArgumentException("Denna användaren finns inte");
        return user;
    }
}
