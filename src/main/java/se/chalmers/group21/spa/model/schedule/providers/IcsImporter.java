package se.chalmers.group21.spa.model.schedule.providers;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.text.ParseException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import se.chalmers.group21.spa.model.schedule.Event;
import se.chalmers.group21.spa.model.schedule.ScheduleImport;
import net.fortuna.ical4j.data.CalendarBuilder;
import net.fortuna.ical4j.data.ParserException;
import net.fortuna.ical4j.model.Calendar;
import net.fortuna.ical4j.model.Component;
import net.fortuna.ical4j.model.Property;
import net.fortuna.ical4j.model.component.CalendarComponent;
import net.fortuna.ical4j.model.component.VEvent;
import net.fortuna.ical4j.model.component.VLocation;

public class IcsImporter implements ScheduleImport {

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
            var componentList = calendar.getComponentList().getAll();

        
            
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
            var componentList = calendar.getComponentList().getAll();

        
            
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
