package com.amazonBedrock.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.auth.credentials.ProfileCredentialsProvider;
import software.amazon.awssdk.core.SdkBytes;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.bedrockruntime.BedrockRuntimeClient;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelRequest;
import software.amazon.awssdk.services.bedrockruntime.model.InvokeModelResponse;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;

@Service
public class BedrockService {

    private final BedrockRuntimeClient bedrockClient;
    private final ObjectMapper objectMapper = new ObjectMapper(); // JSON serializer

    public BedrockService() {
        System.out.println("In BedrockService constructor");
        this.bedrockClient = BedrockRuntimeClient.builder()
                .region(Region.US_EAST_1)
                .credentialsProvider(ProfileCredentialsProvider.create())
                .build();
    }

    public String invokeModel(String prompt) {
        System.out.println("In BedrockService, invokeModel");
        System.out.println("Prompt is: \"" + prompt + "\"");

        // Build the payload with correct structure
        Map<String, Object> message = Map.of(
                "role", "user",
                "content", List.of(Map.of("text", prompt)) // ✅ content as a list of objects
        );

        Map<String, Object> payloadMap = new HashMap<>();
        payloadMap.put("messages", List.of(message));
        //payloadMap.put("maxTokens", 200);

        String payload;
        try {
            payload = objectMapper.writeValueAsString(payloadMap);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Error serializing JSON payload", e);
        }

        System.out.println("Payload: " + payload);

        InvokeModelRequest request = InvokeModelRequest.builder()
                .modelId("amazon.nova-micro-v1:0")
                .contentType("application/json")
                .accept("application/json")
                .body(SdkBytes.fromUtf8String(payload))
                .build();

        InvokeModelResponse response = bedrockClient.invokeModel(request);
        return response.body().asUtf8String();
    }
}
