package com.yelink.dfs.open.v1.energy;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.energy.manage.EnergyTimePeriodConfigService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用电时间段管理
 *
 * @author sunwu
 * @Date 2022/7/5 14:17
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/energy/time/period")
@Tag(name = "配置中心/V1/用电时间段配置接口")
public class EnergyTimePeriodOpenController extends BaseController {
    private final EnergyTimePeriodConfigService energyTimePeriodConfigService;


    /**
     * 【用电时段管理】获取下面的4个时段配置
     */
    @GetMapping("/configDetail")
    public ResponseData configDetail(@RequestParam("id") Integer timePeriodConfigId) {
        return ResponseData.success(energyTimePeriodConfigService.timePeriodConfigDetail(timePeriodConfigId));
    }



}
