package com.railse.hiring.workforcemgmt.model;

import lombok.Data;

@Data
public class TaskActivity {
    private Long taskId;
    private String action;
    private String performedBy;
    private Long timestamp;
}
