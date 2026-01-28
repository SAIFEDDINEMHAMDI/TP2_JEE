package com.example.swifv2.repositrory.param;


import com.example.swifv2.models.param.ScMappingDirectory;
import org.springframework.data.jpa.repository.JpaRepository;


public interface ScMappingDirectoryRepository extends JpaRepository<ScMappingDirectory, Long>{
	
	//Optional<ScMappingDirectory>findByRepIn(String repIn);
//	List<ScMappingDirectory>    findByRepIn(String repIn);
}
