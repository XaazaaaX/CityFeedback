package de.vfh.mim.cityfeedback_api.benachrichtigung.application.exception;

import java.util.UUID;

/**
 * Zu einer Id existiert keine Benachrichtigung.
 */
public class BenachrichtigungNichtGefundenException extends RuntimeException {

    public BenachrichtigungNichtGefundenException(UUID id) {
        super("Benachrichtigung mit Id " + id + " wurde nicht gefunden.");
    }
}
