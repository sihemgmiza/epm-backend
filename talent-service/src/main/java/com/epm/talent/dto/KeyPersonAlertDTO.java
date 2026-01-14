package com.epm.talent.dto;

import lombok.*;
import java.time.LocalDateTime;
import java.util.*;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class KeyPersonAlertDTO {
    private UUID id;
    private UUID keyPersonId;
    private String keyPersonName;
    private String alertType;
    private String message;
    private String severity;
    private Boolean isAcknowledged;
    private LocalDateTime createdAt;
}
