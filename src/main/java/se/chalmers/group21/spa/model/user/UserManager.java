package se.chalmers.group21.spa.model.user;


import java.util.UUID;

/**
 * User manager.
 *
 * This manager connects the user with the repository of our choice. I have only implemented InMemory and a Supabase
 * repository. But this makes it easier for us to chose what kind of repo we want to use. It doesn't matter if we use
 * inMemory or a DB the UserManger will update or retrieve the information from the correct place, since the repositories
 * is an interface.
 *
 * @author Carl Juréus
 *
 */

public class UserManager {
    private final UserRepository repo;

    public UserManager(UserRepository repo){
        this.repo = repo;
    }
    //Not used right now, but would be used in future work.
    public User createUser(String username){
        String trimmed = username.trim();
        if (repo.findByUsername(trimmed) != null) {
            throw new IllegalStateException("Användarnamnet är upptaget");
        }
        User user = new User(trimmed);
        repo.saveUser(user);
        return user;
    }
    public User getOrCreateUser(UUID id, String defaultUsername) {
        User existing = repo.findUserById(id);
        if (existing != null) {
            return existing;
        }
        User user = new User(id, defaultUsername.trim());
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
    //Not used right now, but would be used in future work.
    public User getUser(UUID UserId){
        User user = repo.findUserById(UserId);
        if (user == null)throw new IllegalArgumentException("Denna användaren finns inte");
        return user;
    }
}
