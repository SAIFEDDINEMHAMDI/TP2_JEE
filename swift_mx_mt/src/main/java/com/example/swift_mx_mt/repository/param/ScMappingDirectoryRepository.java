package com.example.swift_mx_mt.repository.param;

import com.example.swift_mx_mt.models.param.Sc_Mapping_Directory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ScMappingDirectoryRepository extends JpaRepository<com.example.swift_mx_mt.models.param.Sc_Mapping_Directory, Long> {

    Optional<Sc_Mapping_Directory> findById(Long id);
    Optional<Sc_Mapping_Directory> findTopByOrderByIdAsc ();
    Optional<Sc_Mapping_Directory> findByRepInEquals(String repIn);
}
