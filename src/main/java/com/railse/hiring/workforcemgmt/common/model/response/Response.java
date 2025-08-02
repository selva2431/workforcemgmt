package com.railse.hiring.workforcemgmt.common.model.response;

import lombok.Data;

@Data
public class Response<T> {
    private T data;
    private ResponseStatus status;
    private Pagination pagination;

    public Response(T data) {
        this.data = data;
        this.status = ResponseStatus.success();
        this.pagination = null;
    }

    public Response(T data, Pagination pagination) {
        this.data = data;
        this.status = ResponseStatus.success();
        this.pagination = pagination;
    }

    public static <T> Response<T> error(String errorMessage) {
        Response<T> response = new Response<>(null);
        response.setStatus(ResponseStatus.error(errorMessage));
        return response;
    }
}
