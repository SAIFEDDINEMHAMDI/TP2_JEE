package com.example.swift_mx_mt.repository.param;


import com.example.swift_mx_mt.models.param.Sc_mapping;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface Sc_mappingRepositry extends JpaRepository<Sc_mapping, Long> {

	 Optional<Sc_mapping> findByPathAndTagAndOrdre(String tag, String ordre, Long id);

    Optional<Sc_mapping> findByPathAndMsgType(String path, String msgType);
    Optional<Sc_mapping> findByPathAndMsgTypeAndFunctionIsNotNull(String path, String msgType);

    List<Sc_mapping> findByMsgTypeAndTagAndFunctionIsNotNull(String msgType, String tag);

    Optional<Sc_mapping> findByTagStartingWithAndPath(String tag, String startingWith);

    Sc_mapping findByAttributAndMsgTypeAndTag(String attr, String msg, String tag);
}
