package com.erray.fxdealswarehouse.service;

import com.erray.fxdealswarehouse.dto.FxDealDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public interface FxDealService {
    Map<String, String> saveDeals(List<FxDealDto> dealDtos);
}
