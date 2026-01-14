package com.epm.pdi.dto;

import lombok.*;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class RegistrationRequestDTO {
    private UUID sessionId;
    private UUID employeeId;
    private UUID actionId;
}
