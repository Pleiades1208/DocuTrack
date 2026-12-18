package com.docutrack.docutrack.model;

public enum RequestStatus {
    PENDING_PAYMENT("Pending payment"),
    UNDER_REVIEW("Under review"),
    PROCESSING("Processing"),
    READY_FOR_PICKUP("Ready for pickup"),
    RELEASED("Released"),
    REJECTED("Rejected");

    private final String label;

    RequestStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    // Position on the progress tracker (a rejected request stays at "Under review")
    public int getStep() {
        return switch (this) {
            case PENDING_PAYMENT -> 0;
            case UNDER_REVIEW, REJECTED -> 1;
            case PROCESSING -> 2;
            case READY_FOR_PICKUP -> 3;
            case RELEASED -> 4;
        };
    }
}