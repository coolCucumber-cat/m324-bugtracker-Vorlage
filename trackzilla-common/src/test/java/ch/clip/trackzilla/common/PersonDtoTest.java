package ch.clip.trackzilla.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PersonDtoTest {

    @Test
    void fullNameJoinsFirstAndLastName() {
        PersonDto person = new PersonDto(1, "Mary", "Richards", "SW-Engineer");

        assertEquals("Mary Richards", person.fullName());
    }

    @Test
    void fullNameWithoutLastNameReturnsFirstName() {
        PersonDto person = new PersonDto(2, " Toya ", null, "UX-Engineer");

        assertEquals("Toya", person.fullName());
    }

    @Test
    void recordsWithSameValuesAreEqual() {
        assertEquals(new PersonDto(3, "Jeff", "Stone", "SW-Engineer"),
                new PersonDto(3, "Jeff", "Stone", "SW-Engineer"));
    }
}
