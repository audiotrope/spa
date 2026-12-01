package se.chalmers.group21.spa.model.Interfaces;

import se.chalmers.group21.spa.model.Group.Group;
import se.chalmers.group21.spa.model.enums.Roles;
import se.chalmers.group21.spa.model.User.User;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * This interface defines the functions used in the different group repositors regarding saving, changing and deleting
 * groups or users from groups. It also provides a method to find a group by its group-ID. I use this to separate the
 * maneger from the repository implementation.
 *
 *@author Carl Juréus
 */

public interface GroupRepository {
     void save(Group group);

     void addMember(UUID groupId, User user) throws SQLException;

     void removeMember(UUID groupId, User UserToRemove) throws SQLException;

     Group findGroupById(UUID id);

     void changeRole(UUID groupId, User userThatChanges, User UserToChange, Roles role) throws SQLException;

     HashMap<Group, String> findGroupsByUser(User user);
}