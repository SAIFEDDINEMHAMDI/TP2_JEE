package com.example.swift_mx_mt.repository.mx;

import java.util.Optional;

import com.example.swift_mx_mt.models.mx.Sc_Mx_File;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ScMxFileRepository extends JpaRepository<Sc_Mx_File, Long> {
	Optional<Sc_Mx_File> findByDetectId(Long detectId);
}
