package com.erray.fxdealswarehouse.repository;

import com.erray.fxdealswarehouse.entity.FxDeal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface FxDealRepository extends JpaRepository<FxDeal,Long> {
    boolean existsByDealUniqueId(String dealUniqueId);
}
