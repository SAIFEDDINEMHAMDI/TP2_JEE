package com.example.swift_mx_mt.workers;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.example.swift_mx_mt.models.param.FileTask;
import com.example.swift_mx_mt.models.param.ScDetectionFile;
import com.example.swift_mx_mt.models.param.Sc_Mapping_Directory;
import com.example.swift_mx_mt.repository.param.ScMappingDirectoryRepository;
import com.example.swift_mx_mt.services.ConversionMxToMt;
import com.example.swift_mx_mt.services.ScDetectionService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;


@Service
@Transactional(propagation = Propagation.NOT_SUPPORTED)
public class MxConverterWorker {
	private static final Logger log = LoggerFactory.getLogger(MxConverterWorker.class);
	
	private final ScDetectionService scDetectionService;
    private final ConversionMxToMt conversionMxToMt;
    private final ScMappingDirectoryRepository mappingDirectoryRepo;
	 
	 public MxConverterWorker (ScDetectionService scDetectionService, ConversionMxToMt conversionMxToMt, ScMappingDirectoryRepository scMappingDirectoryRepository) {
		 this.scDetectionService = scDetectionService;
         this.conversionMxToMt=conversionMxToMt;
         this.mappingDirectoryRepo =scMappingDirectoryRepository;

}
	
	
	public void process(FileTask task) {
        try {
            // 1. Récupération du fichier depuis la base
            ScDetectionFile dbFile = scDetectionService.getById(task.getDetectionFileId());
           // Path filePath = Paths.get(dbFile.getFilePath(), dbFile.getFilename());
            Path filePath = Paths.get(dbFile.getFilePath());
            File file = filePath.toFile();
            log.info("Master2 processing file : Traitement du fichier MX: {} | Thread: {}", file.getPath(), Thread.currentThread().getName());


            String inputDir = file.getParent();
            Sc_Mapping_Directory mapping = mappingDirectoryRepo.findByRepInEquals(inputDir)

                    .orElseThrow(() -> new RuntimeException("Aucune correspondance dans SC_MAPPING_Directory"));



            String outputDir = mapping.getRepOut();

            if (outputDir == null) {
                throw new RuntimeException("Aucun répertoire de sortie trouvé pour : " + inputDir);
            }

            // 3. Construction du nom du fichier de sortie
            String outputFileName = file.getName().replace(".xml", ".mt");
            File outputFile = new File(outputDir, outputFileName);

            // 4. Conversion MX -> MT
            conversionMxToMt.convertMxToMt(file.getAbsolutePath(), outputFile.getAbsolutePath());

            // 5. Mise à jour du FileTask
            task.setCurrentStage("MT_GENERATED");
            task.putContext("outputFile", outputFile.getAbsolutePath());

            log.info("Conversion réussie : {} -> {}", file.getAbsolutePath(), outputFile.getAbsolutePath());
            // 2. Parsing du fichier MT
          //  Sc_Mt_File mtFile = mtService.processMtFile(file);

            // 3. Sauvegarde en base
          //  Sc_Mt_File savedFile = scMtFileRepository.save(mtFile);

            // 4. Mise à jour du contexte
            task.setCurrentStage("MX_CONVERTED");
           // task.putContext("mtFileId", savedFile.getId());

        } catch (Exception e) {
            task.setCurrentStage("MX_CONVERTED_FAILED");
            task.putContext("error", e.getMessage());
            throw new RuntimeException("Erreur lors de la conversion MX -> MT", e);
        }
    }

}
