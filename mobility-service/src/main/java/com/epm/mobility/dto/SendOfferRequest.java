package com.epm.mobility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SendOfferRequest {
    private LocalDate offerExpiryDate;
    private LocalDate proposedStartDate;
    private String offerDetails;
}
