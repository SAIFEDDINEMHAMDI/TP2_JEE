package com.example.swifv2.repositrory.mt;

import com.example.swifv2.models.mt.Sc_Mt_File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;


public interface ScMtFileRepository extends JpaRepository<Sc_Mt_File, Long> {
	Optional<Sc_Mt_File> findByDetectId(Long detectId);
}
