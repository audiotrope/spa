package se.chalmers.group21.spa;

import java.io.Console;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import se.chalmers.group21.spa.model.database.SupabaseClient;
import se.chalmers.group21.spa.model.schedule.repositorys.GroupScheduleRepository;
import se.chalmers.group21.spa.model.schedule.repositorys.UserScheduleRepository;
import se.chalmers.group21.spa.model.persistence.supabase.GroupScheduleRepoAPI;
import se.chalmers.group21.spa.model.persistence.supabase.UserScheduleRepoAPI;
import se.chalmers.group21.spa.model.schedule.entites.Event;
import se.chalmers.group21.spa.model.schedule.entites.GroupSchedule;
import se.chalmers.group21.spa.model.schedule.entites.UserSchedule;
import se.chalmers.group21.spa.service.SupabaseAuthService;
import se.chalmers.group21.spa.service.Session;

/**
 * Testar UserScheduleRepoAPI och GroupScheduleRepoAPI mot den riktiga
 * Supabase-databasen.
 * Kör main och kontrollera sedan tabellerna i Supabase Table Editor.
 * AI generated class
 */
public class ScheduleDatabaseTest {

    // true = ta bort testdatan i slutet. Sätt false om du vill titta på raderna i
    // Table Editor.
    private static final boolean CLEANUP = true;

    // Grupptest (valfritt): fyll i ett group_id från tabellen groups,
    // och två user_id som finns i group_members för den gruppen.
    // Lämna som null för att hoppa över grupptestet.
    private static final UUID GROUP_ID = null;
    private static final UUID MEMBER_1 = null;
    private static final UUID MEMBER_2 = null;

    // AI have added the login console stuff to speed up development
    public static void main(String[] args) throws Exception {
        Console console = System.console();
        if (console == null) {
            System.out.println("Run ScheduleDatabaseTest from a terminal.");
            return;
        }

        String email = console.readLine("Email: ");
        char[] password = console.readPassword("Password: ");
        if (email == null || password == null) {
            return;
        }

        Session session;
        SupabaseAuthService authService = new SupabaseAuthService();
        try {
            session = authService.signIn(email.trim(), new String(password));
        } finally {
            Arrays.fill(password, '\0');
        }

        SupabaseClient supabase = new SupabaseClient(authService);

        UserScheduleRepository userRepo = new UserScheduleRepoAPI(supabase);
        GroupScheduleRepository groupRepo = new GroupScheduleRepoAPI(supabase, userRepo);

        testUserSchedule(userRepo, UUID.fromString(session.userId()));

        if (GROUP_ID != null && MEMBER_1 != null && MEMBER_2 != null) {
            testGroupSchedule(userRepo, groupRepo);
        } else {
            System.out.println("\nGrupptest hoppades över (GROUP_ID/MEMBER_1/MEMBER_2 är null).");
        }
    }

    private static void testUserSchedule(UserScheduleRepository userRepo, UUID userId) {
        System.out.println("=== Test 1: UserSchedule ===");

        UserSchedule schedule = new UserSchedule(userId);
        schedule.addEvent(new Event(
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 12, 0),
                "OOP", "Föreläsning", new ArrayList<>(List.of("HA2", "HA3"))));
        schedule.addEvent(new Event(
                LocalDateTime.of(2026, 12, 1, 13, 0),
                LocalDateTime.of(2026, 12, 1, 15, 0),
                null, null, null));

        System.out.println("Sparar schema " + schedule.getId() + " för user " + userId);
        userRepo.save(schedule);
        System.out.println("Sparat.");

        Optional<UserSchedule> found = userRepo.findByUserId(userId);
        check("Schemat hittades med findByUserId", found.isPresent());
        if (found.isEmpty()) {
            return;
        }

        UserSchedule loaded = found.get();
        check("Samma schema-id", loaded.getId().equals(schedule.getId()));
        check("Samma user-id", loaded.getUserId().equals(userId));
        check("Två events kom tillbaka", loaded.getSchedule().size() == 2);

        Event first = loaded.getSchedule().get(0);
        check("Första eventet heter OOP", "OOP".equals(first.getEventName()));
        check("Första eventet har två platser", first.getLocations().size() == 2);
        check("Andra eventet har namn null", loaded.getSchedule().get(1).getEventName() == null);

        check("findById hittar samma schema", userRepo.findById(schedule.getId()).isPresent());
        check("Okänd användare ger Optional.empty()", userRepo.findByUserId(UUID.randomUUID()).isEmpty());

        if (CLEANUP) {
            userRepo.delete(schedule.getId());
            check("Schemat är borttaget", userRepo.findById(schedule.getId()).isEmpty());
        } else {
            System.out.println("Testdatan ligger kvar. Leta efter user_id " + userId + " i Table Editor.");
        }
    }

    private static void testGroupSchedule(UserScheduleRepository userRepo, GroupScheduleRepository groupRepo) {
        System.out.println("\n=== Test 2: GroupSchedule ===");

        UserSchedule s1 = new UserSchedule(MEMBER_1);
        s1.addEvent(new Event(
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 12, 0),
                "OOP", "Föreläsning", new ArrayList<>(List.of("HA2"))));

        UserSchedule s2 = new UserSchedule(MEMBER_2);
        s2.addEvent(new Event(
                LocalDateTime.of(2026, 12, 1, 13, 0),
                LocalDateTime.of(2026, 12, 1, 15, 0),
                "Matte", "Övning", new ArrayList<>(List.of("SB-H1"))));

        userRepo.save(s1);
        userRepo.save(s2);

        GroupSchedule group = new GroupSchedule(GROUP_ID);
        groupRepo.save(group);
        System.out.println("Sparade gruppschema " + group.getId());

        Optional<GroupSchedule> found = groupRepo.findByGroupId(GROUP_ID);
        check("Gruppschemat hittades", found.isPresent());

        if (found.isPresent()) {
            check("Samma gruppschema-id", found.get().getId().equals(group.getId()));
            System.out.println("Lediga mötestider (förväntat 08-10, 12-13, 15-17 den 1 dec):");
            found.get().show_MetingTimes();
        }

        if (CLEANUP) {
            groupRepo.delete(group.getId());
            userRepo.delete(s1.getId());
            userRepo.delete(s2.getId());
            System.out.println("Testdatan för gruppen är borttagen.");
        }
    }

    private static void check(String what, boolean ok) {
        System.out.println((ok ? "OK   " : "FEL  ") + what);
    }
}
