package com.example.swift_mx_mt.services;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

import com.example.swift_mx_mt.models.param.ScDetectionFile;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class MtTaskQueue {

    private final BlockingQueue<ScDetectionFile> queue = new LinkedBlockingQueue<>();

    // Statuts qui ne doivent **jamais** être ajoutés à la queue
    private static final Set<String> EXCLUDED_STATUSES = Set.of(
        "COMPLETED",
        "MX_VALIDATION_FAILED",
        "MX_GENERATED_FAILED",
        "MT_PARSING_FAILED"
    );

    /**
     * Ajoute un fichier à la queue si son statut est valide.
     */
    public void add(ScDetectionFile file) {
        if (file == null) {
        	
        	if (isFinalStatus(file.getStatus())) {
        	    System.out.println("⏭️ Ignoré car statut final : " + file.getFilePath() + " - Status=" + file.getStatus());
        	    return;
        	}
        	
            System.out.println("⚠️ Tentative d'ajouter un fichier null à la queue.");
            return;
        }

        if (isFinalStatus(file.getStatus())) {
            System.out.println("⏭️ Fichier ignoré (statut final) : " + file.getFilePath() + " - Status=" + file.getStatus());
            return;
        }

        System.out.println("📥 Fichier ajouté à la queue : " + file.getFilePath() + " - Status=" + file.getStatus());
        queue.offer(file);
    }

    /**
     * Récupère un fichier à traiter (bloque si vide).
     */
    public ScDetectionFile take() throws InterruptedException {
        return queue.take();
    }

    /**
     * Vérifie si la queue est vide.
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }

    /**
     * Vérifie si le statut est un statut final.
     */
    private boolean isFinalStatus(String status) {
        return status == null || EXCLUDED_STATUSES.contains(status);
    }
    // monotoring
    public List<ScDetectionFile> getAll() {
        return new ArrayList<>(queue); // queue = PriorityBlockingQueue
    }
    
    public int size() {
        return queue.size();
    }
}
