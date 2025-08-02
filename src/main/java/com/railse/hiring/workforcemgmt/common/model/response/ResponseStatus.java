package com.railse.hiring.workforcemgmt.common.model.response;

import lombok.Data;

@Data
public class ResponseStatus {
    private boolean success;
    private String message;

    public static ResponseStatus success() {
        ResponseStatus status = new ResponseStatus();
        status.setSuccess(true);
        status.setMessage("success");
        return status;
    }

    public static ResponseStatus error(String message) {
        ResponseStatus status = new ResponseStatus();
        status.setSuccess(false);
        status.setMessage(message);
        return status;
    }
}
