package com.erray.fxdealswarehouse.service.impl;

import com.erray.fxdealswarehouse.dto.FxDealDto;
import com.erray.fxdealswarehouse.entity.FxDeal;
import com.erray.fxdealswarehouse.repository.FxDealRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("FxDealService Unit Tests")
class FxDealServiceImplTest {

    @Mock
    private FxDealRepository fxDealRepository;

    @InjectMocks
    private FxDealServiceImpl fxDealService;

    private FxDealDto validDealDto;
    private FxDeal validFxDeal;

    @BeforeEach
    void setUp() {
        validDealDto = FxDealDto.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyCode("USD")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .amount(BigDecimal.valueOf(1000.50))
                .build();

        validFxDeal = FxDeal.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyCode("USD")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.of(2024, 1, 15, 10, 30))
                .amount(BigDecimal.valueOf(1000.50))
                .build();
    }

    @Test
    @DisplayName("Should successfully save a single deal")
    void shouldSaveSingleDeal() {
        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(false);
        when(fxDealRepository.save(any(FxDeal.class))).thenReturn(validFxDeal);

        Map<String, String> result = fxDealService.saveDeals(List.of(validDealDto));

        assertThat(result).hasSize(1);
        assertThat(result.get("DEAL001")).isEqualTo("Success");

        verify(fxDealRepository, times(1)).existsByDealUniqueId("DEAL001");
        verify(fxDealRepository, times(1)).save(any(FxDeal.class));
    }

    @Test
    @DisplayName("Should skip duplicate deal and return appropriate status")
    void shouldSkipDuplicateDeal() {
        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(true);

        Map<String, String> result = fxDealService.saveDeals(List.of(validDealDto));

        assertThat(result).hasSize(1);
        assertThat(result.get("DEAL001")).isEqualTo("Skipped: Duplicate");

        verify(fxDealRepository, times(1)).existsByDealUniqueId("DEAL001");
        verify(fxDealRepository, never()).save(any(FxDeal.class));
    }

    @Test
    @DisplayName("Should process multiple deals in batch")
    void shouldProcessMultipleDealsInBatch() {
        FxDealDto deal1 = FxDealDto.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyCode("USD")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(1000))
                .build();

        FxDealDto deal2 = FxDealDto.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyCode("GBP")
                .toCurrencyCode("USD")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(2000))
                .build();

        FxDealDto deal3 = FxDealDto.builder()
                .dealUniqueId("DEAL003")
                .fromCurrencyCode("JPY")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(3000))
                .build();

        when(fxDealRepository.existsByDealUniqueId(anyString())).thenReturn(false);
        when(fxDealRepository.save(any(FxDeal.class))).thenReturn(new FxDeal());

        Map<String, String> result = fxDealService.saveDeals(Arrays.asList(deal1, deal2, deal3));

        assertThat(result).hasSize(3);
        assertThat(result.get("DEAL001")).isEqualTo("Success");
        assertThat(result.get("DEAL002")).isEqualTo("Success");
        assertThat(result.get("DEAL003")).isEqualTo("Success");

        verify(fxDealRepository, times(3)).existsByDealUniqueId(anyString());
        verify(fxDealRepository, times(3)).save(any(FxDeal.class));
    }

    @Test
    @DisplayName("Should handle mixed batch with success, duplicate, and failure")
    void shouldHandleMixedBatch() {
        FxDealDto deal1 = FxDealDto.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyCode("USD")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(1000))
                .build();

        FxDealDto deal2 = FxDealDto.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyCode("GBP")
                .toCurrencyCode("USD")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(2000))
                .build();

        FxDealDto deal3 = FxDealDto.builder()
                .dealUniqueId("DEAL003")
                .fromCurrencyCode("JPY")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(3000))
                .build();


        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(false);
        when(fxDealRepository.save(argThat(deal ->
                deal != null && "DEAL001".equals(deal.getDealUniqueId())))).thenReturn(new FxDeal());

        when(fxDealRepository.existsByDealUniqueId("DEAL002")).thenReturn(true);

        when(fxDealRepository.existsByDealUniqueId("DEAL003")).thenReturn(false);
        when(fxDealRepository.save(argThat(deal ->
                deal != null && "DEAL003".equals(deal.getDealUniqueId()))))
                .thenThrow(new RuntimeException("Database connection error"));

        Map<String, String> result = fxDealService.saveDeals(Arrays.asList(deal1, deal2, deal3));

        assertThat(result).hasSize(3);
        assertThat(result.get("DEAL001")).isEqualTo("Success");
        assertThat(result.get("DEAL002")).isEqualTo("Skipped: Duplicate");
        assertThat(result.get("DEAL003")).startsWith("Failed:");
        assertThat(result.get("DEAL003")).contains("Database connection error");
    }


    @Test
    @DisplayName("Should continue processing after individual deal failure")
    void shouldContinueAfterFailure() {
        FxDealDto deal1 = FxDealDto.builder()
                .dealUniqueId("DEAL001")
                .fromCurrencyCode("USD")
                .toCurrencyCode("EUR")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(1000))
                .build();

        FxDealDto deal2 = FxDealDto.builder()
                .dealUniqueId("DEAL002")
                .fromCurrencyCode("GBP")
                .toCurrencyCode("USD")
                .timestamp(LocalDateTime.now())
                .amount(BigDecimal.valueOf(2000))
                .build();

        when(fxDealRepository.existsByDealUniqueId("DEAL001")).thenReturn(false);
        when(fxDealRepository.save(argThat(deal ->
                deal != null && "DEAL001".equals(deal.getDealUniqueId()))))
                .thenThrow(new RuntimeException("Error"));

        when(fxDealRepository.existsByDealUniqueId("DEAL002")).thenReturn(false);
        when(fxDealRepository.save(argThat(deal ->
                deal != null && "DEAL002".equals(deal.getDealUniqueId())))).thenReturn(new FxDeal());

        Map<String, String> result = fxDealService.saveDeals(Arrays.asList(deal1, deal2));

        assertThat(result).hasSize(2);
        assertThat(result.get("DEAL001")).startsWith("Failed:");
        assertThat(result.get("DEAL002")).isEqualTo("Success");
    }
}