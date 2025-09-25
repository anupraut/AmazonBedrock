package com.amazonBedrock.controller;

import com.amazonBedrock.service.BedrockService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bedrock")
public class BedrockController {

    @Autowired
    private BedrockService bedrockService;

    @GetMapping("/ask/{prompt}")
    public ResponseEntity<String> ask(@PathVariable String prompt) {
        System.out.println("In BedrockController, ask");
        String response = bedrockService.invokeModel(prompt);
        return ResponseEntity.ok(response);
    }
}
