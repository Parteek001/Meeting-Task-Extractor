package com.example.meeting.repository;

import com.example.meeting.model.Task;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

	List<Task> findByTranscriptId(Long transcriptId);
}
