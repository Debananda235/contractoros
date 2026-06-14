package com.contractoros.modules.participant.controller;

import com.contractoros.modules.participant.entity.ParticipantType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/participant-types")
public class ParticipantTypeController {

    @GetMapping
    public List<Map<String, String>> getParticipantTypes() {
        return Arrays.stream(ParticipantType.values())
                .map(type -> Map.of(
                        "value", type.name(),
                        "label", formatLabel(type.name())
                ))
                .toList();
    }

    private String formatLabel(String name) {
        String lower = name.toLowerCase().replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}
