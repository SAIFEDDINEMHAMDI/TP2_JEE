package com.example.swift_mx_mt.repository.param;

import java.util.List;
import java.util.Optional;

import com.example.swift_mx_mt.models.param.ScDetectionFile;
import org.springframework.data.jpa.repository.JpaRepository;
//import org.springframework.data.jpa.repository.Modifying;
//import org.springframework.data.jpa.repository.Query;
//import org.springframework.data.repository.query.Param;

public interface ScDetectionFileRepository extends JpaRepository<ScDetectionFile, Long> {

	//Optional<ScDetectionFile> findByFilenameAndFilePath(String fileName, String filePath);
	List<ScDetectionFile> findByFilenameAndFilePath(String filename, String filePath);

	List<ScDetectionFile> findByStatusAndCurrentTask(String status, String currentTask);

	Optional<ScDetectionFile> findByFilePath(String path);


}
