package ch.clip.trackzilla.reporting;

import ch.clip.trackzilla.common.PersonDto;

import java.util.List;

public class ReportingApp {

    public static void main(String[] args) {
        List<PersonDto> people = List.of(
                new PersonDto(1, "Mary", "Richards", "SW-Engineer"),
                new PersonDto(2, "Toya", "Stewart", "UX-Engineer"));

        System.out.println("TrackZilla Report");
        for (PersonDto person : people) {
            System.out.println("  " + person.fullName() + " (" + person.role() + ")  " + person);
        }
    }
}
