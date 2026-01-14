package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateCalibrationSessionRequest {
    private UUID campaignId;
    private String name;
    private String description;
    private LocalDateTime scheduledDate;
    private UUID facilitatorId;
    private List<UUID> participantIds;
    private UUID departmentId;
    private String location;
    private String virtualLink;
}
