package com.railse.hiring.workforcemgmt.model;

import lombok.Data;

@Data
public class TaskComment {
    private Long taskId;
    private String comment;
    private String author;
    private Long timestamp;
}
