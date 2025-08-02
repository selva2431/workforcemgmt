package com.railse.hiring.workforcemgmt.service.impl;

import com.railse.hiring.workforcemgmt.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcemgmt.dto.*;
import com.railse.hiring.workforcemgmt.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcemgmt.model.TaskActivity;
import com.railse.hiring.workforcemgmt.model.TaskComment;
import com.railse.hiring.workforcemgmt.model.TaskManagement;
import com.railse.hiring.workforcemgmt.model.enums.Task;
import com.railse.hiring.workforcemgmt.model.enums.TaskStatus;
import com.railse.hiring.workforcemgmt.model.enums.Priority;
import com.railse.hiring.workforcemgmt.repository.TaskRepository;
import com.railse.hiring.workforcemgmt.service.TaskManagementService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TaskManagementServiceImpl implements TaskManagementService {

    private final TaskRepository taskRepository;
    private final ITaskManagementMapper taskMapper;

    public TaskManagementServiceImpl(TaskRepository taskRepository,
                                     ITaskManagementMapper taskMapper) {
        this.taskRepository = taskRepository;
        this.taskMapper = taskMapper;
    }

    @Override
    public TaskManagementDto findTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }


    @Override
    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(item.getReferenceId());
            newTask.setReferenceType(item.getReferenceType());
            newTask.setTask(item.getTask());
            newTask.setAssigneeId(item.getAssigneeId());
            newTask.setPriority(item.getPriority());
            newTask.setTaskDeadlineTime(item.getTaskDeadlineTime());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("New task created.");
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {
        List<TaskManagement> updatedTasks = new ArrayList<>();
        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {
            TaskManagement task = taskRepository.findById(item.getTaskId())
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));
            if (item.getTaskStatus() != null) {
                task.setStatus(item.getTaskStatus());
            }
            if (item.getDescription() != null) {
                task.setDescription(item.getDescription());
            }
            updatedTasks.add(taskRepository.save(task));
        }
        return taskMapper.modelListToDtoList(updatedTasks);
    }

    @Override
    public String assignByReference(AssignByReferenceRequest request) {
        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());
        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(
                request.getReferenceId(), request.getReferenceType());

        for (Task taskType : applicableTasks) {
            List<TaskManagement> tasksOfType = existingTasks.stream()
                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)
                    .collect(Collectors.toList());

            // Cancel all existing incomplete tasks of this type
            for (TaskManagement oldTask : tasksOfType) {
                oldTask.setStatus(TaskStatus.CANCELLED);
                taskRepository.save(oldTask);
            }

            // Create a new task for the new assignee
            TaskManagement newTask = new TaskManagement();
            newTask.setReferenceId(request.getReferenceId());
            newTask.setReferenceType(request.getReferenceType());
            newTask.setTask(taskType);
            newTask.setAssigneeId(request.getAssigneeId());
            newTask.setStatus(TaskStatus.ASSIGNED);
            newTask.setDescription("Reassigned to user " + request.getAssigneeId());
            newTask.setTaskDeadlineTime(System.currentTimeMillis() + 86400000); // 1 day later
            newTask.setPriority(Priority.MEDIUM);
            taskRepository.save(newTask);
        }

        return "Tasks reassigned successfully for reference " + request.getReferenceId();
    }

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        long start = request.getStartDate();
        long end = request.getEndDate();

        List<Long> assigneeIds = request.getAssigneeIds();

        List<TaskManagement> allTasks = taskRepository.findByAssigneeIdIn(assigneeIds);

        List<TaskManagement> filteredTasks = allTasks.stream()
                .filter(task ->
                        task.getStatus() != TaskStatus.CANCELLED && //Exclude cancelled
                                (
                                        // 1. Task deadline in the given range
                                        (task.getTaskDeadlineTime() >= start && task.getTaskDeadlineTime() <= end)

                                                // Feature 1 Enhancement - Task deadline before start but still active (ASSIGNED or STARTED)
                                                || (task.getTaskDeadlineTime() < start &&
                                                (task.getStatus() == TaskStatus.ASSIGNED || task.getStatus() == TaskStatus.STARTED))
                                )
                )
                .toList();

        return taskMapper.modelListToDtoList(filteredTasks);
    }


    @Override
    public List<TaskManagementDto> getAllTasks() {
        List<TaskManagement> tasks = taskRepository.findAll();
        return tasks.stream()
                .map(taskMapper::modelToDto)
                .collect(Collectors.toList());
    }


    @Override
    public void updateTaskPriority(UpdateTaskPriorityRequest request) {
        for (Long taskId : request.getTaskIds()) {
            TaskManagement task = taskRepository.findById(taskId)
                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
            task.setPriority(request.getNewPriority());
            taskRepository.save(task);
        }



    }

    @Override
    public List<TaskManagementDto> getTasksByPriority(Priority priority) {
        List<TaskManagement> tasks = taskRepository.findByPriority(priority);
        return taskMapper.modelListToDtoList(tasks);
    }

    @Override
    public String addComment(Long taskId, TaskComment comment) {
        comment.setTaskId(taskId);
        comment.setTimestamp(System.currentTimeMillis());
        taskRepository.addComment(comment);

        TaskActivity activity = new TaskActivity();
        activity.setTaskId(taskId);
        activity.setAction(comment.getComment());
        activity.setPerformedBy(comment.getAuthor());
        activity.setTimestamp(System.currentTimeMillis());
        taskRepository.logActivity(activity);

        return "Comment added and activity logged.";
    }

    @Override
    public TaskManagementDto getTaskById(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        TaskManagementDto dto = taskMapper.modelToDto(task);

        // Sorted comments by timestamp - chronologically
        List<TaskComment> sortedComments = taskRepository.getCommentsByTaskId(id)
                .stream()
                .sorted(Comparator.comparing(TaskComment::getTimestamp))
                .collect(Collectors.toList());

        // Sorted activity logs by timestamp - chronologically
        List<TaskActivity> sortedActivities = taskRepository.getActivityLogsByTaskId(id)
                .stream()
                .sorted(Comparator.comparing(TaskActivity::getTimestamp))
                .collect(Collectors.toList());

        dto.setComments(sortedComments);
        dto.setActivityLogs(sortedActivities);

        return dto;
    }




}
