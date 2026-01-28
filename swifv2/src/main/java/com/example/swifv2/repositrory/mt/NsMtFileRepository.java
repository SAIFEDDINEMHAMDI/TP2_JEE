package com.example.swifv2.repositrory.mt;


import com.example.swifv2.models.mt.Ns_Mt_File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface NsMtFileRepository extends JpaRepository<Ns_Mt_File, Long>  {
	Optional<Ns_Mt_File> findByDetectId(Long detectId);
}
