package com.example.swifv2.repositrory.mx;


import com.example.swifv2.models.mx.Sc_Mx_File;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScMxFileRepository extends JpaRepository<Sc_Mx_File, Long> {

	Optional<Sc_Mx_File> findByDetectId(Long detectId);

    Sc_Mx_File findByUetr(String uetr);
}
