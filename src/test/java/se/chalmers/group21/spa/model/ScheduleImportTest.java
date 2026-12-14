/*package se.chalmers.group21.spa.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.StringReader;
import java.io.StringWriter;
import java.time.*;
import java.time.temporal.Temporal;
import java.time.temporal.TemporalAmount;
import java.util.ArrayList;
import java.util.Random;

import org.jspecify.annotations.Nullable;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import se.chalmers.group21.spa.model.enums.Roles;

import se.chalmers.group21.spa.model.schedule.*;
import se.chalmers.group21.spa.model.schedule.providers.IcsImporter;
import net.fortuna.ical4j.*;
import net.fortuna.ical4j.data.CalendarOutputter;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.property.DtEnd;

// Here we use ical4j to generate test data

// We need a random ics file
public class ScheduleImportTest {
    private Random random = new Random();

    private String eventString (int eventNumber) {
        return String.format("test event %d", eventNumber);
    }
    // Random event starting at start
    private VEvent randomVEvent (int eventNumber, LocalDateTime start) {
        Duration eventLength = Duration.ofMinutes(random.nextInt(30,120));
        String summaryStr = eventString(eventNumber);
        LocalDateTime end = start.plus(eventLength);
        VEvent vevent = new VEvent(start, end, summaryStr);
        return vevent;
    }
    
    private String randomCalendar(int eventCount) throws Exception {
        /*  Each event has a random:
        length
        */
/*
        Calendar calendar = new Calendar();
        LocalDateTime previousEnd = LocalDateTime.of(2026,Month.NOVEMBER,11,10,30);
        for (int i = 0; i < eventCount; i++) {
            VEvent event = randomVEvent(i, previousEnd);
            calendar.add(event);
            previousEnd = (LocalDateTime) event.getDateTimeEnd().getDate();
        }
        CalendarOutputter outputter = new CalendarOutputter();
        StringWriter out = new StringWriter();
        outputter.output(calendar,out);
        return out.toString();


    }
/*
    // Is a valid ics calendar parsable
    @ParameterizedTest
    @ValueSource(ints = {1, 10, 20, 100})
    void parseIcsCalendar(int eventCount) throws Exception {
        String calstr = randomCalendar(eventCount);
        IcsImporter icsImporter = new IcsImporter();
        StringReader reader = new StringReader(calstr);
        ArrayList<Event> schedule = icsImporter.fromReader(reader);
        assertEquals(eventCount, schedule.size());
        int i = 0;
        for (Event evt : schedule) {
            assertEquals(eventString(i), evt.getActivity());
            i+=1;
        }
    }
}*/
