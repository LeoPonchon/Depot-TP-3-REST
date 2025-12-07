package org.test.rest.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ReservationResponse {
    @JsonProperty("reservationId")
    private String reservationId;
    
    @JsonProperty("message")
    private String message;
    
    @JsonProperty("success")
    private boolean success;

    public ReservationResponse() {}

    public ReservationResponse(String reservationId, String message, boolean success) {
        this.reservationId = reservationId;
        this.message = message;
        this.success = success;
    }

    public String getReservationId() {
        return reservationId;
    }

    public void setReservationId(String reservationId) {
        this.reservationId = reservationId;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }
}

