package com.example.swifv2.workers;

import com.example.swifv2.models.mt.Sc_Mt_File;
import com.example.swifv2.models.mx.Sc_Mx_File;
import com.example.swifv2.models.param.FileTask;
import com.example.swifv2.models.param.ScConversion;
import com.example.swifv2.models.param.ScDetectionFile;
import com.example.swifv2.repositrory.mt.ScMtFileRepository;
import com.example.swifv2.repositrory.mx.ScMxFileRepository;
import com.example.swifv2.repositrory.param.ScConversionRepository;
import com.example.swifv2.services.ScDetectionService;
import com.example.swifv2.services.ValidationXmlService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

@Service
//@RequiredArgsConstructor
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class ValidationArchivalWorker {

    @Autowired
    private ScDetectionService scDetectionService;
    @Autowired
    private ValidationXmlService validationXmlService;

    @Autowired
	private ScMxFileRepository mxFileRepo;
	@Autowired
    private ScMtFileRepository mtFileRepo;
	@Autowired
    private ScConversionRepository scConversionRepo;

    public void process(FileTask task) {
        try {
            // 1. Récupérer l'entrée SC_DETECTION_FILE
            ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
            

            // 2. Construire le chemin du fichier XML généré
            String originalFilename = Paths.get(dbFile.getFilePath()).getFileName().toString();
            String baseName = originalFilename.replaceFirst("\\.[^.]+$", ""); // sans extension
          //  String outputDir = "C:\\Users\\MAKINA\\Desktop\\SwiftConv\\mx_output";
            String outputDir = "C:\\Users\\Haythem.MATHLOUTHI\\Desktop\\Application\\mx_output";
            
        
            Path xmlFilePath = Paths.get(outputDir, baseName + ".xml");

            
            File xmlFile = xmlFilePath.toFile();
            if (!xmlFile.exists()) {
                throw new IllegalStateException("Fichier XML non trouvé : " + xmlFilePath);
            }

            // 3. Traitement du fichier XML (sauvegarde base)
            Sc_Mx_File mxFile = validationXmlService.processMxFile(xmlFile, dbFile.getId());
            
          //update SC_Conversion
            Long detectId = dbFile.getId();
            
    		Sc_Mt_File mtfilee = mtFileRepo.findByDetectId(detectId)
				.orElseThrow(() -> new RuntimeException("Paramètre " + detectId + " non trouvé"));
             
    		Sc_Mx_File mxfilee = mxFileRepo.findByDetectId(detectId)
 				.orElseThrow(() -> new RuntimeException("Paramètre " + detectId + " non trouvé"));
            ScConversion Db_Conversion = new ScConversion();
            
            Db_Conversion.setAmount(mtfilee.getAmount());
            Db_Conversion.setBicDe(mtfilee.getBicDe());
            Db_Conversion.setBicEm(mtfilee.getBicEm());
            Db_Conversion.setCurrency(mtfilee.getCurrency());
            Db_Conversion.setCustomerAccount(mtfilee.getCustomerAccount());
            Db_Conversion.setFilename(mtfilee.getFilename());
            Db_Conversion.setMsgType(mtfilee.getMsgType());
            Db_Conversion.setMtMsgOrig(mtfilee.getMsgOrig());
            Db_Conversion.setMxMsgOrig(mxfilee.getMsgOrig());
            Db_Conversion.setUetr(mtfilee.getUetr());
            Db_Conversion.setSens("E");
            Db_Conversion.setCreatedAt(mxfilee.getCreatedAt());
            Db_Conversion.setTag71A(mtfilee.getTag71A());
            Db_Conversion.setToConvert("Y");
        

            // 4. Mise à jour du contexte
            if (mxFile != null) {
            	
            	Db_Conversion.setStatus("CONVERTED");
            	//deplacerFichierXml(xmlFile, dbFile.getFilePath());
                       	
                task.setCurrentStage("COMPLETED");
                task.putContext("mxFileId", String.valueOf(mxFile.getId()));
                
                
            } else {
            	Db_Conversion.setStatus("FAILED");
                task.setCurrentStage("MX_VALIDATION_FAILED");
                task.putContext("error", "Fichier MX non sauvegardé");
            }
            
            scConversionRepo.save(Db_Conversion);

        } catch (Exception e) {
            task.setCurrentStage("MX_VALIDATION_FAILED");
            task.putContext("error", e.getMessage());
            throw new RuntimeException("Erreur lors du traitement du fichier XML", e);
        }      
        
    }


}
