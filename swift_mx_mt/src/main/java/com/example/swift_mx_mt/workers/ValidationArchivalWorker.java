package com.example.swift_mx_mt.workers;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;

import com.example.swift_mx_mt.models.mt.Sc_Mt_File;
import com.example.swift_mx_mt.models.mx.Sc_Mx_File;
import com.example.swift_mx_mt.models.param.FileTask;
import com.example.swift_mx_mt.models.param.ScConversion;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.repository.mt.ScMtFileRepository;
import com.example.swift_mx_mt.repository.mx.ScMxFileRepository;
import com.example.swift_mx_mt.repository.param.ScConversionRepository;
import com.example.swift_mx_mt.services.ScDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


import lombok.RequiredArgsConstructor;

@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class ValidationArchivalWorker {
    private static final Logger logger = LoggerFactory.getLogger(ValidationArchivalWorker.class);

	private final ScDetectionService scDetectionService;
	private final ScMxFileRepository mxFileRepo;
	private final ScMtFileRepository mtFileRepo;
	private final ScConversionRepository scConversionRepo;
	 public ValidationArchivalWorker (ScDetectionService scDetectionService, ScMxFileRepository mxFileRepo, ScMtFileRepository mtFileRepo, ScConversionRepository scConversionRepo) {
		 this.scDetectionService = scDetectionService;
		 this.mxFileRepo = mxFileRepo;
		 this.mtFileRepo = mtFileRepo;
		 this.scConversionRepo = scConversionRepo;
	}
	 
	 public void process(FileTask task) {
	        try {
	            // 1. Récupération du fichier depuis la base
	            ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
	           // Path filePath = Paths.get(dbFile.getFilePath(), dbFile.getFilename());
	            Path filePath = Paths.get(dbFile.getFilePath());
	            File file = filePath.toFile();

	            // 2. Parsing du fichier MT
	          //  Sc_Mt_File mtFile = mtService.processMtFile(file);

	            // 3. Sauvegarde en base
	          //  Sc_Mt_File savedFile = scMtFileRepository.save(mtFile);

	            // 4. Mise à jour du contexte
	            task.setCurrentStage("COMPLETED");
	            ScConversion Db_Conversion = new ScConversion();
	            Long detectId = dbFile.getId();
	            
	    		Sc_Mt_File mtfilee = mtFileRepo.findByDetectId(detectId)
					.orElseThrow(() -> new RuntimeException("Paramètre " + detectId + " non trouvé"));
	             
	    		Sc_Mx_File mxfilee = mxFileRepo.findByDetectId(detectId)
					.orElseThrow(() -> new RuntimeException("Paramètre " + detectId + " non trouvé"));
	    		
	    		
	            Db_Conversion.setAmount(mtfilee.getAmount());
	            Db_Conversion.setBicDe(mxfilee.getBicDe());
	            Db_Conversion.setBicEm(mxfilee.getBicEm());
	            Db_Conversion.setCurrency(mxfilee.getCurrency());
	            Db_Conversion.setCustomerAccount(mxfilee.getCustomerAccount());
	            Db_Conversion.setFilename(mxfilee.getFilename());
	            Db_Conversion.setMsgType(mxfilee.getMsgType());
	            Db_Conversion.setMtMsgOrig(mtfilee.getMsgOrig());
	            Db_Conversion.setMxMsgOrig(mxfilee.getMsgOrig());
	            Db_Conversion.setUetr(mxfilee.getUetr());
	            Db_Conversion.setSens("R");
	            Db_Conversion.setCreatedAt(LocalDate.now());
	            Db_Conversion.setTag71A(mxfilee.getTag71A());
	            Db_Conversion.setToConvert("Y");
	            //task.putContext("mtFileId", savedFile.getId());

	            logger.info("1-Db_Conversion"+  Db_Conversion);
	            
	            
	            
	        	Db_Conversion.setStatus("CONVERTED");
	        	scConversionRepo.save(Db_Conversion);
	        	
	        } catch (Exception e) {
	            task.setCurrentStage("MX_VALIDATION_FAILED");
	            task.putContext("error", e.getMessage());
	            ScConversion Db_Conversion = new ScConversion();


	            throw new RuntimeException("Erreur lors du parsing MT", e);
	        }
	    }
	
   
}
