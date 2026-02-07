package com.erray.fxdealswarehouse.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FxDealDto {

    @NotBlank(message = "Deal Unique Id is required")
    private String dealUniqueId;

    @NotBlank(message = "Ordering Currency (From) is required")
    @Size(min = 3, max = 3, message = "Currency ISO code must be 3 characters")
    private String fromCurrencyCode;

    @NotBlank(message = "To Currency ISO Code is required")
    @Size(min = 3, max = 3, message = "Currency ISO code must be 3 characters")
    private String toCurrencyCode;

    @NotNull(message = "Timestamp is required")
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime timestamp;

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be greater than 0")
    private BigDecimal amount;
}