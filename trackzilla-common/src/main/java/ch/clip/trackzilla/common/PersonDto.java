package ch.clip.trackzilla.common;

import jakarta.validation.constraints.NotBlank;

public record PersonDto(
        Integer id,
        @NotBlank String firstName,
        @NotBlank String lastName,
        String role) {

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
