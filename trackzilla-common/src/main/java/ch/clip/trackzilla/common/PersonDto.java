package ch.clip.trackzilla.common;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record PersonDto(
        Integer id,
        @NotBlank String firstName,
        @NotBlank String lastName,
        String role,
        @Email String email) {

    /** Constructor from 1.0.0, kept so existing callers still compile (MINOR instead of MAJOR). */
    public PersonDto(Integer id, String firstName, String lastName, String role) {
        this(id, firstName, lastName, role, null);
    }

    public String fullName() {
        if (firstName == null || firstName.isBlank()) {
            return lastName == null ? "" : lastName.trim();
        }
        if (lastName == null || lastName.isBlank()) {
            return firstName.trim();
        }
        return firstName.trim() + " " + lastName.trim();
    }
}
