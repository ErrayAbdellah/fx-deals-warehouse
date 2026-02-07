package com.erray.fxdealswarehouse.service.impl;

import com.erray.fxdealswarehouse.dto.FxDealDto;
import com.erray.fxdealswarehouse.entity.FxDeal;
import com.erray.fxdealswarehouse.repository.FxDealRepository;
import com.erray.fxdealswarehouse.service.FxDealService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
@RequiredArgsConstructor
public class FxDealServiceImpl implements FxDealService {

    private final FxDealRepository fxDealRepository;

    @Override
    public Map<String, String> saveDeals(List<FxDealDto> dealDtos) {
        log.info("Starting batch processing for {} deals", dealDtos.size());
        Map<String, String> response = new HashMap<>();

        for (FxDealDto dealDto : dealDtos) {
            String status = processAndSave(dealDto);
            response.put(dealDto.getDealUniqueId(), status);
        }

        log.info("Batch processing completed");
        return response;
    }

    private String processAndSave(FxDealDto dealDto) {
        try {
            // Check Duplicate
            if (fxDealRepository.existsByDealUniqueId(dealDto.getDealUniqueId())) {
                log.warn("Deal ID {} already exists. Skipping.", dealDto.getDealUniqueId());
                return "Skipped: Duplicate";
            }

            FxDeal fxDeal = FxDeal.builder()
                    .dealUniqueId(dealDto.getDealUniqueId())
                    .fromCurrencyCode(dealDto.getFromCurrencyCode())
                    .toCurrencyCode(dealDto.getToCurrencyCode())
                    .timestamp(dealDto.getTimestamp())
                    .amount(dealDto.getAmount())
                    .build();

            fxDealRepository.save(fxDeal);
            log.info("Deal ID {} saved successfully", dealDto.getDealUniqueId());
            return "Success";

        } catch (Exception e) {
            log.error("Error processing Deal ID {}: {}", dealDto.getDealUniqueId(), e.getMessage());
            return "Failed: " + e.getMessage();
        }
    }

}