package com.qianyu.position.service.impl;

import com.qianyu.position.entity.PositionSnapshot;
import com.qianyu.position.repository.PositionSnapshotRepository;
import com.qianyu.position.service.PositionSnapshotService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 持仓快照服务实现类。
 *
 * @author qianyu
 * @date 2026/3/19
 */
@Slf4j
@Service
public class PositionSnapshotServiceImpl implements PositionSnapshotService {

    private final PositionSnapshotRepository positionSnapshotRepository;

    public PositionSnapshotServiceImpl(PositionSnapshotRepository positionSnapshotRepository) {
        this.positionSnapshotRepository = positionSnapshotRepository;
    }

    @Override
    public List<PositionSnapshot> getSnapshots(Long accountId, LocalDate date) {
        log.info("获取持仓快照：accountId={}, date={}", accountId, date);
        if (accountId == null || date == null) {
            return positionSnapshotRepository.findAll();
        }
        return positionSnapshotRepository.findByAccountIdAndSnapshotDate(accountId, date);
    }
}
