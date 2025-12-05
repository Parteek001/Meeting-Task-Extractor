package com.example.meeting.controller;

import com.example.meeting.model.Task;
import com.example.meeting.model.TeamMember;
import com.example.meeting.model.Transcript;
import com.example.meeting.service.TaskExtractionService;
import com.example.meeting.service.TaskService;
import com.example.meeting.service.TranscriptionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/meeting")
@CrossOrigin(origins = "http://localhost:3000")
public class MeetingController {

    private final TranscriptionService transcriptionService;
    private final TaskExtractionService extractionService;
    private final TaskService taskService;
    private final ObjectMapper mapper = new ObjectMapper();

    public MeetingController(
            TranscriptionService transcriptionService,
            TaskExtractionService extractionService,
            TaskService taskService
    ) {
        this.transcriptionService = transcriptionService;
        this.extractionService = extractionService;
        this.taskService = taskService;
    }

    @PostMapping("/process")
    public ResponseEntity<?> processMeeting(
            @RequestParam("audio") MultipartFile audioFile,
            @RequestParam(value = "teamMembers", required = false) String teamMembersJson,
            @RequestParam(value = "teamFile", required = false) MultipartFile teamFile
    ) {
        try {

            if (teamFile != null && !teamFile.isEmpty()) {
                teamMembersJson = new String(teamFile.getBytes(), StandardCharsets.UTF_8);
            }
            if (teamMembersJson == null || teamMembersJson.isBlank()) {
                return ResponseEntity.badRequest().body("Team member information missing!");
            }

            TeamMember[] members = mapper.readValue(teamMembersJson, TeamMember[].class);

            Transcript transcript = transcriptionService.transcribeAndSave(
                    audioFile.getBytes(),
                    audioFile.getOriginalFilename()
            );

            List<Task> tasks = extractionService.extractTasks(
                    transcript.getText(),
                    members
            );

            for (Task task : tasks) {
                task.setTranscriptId(transcript.getId());
                taskService.save(task);
            }

            return ResponseEntity.ok(
                    new MeetingResponse(
                            transcript.getId(),
                            transcript.getText(),
                            tasks
                    )
            );

        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.badRequest().body("Error: " + ex.getMessage());
        }
    }

    @GetMapping("/tasks")
    public List<Task> getAllTasks() {
        return taskService.findAll();
    }

    record MeetingResponse(Long transcriptId, String transcript, List<Task> tasks) {}
}
