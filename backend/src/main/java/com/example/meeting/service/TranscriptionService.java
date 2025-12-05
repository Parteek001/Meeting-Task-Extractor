package com.example.meeting.service;

import com.example.meeting.model.Transcript;
import com.example.meeting.repository.TranscriptRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;

@Service
public class TranscriptionService {

    private final ObjectMapper mapper = new ObjectMapper();
    private final TranscriptRepository transcriptRepository;
    private final ResourceLoader resourceLoader;

    public TranscriptionService(TranscriptRepository transcriptRepository, ResourceLoader resourceLoader) {
        this.transcriptRepository = transcriptRepository;
        this.resourceLoader = resourceLoader;
    }

    /**
     * If transcriptText != null -> save transcript directly.
     * Else will call local transcribe.py (whisper) using classpath resource
     */
    public Transcript transcribeAndSave(byte[] fileBytes, String originalFilename) throws Exception {

        // 1️⃣ Save to temp file
        Path tmp = Files.createTempFile("meeting-", "-" + originalFilename);
        Files.write(tmp, fileBytes);

        String audioPath = tmp.toAbsolutePath().toString();

        // 2️⃣ Load python script from resources
        String scriptPath = new ClassPathResource("stt/transcribe.py")
                .getFile()
                .getAbsolutePath();

        // 3️⃣ Run Python Whisper script
        ProcessBuilder pb = new ProcessBuilder("python", scriptPath, audioPath);
        pb.redirectErrorStream(true);
        Process process = pb.start();

        StringBuilder out = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                out.append(line);
            }
        }

        int exit = process.waitFor();
        if (exit != 0) {
            throw new RuntimeException("Transcription script failed. Output: " + out);
        }

        // 4️⃣ Parse JSON output
        JsonNode node = mapper.readTree(out.toString());
        String text = node.has("text") ? node.get("text").asText() : "";

        // 5️⃣ Save transcript
        Transcript saved = transcriptRepository.save(new Transcript(text, originalFilename));

        // 6️⃣ Cleanup
        Files.deleteIfExists(tmp);

        return saved;
    }

}
