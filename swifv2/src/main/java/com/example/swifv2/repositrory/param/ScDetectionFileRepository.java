package com.example.swifv2.repositrory.param;

import com.example.swifv2.models.param.ScDetectionFile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ScDetectionFileRepository extends JpaRepository<com.example.swifv2.models.param.ScDetectionFile, Long> {

	List<ScDetectionFile> findByFilenameAndFilePath(String filename, String filePath);

	List<ScDetectionFile> findByStatusAndCurrentTask(String status, String currentTask);

	Optional<ScDetectionFile> findByFilePath(String path);


}
