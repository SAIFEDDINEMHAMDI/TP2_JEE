package com.example.swift_mx_mt.services;

import java.nio.file.Files;
import java.nio.file.Path;

import org.springframework.stereotype.Component;

@Component
public class MtFileStability {
	
	 public boolean isStable(Path file, long intervalMs) {
	        try {
	            long sizeBefore = Files.size(file);
	            Thread.sleep(intervalMs);
	            long sizeAfter = Files.size(file);
	            return sizeBefore == sizeAfter;
	        } catch (Exception e) {
	            e.printStackTrace();
	            return false;
	        }
	    }

}
