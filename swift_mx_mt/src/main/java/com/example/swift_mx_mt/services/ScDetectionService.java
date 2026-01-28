package com.example.swift_mx_mt.services;

import com.example.swift_mx_mt.models.param.FileTask;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.repository.param.ScDetectionFileRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class ScDetectionService {

    private final ScDetectionFileRepository detectionFileRepository;

    public ScDetectionService(ScDetectionFileRepository detectionFileRepository) {
        this.detectionFileRepository = detectionFileRepository;
    }

    @Transactional
    public ScDetectionFile createOrUpdate(Path filePath, String status, String currentTask) {
        try {
            return detectionFileRepository.findByFilePath(filePath.toString())
                    .map(file -> {
                        System.out.println("[createOrUpdate] File already exists, updating...");
                        return updateStatus(file, status, currentTask);
                    })
                    .orElseGet(() -> {
                        System.out.println("[createOrUpdate] New file, creating...");
                        return createNewFile(filePath, status, currentTask);
                    });
        } catch (Exception e) {
            System.err.println("[createOrUpdate] Error: " + e.getMessage());
            throw new RuntimeException("createOrUpdate failed for file: " + filePath, e);
        }
    }

    private ScDetectionFile updateStatus(ScDetectionFile file, String status, String currentTask) {
        try {
            System.out.println("[updateStatus] BEFORE: status=" + file.getStatus() + ", task=" + file.getCurrentTask());

            if (status != null && !status.isBlank()) {
                file.setStatus(status);
            }
            if (currentTask != null && !currentTask.isBlank()) {
                file.setCurrentTask(currentTask);
            }
            file.setUpdatedAt(LocalDateTime.now());

            if (file.getFilePath() != null) {
                try {
                    file.setSize(Path.of(file.getFilePath()).toFile().length());
                } catch (Exception ex) {
                    System.err.println("[updateStatus] Unable to set file size: " + ex.getMessage());
                    // Optionnel: continuer ou relancer l'exception selon la criticité
                }
            }
            System.out.println("[updateStatus] AFTER: status=" + file.getStatus() + ", task=" + file.getCurrentTask());

            return detectionFileRepository.save(file);
        } catch (Exception e) {
            System.err.println("[updateStatus] Error: " + e.getMessage());
            throw new RuntimeException("updateStatus failed for file ID: " + file.getId(), e);
        }
    }

    private ScDetectionFile createNewFile(Path path, String status, String currentTask) {
        try {
            ScDetectionFile file = new ScDetectionFile();
            file.setFilename(path.getFileName().toString());
            file.setFilePath(path.toString());
            try {
                file.setSize(path.toFile().length());
            } catch (Exception ex) {
                System.err.println("[createNewFile] Unable to set file size: " + ex.getMessage());
                file.setSize(0L);
            }
            file.setStatus(status);
            file.setCurrentTask(currentTask);
            LocalDateTime now = LocalDateTime.now();
            file.setCreatedAt(now);
            file.setUpdatedAt(now);
            return detectionFileRepository.save(file);
        } catch (Exception e) {
            System.err.println("[createNewFile] Error: " + e.getMessage());
            throw new RuntimeException("createNewFile failed for path: " + path, e);
        }
    }

    public ScDetectionFile getById(Long id) {
        try {
            return detectionFileRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("File not found: " + id));
        } catch (Exception e) {
            System.err.println("[getById] Error: " + e.getMessage());
            throw new RuntimeException("getById failed for ID: " + id, e);
        }
    }

    @Transactional
    public void updateTaskStatus(FileTask task) {
        try {
            detectionFileRepository.findById(task.getDetectionFileId())
                    .ifPresentOrElse(dbFile -> {
                        dbFile.setStatus(task.getCurrentStage());
                        dbFile.setCurrentTask("COMPLETED");
                        dbFile.setUpdatedAt(LocalDateTime.now());
                        detectionFileRepository.save(dbFile);
                    }, () -> {
                        throw new IllegalStateException("Fichier introuvable en base avec ID : " + task.getDetectionFileId());
                    });
        } catch (Exception e) {
            System.err.println("[updateTaskStatus] Error: " + e.getMessage());
            throw new RuntimeException("updateTaskStatus failed for FileTask: " + task, e);
        }
    }

    @Transactional
    public boolean lockFileForDetection(Path filePath) {
        try {
            Optional<ScDetectionFile> existing = detectionFileRepository.findByFilePath(filePath.toString());
            if (existing.isPresent()) {
                ScDetectionFile file = existing.get();
                System.out.println("[lockFileForDetection] FOUND status=" + file.getStatus() + ", task=" + file.getCurrentTask());

                // ⚠️ Ne pas locker si le fichier n'est pas NEW
                if (!"NEW".equalsIgnoreCase(file.getStatus())) {
                    System.out.println("[lockFileForDetection] Skip lock, already treated: " + filePath);
                    return false;
                }

                // ⚠️ Ne pas locker si déjà en cours
                if ("PROGRESS".equalsIgnoreCase(file.getCurrentTask())) {
                    System.out.println("[lockFileForDetection] Already locked: " + filePath);
                    return false;
                }

                file.setCurrentTask("PROGRESS");
                file.setUpdatedAt(LocalDateTime.now());
                detectionFileRepository.save(file);
                System.out.println("[lockFileForDetection] Locked existing NEW file: " + filePath);
            } else {
                // 🆕 Nouveau fichier → insertion avec PROGRESS
                ScDetectionFile file = new ScDetectionFile();
                file.setFilename(filePath.getFileName().toString());
                file.setFilePath(filePath.toString());
                try {
                    file.setSize(filePath.toFile().length());
                } catch (Exception ex) {
                    System.err.println("[lockFileForDetection] Unable to set file size: " + ex.getMessage());
                    file.setSize(0L);
                }
                file.setStatus("NEW");
                file.setCurrentTask("PROGRESS");
                LocalDateTime now = LocalDateTime.now();
                file.setCreatedAt(now);
                file.setUpdatedAt(now);
                detectionFileRepository.save(file);
                System.out.println("[lockFileForDetection] New file inserted with PROGRESS: " + filePath);
            }
            return true;
        } catch (Exception e) {
            System.err.println("[lockFileForDetection] Error: " + e.getMessage());
            throw new RuntimeException("lockFileForDetection failed for file: " + filePath, e);
        }
    }

    @Transactional
    public void markFileAsDetected(Path filePath) {
        try {
            detectionFileRepository.findByFilePath(filePath.toString()).ifPresent(file -> {
                try {
                    file.setSize(filePath.toFile().length());
                } catch (Exception ex) {
                    System.err.println("[markFileAsDetected] Unable to set file size: " + ex.getMessage());
                }
                file.setStatus("DETECTED");
                file.setCurrentTask("COMPLETED");
                file.setUpdatedAt(LocalDateTime.now());
                detectionFileRepository.save(file);
            });
        } catch (Exception e) {
            System.err.println("[markFileAsDetected] Error: " + e.getMessage());
            throw new RuntimeException("markFileAsDetected failed for file: " + filePath, e);
        }
    }

    public ScDetectionFile getByFilePath(String path) {
        try {
            return detectionFileRepository.findByFilePath(path)
                    .orElseThrow(() -> new RuntimeException("File not found with path: " + path));
        } catch (Exception e) {
            System.err.println("[getByFilePath] Error: " + e.getMessage());
            throw new RuntimeException("getByFilePath failed for path: " + path, e);
        }
    }
	
    public Optional<ScDetectionFile> findByFileNameAndFilePath(String filename, String filePath) {
        try {
            List<ScDetectionFile> files = detectionFileRepository.findByFilenameAndFilePath(filename, filePath);
            return files.stream().findFirst(); // retourne Optional<ScDetectionFile>
        } catch (Exception e) {
            System.err.println("[findByFileNameAndFilePath] Error: " + e.getMessage());
            return Optional.empty();
        }
    }
	 
    
    public ScDetectionFile insertNewFile(Path file) {
        String filePath = file.toAbsolutePath().toString();
        String filename = file.getFileName().toString();

        ScDetectionFile record = new ScDetectionFile();
        record.setFilename(filename);
        record.setFilePath(filePath);
        record.setStatus("NEW");
        record.setCurrentTask("PROGRESS");
        record.setCreatedAt(LocalDateTime.now());
      
        return detectionFileRepository.save(record);
    }

    @Transactional
    public List<ScDetectionFile> fetchAndLockFilesForProcessing() {
        try {
            List<ScDetectionFile> readyFiles = detectionFileRepository.findByStatusAndCurrentTask("MT_PARSED", "COMPLETED");
            for (ScDetectionFile file : readyFiles) {
                file.setCurrentTask("IN_PROGRESS");
                file.setUpdatedAt(LocalDateTime.now());
            }
            detectionFileRepository.saveAll(readyFiles);
            return readyFiles;
        } catch (Exception e) {
            System.err.println("[fetchAndLockFilesForProcessing] Error: " + e.getMessage());
            throw new RuntimeException("fetchAndLockFilesForProcessing failed", e);
        }
    }
}
