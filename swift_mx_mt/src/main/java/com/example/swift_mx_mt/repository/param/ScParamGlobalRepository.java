package com.example.swift_mx_mt.repository.param;

import java.util.Optional;

import com.example.swift_mx_mt.models.param.ScParamGlobal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;


public interface ScParamGlobalRepository extends JpaRepository<ScParamGlobal, Long>{
	
	Optional<ScParamGlobal> findByElementName(String elementName);

}
