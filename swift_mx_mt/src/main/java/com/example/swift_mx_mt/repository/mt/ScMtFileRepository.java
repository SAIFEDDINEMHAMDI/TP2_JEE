package com.example.swift_mx_mt.repository.mt;

import java.util.Optional;

import com.example.swift_mx_mt.models.mt.Sc_Mt_File;
import org.springframework.data.jpa.repository.JpaRepository;



public interface ScMtFileRepository extends JpaRepository<Sc_Mt_File, Long> {
	Optional<Sc_Mt_File> findByDetectId(Long detectId);
}
