package org.example.models;

import java.time.LocalDateTime;

/** Unified view of an individual or group tutoring, used by the graphical interface. */
public record TutoringSession(int id, Kind kind, String tutor, int subjectId, String subjectName,
                              LocalDateTime dateTime, String modality, int spots) {

    public enum Kind {
        INDIVIDUAL("Individual"),
        GROUP("Grupal");

        private final String label;

        Kind(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    public boolean isPast() {
        return dateTime.isBefore(LocalDateTime.now());
    }
}
