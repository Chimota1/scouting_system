package org.example.scoutingsys.analytics.exception;

public class ClubNotFoundException extends RuntimeException {
    public ClubNotFoundException(long clubId, Throwable cause) {
        super("Club with ID " + clubId + " was not found", cause);
    }
}
