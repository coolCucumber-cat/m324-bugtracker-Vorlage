package ch.clip.trackzilla.common;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ErrorResponseTest {

    @Test
    void ofSetsTimestampAndFields() {
        ErrorResponse error = ErrorResponse.of(404, "Not Found", "Ticket 42 not found", "/tickets/42");

        assertNotNull(error.timestamp());
        assertEquals(404, error.status());
        assertEquals("/tickets/42", error.path());
    }
}
