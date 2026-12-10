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
}