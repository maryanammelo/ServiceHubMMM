package com.servicehub.servicehub_api.v1;

public enum RequestStatus {
    PENDING, ACCEPTED, IN_PROGRESS, COMPLETED, CANCELLED;
    public boolean canTransitionTo(RequestStatus to) {
        return switch (this) {
            case PENDING -> to == ACCEPTED || to == CANCELLED;
            case ACCEPTED -> to == IN_PROGRESS || to == CANCELLED;
            case IN_PROGRESS -> to == COMPLETED;
            case COMPLETED, CANCELLED -> false;
        };
    }
    public boolean active() { return this == PENDING || this == ACCEPTED || this == IN_PROGRESS; }
}
