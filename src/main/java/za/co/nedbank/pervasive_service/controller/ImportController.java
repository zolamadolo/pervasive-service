package za.co.nedbank.pervasive_service.controller;


import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import za.co.nedbank.pervasive_service.service.CarImportService;

@RestController
@RequestMapping("/api/import")
public class ImportController {
    private final CarImportService importService;

    public ImportController(CarImportService importService) {
        this.importService = importService;
    }

    @PostMapping(value = "/cars", consumes = "multipart/form-data")
    public String importCars(@RequestParam("file") MultipartFile file) {
        try {
            importService.loadCsvToNeo4j(file.getInputStream());
            return "Import completed";
        } catch (Exception e) {
            e.fillInStackTrace();
            return "Error: " + e.getMessage();
        }
    }
}
