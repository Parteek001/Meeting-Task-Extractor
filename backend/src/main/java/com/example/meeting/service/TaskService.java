package com.example.meeting.service;

import com.example.meeting.model.Task;
import com.example.meeting.model.Transcript;
import com.example.meeting.repository.TaskRepository;
import com.example.meeting.repository.TranscriptRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final TranscriptRepository transcriptRepository;

    public TaskService(TaskRepository taskRepository, TranscriptRepository transcriptRepository) {
        this.taskRepository = taskRepository;
        this.transcriptRepository = transcriptRepository;
    }

    public Task save(Task t) { return taskRepository.save(t); }

    public List<Task> findAll() { return taskRepository.findAll(); }

    public List<Task> getTasksByTranscriptId(Long transcriptId) {
        return taskRepository.findByTranscriptId(transcriptId);
    }

    public Transcript getTranscriptById(Long transcriptId) {
        return transcriptRepository.findById(transcriptId)
                .orElseThrow(() -> new RuntimeException("Transcript not found: " + transcriptId));
    }
}
