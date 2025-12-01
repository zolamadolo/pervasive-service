package za.co.nedbank.pervasive_service.controller;

import org.springframework.web.bind.annotation.*;
import za.co.nedbank.pervasive_service.service.AutomativeService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/automative")
public class AutomativeController {

    private final AutomativeService automativeService;
    public AutomativeController(AutomativeService automativeService){
        this.automativeService = automativeService;
    }

    @GetMapping("/getCountTrendPerCarMake")
    public List<Map<String, Object>> getCountTrendPerCarMake() {
        try {
            return automativeService.getCountTrendPerCarMake();
        } catch (Exception e) {
            e.fillInStackTrace();
            return List.of(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/getCountTrendPerYearModel")
    public List<Map<String, Object>> getCountTrendPerYearModel() {
        try {
            return automativeService.getCountTrendPerYearModel();
        } catch (Exception e) {
            e.fillInStackTrace();
            return List.of(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/getAverageYearlyProductionRate")
    public List<Map<String, Object>> getAverageYearlyProductionRate() {
        try {
            return automativeService.getAverageYearlyProductionRate();
        } catch (Exception e) {
            e.fillInStackTrace();
            return List.of(Map.of("error", e.getMessage()));
        }
    }

}
