package com.example.swifv2.repositrory.param;

import com.example.swifv2.models.param.ScParamGlobal;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScParamGlobalRepository extends JpaRepository<ScParamGlobal, Long>{
	
	Optional<ScParamGlobal> findByElementName(String elementName);

}
