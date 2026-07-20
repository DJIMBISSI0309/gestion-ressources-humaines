package com.hrm.ecorh.dto.response;

import lombok.*;
import java.util.List;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PlanCarriereResponse {
    private String id;
    private List<ObjectifResponse> objectifs;
    private CheminProgressionResponse cheminProgression;
}

