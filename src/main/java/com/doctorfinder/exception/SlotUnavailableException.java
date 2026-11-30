package com.doctorfinder.exception;

public class SlotUnavailableException extends RuntimeException {
    public SlotUnavailableException() {
        super("The doctor already has an appointment at this time.");
    }
}
