package com.example.swifv2.services;

import org.springframework.stereotype.Component;

import java.nio.file.Files;
import java.nio.file.Path;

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
