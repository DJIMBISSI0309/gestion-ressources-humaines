package com.hrm.ecorh.dto.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data 
@Builder 
@NoArgsConstructor 
@AllArgsConstructor
public class MobiliteResponse {
    private String id;
    private String type;
    private String ancienPoste;
    private String nouveauPoste;
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate date;
    private String raison;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

}
