package com.example.swift_mx_mt.supervisor.masters;

import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.example.swift_mx_mt.config.FileWatcherConfig;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.services.MtTaskQueue;
import com.example.swift_mx_mt.services.ScDetectionService;
import org.springframework.stereotype.Service;


@Service
public class Master1FileWatcher {
    private final FileWatcherConfig config;
    private final ScheduledExecutorService fileWatcherPool;
    private final ScDetectionService scDetectionService;
    private final MtTaskQueue taskQueue;
    private boolean isRunning = false;

    public Master1FileWatcher(FileWatcherConfig config, ScheduledExecutorService fileWatcherPool, ScDetectionService scDetectionService, MtTaskQueue taskQueue) {
        this.config = config;
        this.fileWatcherPool = fileWatcherPool;
        this.scDetectionService = scDetectionService;
        this.taskQueue = taskQueue;
    }
    
    public boolean isAlive() {
        return isRunning;
    }

    public void restart() {
        System.out.println("Redémarrage de Master1...");
        start(); // relancer le fileWatcher
    }


    public void start() {
    	
    	 if (isRunning) return; // évite les doubles appels
    	    isRunning = true;
    	    System.out.println("***Start Master1 - File Detection***");
       

        List<Path> inputDirs = config.getInputDirs();
        if (inputDirs == null || inputDirs.isEmpty()) {
            throw new IllegalStateException("inputDirs is not configured in application.properties");
        }

        for (Path dir : inputDirs) {
            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
                for (Path file : stream) {
                    String filename = file.getFileName().toString();
                    String filePath = file.toAbsolutePath().toString();
                    System.out.println("Fichier détecté : " + filename);

                    // Vérifie s’il existe en base selon fileName ET filePath
                    Optional<ScDetectionFile> optional = scDetectionService.findByFileNameAndFilePath(filename,
                            filePath);
                    ScDetectionFile existingFile = optional.orElse(null);

                    if (existingFile == null) {

                        boolean isLocked = scDetectionService.lockFileForDetection(file);
                        if (!isLocked) {
                            System.out.println("Fichier déjà verrouillé ou non éligible : " + filename);
                            continue;
                        }

                        ScDetectionFile dbFile = scDetectionService.getByFilePath(filePath);
                        taskQueue.add(dbFile);
                        System.out.println("Fichier ajouté à la queue : " + filename);

                    } else {

                        System.out.println("Fichier ignoré (déjà traité ou en cours) : " + file.getFileName()
                                + " | Statut actuel : " + existingFile.getStatus());
                        continue;

                    }

                }
            } catch (IOException e) {
                System.err.println("[Master1] Erreur lors de la lecture du dossier : " + e.getMessage());
                e.printStackTrace();
            }
        }

//        inputDirs.forEach(dir -> fileWatcherPool.scheduleAtFixedRate(() -> {
//            try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir)) {
//                for (Path file : stream) {
//                    String filename = file.getFileName().toString();
//                    String filePath = file.toAbsolutePath().toString();
//                    System.out.println("Fichier détecté : " + filename);
//
//                 // Vérifie s’il existe en base selon fileName ET filePath
//                    Optional<ScDetectionFile> optional = scDetectionService.findByFileNameAndFilePath(filename, filePath);
//                    ScDetectionFile existingFile = optional.orElse(null);
//
//                    if (existingFile == null) {
//
//                    	boolean isLocked = scDetectionService.lockFileForDetection(file);
//                        if (!isLocked) {
//                            System.out.println("Fichier déjà verrouillé ou non éligible : " + filename);
//                            continue;
//                        }
//
//                        ScDetectionFile dbFile = scDetectionService.getByFilePath(filePath);
//                        taskQueue.add(dbFile);
//                        System.out.println("Fichier ajouté à la queue : " + filename);
//
//                    } else {
//
//                    	System.out.println("Fichier ignoré (déjà traité ou en cours) : " + file.getFileName() +
//                                " | Statut actuel : " + existingFile.getStatus());
//             continue;
//
//
//                    }
//
//
//                }
//            } catch (IOException e) {
//                System.err.println("[Master1] Erreur lors de la lecture du dossier : " + e.getMessage());
//                e.printStackTrace();
//            }
//        }, 0, config.getPollingIntervalMs(), TimeUnit.MILLISECONDS));
    }
}
