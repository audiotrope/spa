package se.chalmers.group21.spa.model.schedule.providers;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import javafx.util.converter.LocalDateStringConverter;
import javafx.util.converter.LocalDateTimeStringConverter;
import se.chalmers.group21.spa.model.schedule.entites.Event;
import se.chalmers.group21.spa.model.schedule.ScheduleImport;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.component.VLocation;

public class IcsImporter implements ScheduleImport {
    private LocalDateTime stringTimeToLocal(String str) {
        LocalDateTime result;
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");
        try {
            result = LocalDateTime.parse(str, fmt); 
        }
        catch (DateTimeParseException d){
            return null;
        };
        return result;
    }
    

    @Override
    public ArrayList<Event> fromUrl(String url) {
        try { 
            HttpClient client = HttpClient.newHttpClient();

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .build();
            
            HttpResponse<String> response = client.send(request,BodyHandlers.ofString());


            StringReader sin = new StringReader(response.body());
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(sin);


            ArrayList<Event> result = new ArrayList<Event>();
            LocalDateTime start;
            LocalDateTime end;
            String eventName;
            String activity;
            ArrayList<String> locations;
            
            Iterator<CalendarComponent> i = calendar.getComponents(Component.VEVENT).iterator();
            while (i.hasNext()){
                //VEvent is ics's representation of an event
                VEvent vevent = (VEvent) i.next();
                start = stringTimeToLocal(vevent.getDateTimeStart().getValue());
                end = stringTimeToLocal(vevent.getDateTimeEnd().getValue());


                // Skip adding events that have weird date properties, eg. only date and no time
                if((start == null) || (end == null)){
                    System.err.print("Bad date format");
                    continue;
                }
                locations = new ArrayList<>();
                
                List<VLocation> vlocations = vevent.getLocations();
                for (VLocation location : vlocations){
                    locations.add(location.getName());
                }
                activity = vevent.getSummary().getValue();
                eventName = vevent.getName();
                Event newEvent = new Event(start, end, eventName,activity, locations);
                result.add(newEvent);
            }
            return result;
        
            

        } catch (IOException e) {
            
            System.err.println("Error downloading .ics file : " + e.getMessage());
                
            return new ArrayList<Event>();
            
        } catch (InterruptedException e) {
                
            System.err.println("Interrupted downloading .ics file : " + e.getMessage());
            
            return new ArrayList<Event>();
            
        } catch (ParserException e) {
            
            System.err.println("Error parsing .ics file : " + e.getMessage());
            
            return new ArrayList<Event>();
            
        }
        
    }
    @Override
    public ArrayList<Event> fromReader(Reader reader) {
        try {
            CalendarBuilder builder = new CalendarBuilder();
            Calendar calendar = builder.build(reader);


            ArrayList<Event> result = new ArrayList<Event>();
            
            LocalDateTime start;
            LocalDateTime end;
            String eventName;
            String activity;
            ArrayList<String> locations;
            
            Iterator<CalendarComponent> i = calendar.getComponents(Component.VEVENT).iterator();

            while (i.hasNext()){
                //VEvent is ics's representation of an event
                VEvent vevent = (VEvent) i.next();
                start = (LocalDateTime) vevent.getDateTimeStart().getDate();
                end = (LocalDateTime) vevent.getDateTimeEnd().getDate();
                eventName = vevent.getName();
                locations = new ArrayList<>();
                List<VLocation> vlocations = vevent.getLocations();
                for (VLocation location : vlocations){
                    locations.add(location.getName());
                }
                activity = vevent.getSummary().getValue();
                Event newEvent = new Event(start, end, eventName,activity, locations);
                result.add(newEvent);
            }
            return result;
        
            

        } catch (IOException e) {
            
            System.err.println("Error downloading .ics file : " + e.getMessage());
                
            return new ArrayList<Event>();
            
        } catch (ParserException e) {
            
            System.err.println("Error parsing .ics file : " + e.getMessage());
            
            return new ArrayList<Event>();
            
        }
    }
}
