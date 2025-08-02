package com.railse.hiring.workforcemgmt.dto;

import lombok.Data;

import java.util.List;

@Data
public class TaskFetchByDateRequest {
    private List<Long> assigneeIds;
    private Long startDate;
    private Long endDate;
}
