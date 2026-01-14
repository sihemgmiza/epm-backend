package com.epm.profile.dto;

import jakarta.validation.constraints.*;
import lombok.*;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class WishReviewDTO {
    @NotBlank(message = "Status is required")
    private String status;

    private String managerComment;
}
