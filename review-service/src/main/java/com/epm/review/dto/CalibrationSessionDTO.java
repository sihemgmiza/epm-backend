package com.epm.review.dto;

import lombok.*;
import java.time.*;
import java.util.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalibrationSessionDTO {
    private UUID id;
    private UUID campaignId;
    private String campaignName;
    private String sessionCode;
    private String name;
    private String description;
    private LocalDateTime scheduledDate;
    private LocalDateTime actualStart;
    private LocalDateTime actualEnd;
    private UUID facilitatorId;
    private String facilitatorName;
    private List<UUID> participantIds;
    private UUID departmentId;
    private String departmentName;
    private String location;
    private String virtualLink;
    private String status;
    private String meetingNotes;
    private String decisionsSummary;
    private List<UUID> employeesDiscussed;
    private Integer employeesCalibratedCount;
    private List<CalibrationChangeDTO> changes;
    private LocalDateTime createdAt;
}
