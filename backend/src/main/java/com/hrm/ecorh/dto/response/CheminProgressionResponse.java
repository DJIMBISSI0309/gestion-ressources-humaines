package com.hrm.ecorh.dto.response;

import lombok.*;
import java.util.List;

@Data
 @Builder 
 @NoArgsConstructor 
 @AllArgsConstructor
public class CheminProgressionResponse {
    private String id;
    private String posteSouhaite;
    private Integer delaiEstime;        // en mois
    private List<String> competencesRequises;
}
