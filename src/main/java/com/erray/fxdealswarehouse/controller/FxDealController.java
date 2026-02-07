package com.erray.fxdealswarehouse.controller;

import com.erray.fxdealswarehouse.dto.FxDealDto;
import com.erray.fxdealswarehouse.service.FxDealService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/deals")
@RequiredArgsConstructor
@Slf4j
@Validated
public class FxDealController {

    private final FxDealService fxDealService;

    @PostMapping
    public ResponseEntity<Map<String, String>> createDeals(@RequestBody @Valid List<FxDealDto> dealDtos) {
        log.info("Received request to process {} FX Deals", dealDtos.size());

        Map<String, String> response = fxDealService.saveDeals(dealDtos);

        return new ResponseEntity<>(response, HttpStatus.OK);
    }
}