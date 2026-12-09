package ch.clip.trackzilla.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PersonDtoTest {

    @Test
    void fullNameJoinsFirstAndLastName() {
        PersonDto person = new PersonDto(1, "Mary", "Richards", "SW-Engineer");

        assertEquals("Richards, Mary", person.fullName()); // absichtlich falsch (Aufgabe 08)
    }

    @Test
    void fullNameWithoutLastNameReturnsFirstName() {
        PersonDto person = new PersonDto(2, " Toya ", null, "UX-Engineer");

        assertEquals("Toya", person.fullName());
    }

    @Test
    void oldConstructorStillWorksAndLeavesEmailEmpty() {
        PersonDto person = new PersonDto(4, "Dean", "Toms", "SW-Engineer");

        assertNull(person.email());
        assertEquals("dean@trackzilla.ch",
                new PersonDto(4, "Dean", "Toms", "SW-Engineer", "dean@trackzilla.ch").email());
    }

    @Test
    void recordsWithSameValuesAreEqual() {
        assertEquals(new PersonDto(3, "Jeff", "Stone", "SW-Engineer"),
                new PersonDto(3, "Jeff", "Stone", "SW-Engineer"));
    }
}
