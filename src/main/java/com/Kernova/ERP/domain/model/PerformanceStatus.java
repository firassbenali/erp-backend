package com.Kernova.ERP.domain.model;

public enum PerformanceStatus {
    DRAFT,
    IN_PROGRESS,
    COMPLETED,
    APPROVED;

    public boolean canTransitionTo(PerformanceStatus target) {
        if (target == null) {
            return false;
        }
        switch (this) {
            case DRAFT:
                return target == IN_PROGRESS || target == COMPLETED;
            case IN_PROGRESS:
                return target == COMPLETED;
            case COMPLETED:
                return target == APPROVED;
            case APPROVED:
            default:
                return false;
        }
    }
}
