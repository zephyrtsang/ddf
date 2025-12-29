package com.yelink.fakedata.task;

import com.yelink.dfs.service.valuation.ValuationCalService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

/**
 *
 * @author idea
 */
@Slf4j
@Service
public class ValuationTask {

    @Resource
    private ValuationCalService valuationCalService;

    /**
     * 每天 00:00:00 开始任务
     */
    @Scheduled(cron = "0 0 0 * * ?")
//    @Scheduled(cron = "0 0/1 * * * ?")
    public void startTask() {
        valuationCalService.calTask();
    }

}



