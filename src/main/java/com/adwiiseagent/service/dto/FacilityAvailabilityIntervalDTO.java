package com.adwiiseagent.service.dto;

import java.io.Serializable;
import java.time.ZonedDateTime;

/**
 * A busy interval for a facility space (booking or blackout).
 */
public class FacilityAvailabilityIntervalDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String type;
    private Long refId;
    private ZonedDateTime startAt;
    private ZonedDateTime endAt;
    private String label;
    private String status;

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getRefId() {
        return refId;
    }

    public void setRefId(Long refId) {
        this.refId = refId;
    }

    public ZonedDateTime getStartAt() {
        return startAt;
    }

    public void setStartAt(ZonedDateTime startAt) {
        this.startAt = startAt;
    }

    public ZonedDateTime getEndAt() {
        return endAt;
    }

    public void setEndAt(ZonedDateTime endAt) {
        this.endAt = endAt;
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
