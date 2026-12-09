package com.siva.tracker;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InfoController {

    @GetMapping("/api/whoami")
    public Map<String, String> whoami() {
        // Kubernetes sets HOSTNAME to the Pod name
        return Map.of("pod", System.getenv().getOrDefault("HOSTNAME", "local"), "version", "2.0");
    }
}