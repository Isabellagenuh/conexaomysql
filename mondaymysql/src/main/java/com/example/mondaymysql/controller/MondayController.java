package com.example.mondaymysql.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import com.example.mondaymysql.service.MondayService; // <- corrigido aqui
import java.util.Map;

@RestController
@RequestMapping("/monday")
public class MondayController {

    private final MondayService mondayService;

    @Autowired
    public MondayController(MondayService mondayService) {
        this.mondayService = mondayService;
    }

    @PostMapping("/webhook")
    public void handleWebhook(@RequestBody Map<String, Object> payload) {
        mondayService.processWebhook(payload);
    }
}
