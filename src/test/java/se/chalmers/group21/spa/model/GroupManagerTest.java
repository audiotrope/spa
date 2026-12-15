package se.chalmers.group21.spa.model;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import se.chalmers.group21.spa.model.group.Group;
import se.chalmers.group21.spa.model.group.GroupManager;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryGroupRepo;
import se.chalmers.group21.spa.model.persistence.memory.InMemoryUserRepository;
import se.chalmers.group21.spa.model.user.User;
import se.chalmers.group21.spa.model.group.Roles;

import static org.junit.jupiter.api.Assertions.*;

///AI skrev vilka testfunktioner som borde finnas
public class GroupManagerTest {
    private GroupManager manager;
    private User a,b,c;

    @BeforeEach
    void setup(){
        InMemoryUserRepository userRepo = new InMemoryUserRepository();
        manager = new GroupManager(new InMemoryGroupRepo(userRepo));
        a = new User("a");
        b = new User("b");
        c = new User("c");
    }

    @Test
    void cantJoinTwice() throws Exception{
        Group group = manager.createGroup("Test", a);
        manager.joinGroup(group.getGroupCode(), b);
        manager.joinGroup(group.getGroupCode(), b);
        assertEquals(2, manager.getGroup(group.getGroupCode()).getMembers().size());
    }

    @Test
    void changeRoleIfAdmin() throws Exception{
        Group group = manager.createGroup("Test", a);
        manager.joinGroup(group.getGroupCode(), b);
        manager.updateRole(group.getGroupCode(), a,b, Roles.ADMIN);
        assertEquals(Roles.ADMIN, manager.getGroup(group.getGroupCode()).getMembers().get(b));
    }

    @Test
    void changeRoleIfMember() throws Exception{
        Group group = manager.createGroup("Test", a);
        manager.joinGroup(group.getGroupCode(), b);
        manager.joinGroup(group.getGroupCode(), c);
        try{
            manager.updateRole(group.getGroupCode(),c, b, Roles.ADMIN);
            fail("Expected IllegalStateException");
        } catch (IllegalStateException e){
            assertEquals("Only an admin can change roles", e.getMessage());
        }

    }

    @Test
    void promoteUserWhenAdminLeaves() throws Exception{
        Group group = manager.createGroup("Test", a);
        manager.joinGroup(group.getGroupCode(), b);
        manager.leaveGroup(group.getGroupCode(), a);
        assertEquals(Roles.ADMIN, manager.getGroup(group.getGroupCode()).getMembers().get(b));
    }

    @Test
    void getGroupsForUser(){
        Group group = manager.createGroup("Test", a);
        assertTrue(manager.getGroupsForUser(a).keySet().contains(group));
    }

}
