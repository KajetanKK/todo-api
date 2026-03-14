package com.example.todo.service;

import com.example.todo.dto.TaskRequest;
import com.example.todo.dto.TaskResponse;
import com.example.todo.exception.TaskNotFoundException;
import com.example.todo.model.Task;
import com.example.todo.model.TaskStatus;
import com.example.todo.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceImplTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskServiceImpl taskService;

    private Task sampleTask;
    private TaskRequest sampleRequest;

    @BeforeEach
    void setUp() {
        sampleTask = Task.builder()
                .id(1L).title("Test Task").description("Test description")
                .status(TaskStatus.NEW).createdAt(LocalDateTime.now()).build();

        sampleRequest = new TaskRequest("Test Task", "Test description", TaskStatus.NEW);
    }

    @Test
    @DisplayName("createTask – should save and return TaskResponse")
    void createTask_shouldReturnCreatedTask() {
        when(taskRepository.save(any(Task.class))).thenReturn(sampleTask);
        TaskResponse result = taskService.createTask(sampleRequest);
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getTitle()).isEqualTo("Test Task");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.NEW);
        verify(taskRepository, times(1)).save(any(Task.class));
    }

    @Test
    @DisplayName("getAllTasks – should return list of TaskResponses")
    void getAllTasks_shouldReturnList() {
        Task second = Task.builder().id(2L).title("Second").status(TaskStatus.IN_PROGRESS).createdAt(LocalDateTime.now()).build();
        when(taskRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of(sampleTask, second));
        List<TaskResponse> result = taskService.getAllTasks();
        assertThat(result).hasSize(2);
    }

    @Test
    @DisplayName("getAllTasks – should return empty list when no tasks exist")
    void getAllTasks_shouldReturnEmptyList() {
        when(taskRepository.findAllByOrderByCreatedAtDesc()).thenReturn(List.of());
        assertThat(taskService.getAllTasks()).isEmpty();
    }

    @Test
    @DisplayName("getTaskById – should return task when found")
    void getTaskById_shouldReturnTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        TaskResponse result = taskService.getTaskById(1L);
        assertThat(result.getId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("getTaskById – should throw TaskNotFoundException when not found")
    void getTaskById_shouldThrowWhenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.getTaskById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    @DisplayName("updateTask – should update and return updated TaskResponse")
    void updateTask_shouldReturnUpdatedTask() {
        TaskRequest updateRequest = new TaskRequest("Updated", "New desc", TaskStatus.DONE);
        Task updatedTask = Task.builder().id(1L).title("Updated").description("New desc")
                .status(TaskStatus.DONE).createdAt(sampleTask.getCreatedAt()).build();
        when(taskRepository.findById(1L)).thenReturn(Optional.of(sampleTask));
        when(taskRepository.save(any(Task.class))).thenReturn(updatedTask);
        TaskResponse result = taskService.updateTask(1L, updateRequest);
        assertThat(result.getTitle()).isEqualTo("Updated");
        assertThat(result.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    @DisplayName("updateTask – should throw TaskNotFoundException when task not found")
    void updateTask_shouldThrowWhenNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> taskService.updateTask(99L, sampleRequest))
                .isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).save(any());
    }

    @Test
    @DisplayName("deleteTask – should delete task when it exists")
    void deleteTask_shouldDeleteSuccessfully() {
        when(taskRepository.existsById(1L)).thenReturn(true);
        taskService.deleteTask(1L);
        verify(taskRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("deleteTask – should throw TaskNotFoundException when task not found")
    void deleteTask_shouldThrowWhenNotFound() {
        when(taskRepository.existsById(99L)).thenReturn(false);
        assertThatThrownBy(() -> taskService.deleteTask(99L))
                .isInstanceOf(TaskNotFoundException.class);
        verify(taskRepository, never()).deleteById(any());
    }
}
