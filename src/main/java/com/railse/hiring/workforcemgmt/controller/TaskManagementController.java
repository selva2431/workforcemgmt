package com.railse.hiring.workforcemgmt.controller;

import com.railse.hiring.workforcemgmt.common.model.response.Response;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/task-mgmt")
public class TaskManagementController {

    private final TaskManagementService taskManagementService;

    public TaskManagementController(TaskManagementService taskManagementService) {
        this.taskManagementService = taskManagementService;
    }

    @GetMapping("/{id}")
    public Response<TaskManagementDto> getTaskById(@PathVariable Long id) {
        return new Response<>(taskManagementService.findTaskById(id));
    }

    @PostMapping("/create")
    public Response<List<TaskManagementDto>> createTasks(@RequestBody TaskCreateRequest request) {
        return new Response<>(taskManagementService.createTasks(request));
    }

    @PostMapping("/update")
    public Response<List<TaskManagementDto>> updateTasks(@RequestBody UpdateTaskRequest request) {
        return new Response<>(taskManagementService.updateTasks(request));
    }

    @PostMapping("/assign-by-ref")
    public Response<String> assignByReference(@RequestBody AssignByReferenceRequest request) {
        return new Response<>(taskManagementService.assignByReference(request));
    }

    @PostMapping("/fetch-by-date/v2")
    public Response<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest request) {
        return new Response<>(taskManagementService.fetchTasksByDate(request));
    }

    @GetMapping("/all")
    public Response<List<TaskManagementDto>> getAllTasks() {
        return new Response<>(taskManagementService.getAllTasks());
    }


    /**
     * Update priority of given tasks
     * @param request UpdatePriorityRequest with task IDs and new priority
     * @return Status message
     */
    @PostMapping("/update-priority")
    public Response<String> updatePriority(@RequestBody UpdateTaskPriorityRequest request) {
        taskManagementService.updateTaskPriority(request);
        return new Response<>("Priority updated successfully for selected tasks.");
    }


    /**
     * Fetch tasks of a specific priority
     * @param priority Priority (HIGH, MEDIUM, LOW)
     * @return List of TaskManagementDto with that priority
     */
    @GetMapping("/priority/{priority}")
    public Response<List<TaskManagementDto>> getTasksByPriority(@PathVariable Priority priority) {
        return new Response<>(taskManagementService.getTasksByPriority(priority));
    }

    @PostMapping("/{id}/comments")
    public Response<String> addComment(@PathVariable Long id, @RequestBody TaskComment comment) {
        return new Response<>(taskManagementService.addComment(id, comment));
    }

    @GetMapping("/{id}/details")
    public Response<TaskManagementDto> getTaskWithHistory(@PathVariable Long id) {
        return new Response<>(taskManagementService.getTaskById(id));
    }





}
