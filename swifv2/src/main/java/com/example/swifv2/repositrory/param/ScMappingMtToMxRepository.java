package com.example.swifv2.repositrory.param;


import com.example.swifv2.models.param.ScMappingMtToMx;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ScMappingMtToMxRepository extends JpaRepository<ScMappingMtToMx, Long >{
	
	//List<ScMappingMtToMx> findByMtTypeAndMtTag(String mtType, String mtTag);
	List<ScMappingMtToMx> findByMtTypeAndMtTag(String mtType, String mtTag);
	List<ScMappingMtToMx> findByConvFunc(String convFunc);
}
