package com.yelink.dfs.open.v1.locationMachine;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.code.dto.MaintainSubmitDTO;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * @author shiqidi
 */
@Slf4j
@Tag(name = "工作中心/V1/维修工位机接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/maintain/machine")
public class MaintainMachineOpenController extends BaseController {

    private ScannerService scannerService;
    private RedisTemplate<String, Object> redisTemplate;

    /**
     * 维修工位机-扫码
     *
     * @param maintainSubmitDTO 生产流水号
     * @return
     */
    @Operation(summary = "维修工位机-扫码", description = "维修工位机-扫码")
    @PostMapping("/maintain/scanner")
    public Result scannerMaintain(@RequestBody MaintainSubmitDTO maintainSubmitDTO) {
        if (StringUtils.isBlank(maintainSubmitDTO.getProductFlowCode())) {
            throw new ResponseException("请输入条码");
        }
        return Result.success(scannerService.scannerMaintain(maintainSubmitDTO.getProductFlowCode(),maintainSubmitDTO.getFid()));
    }

    /**
     * 维修工位机-提交
     *
     * @param maintainSubmitDTO
     * @return
     */
    @Operation(summary = "维修工位机-提交", description = "维修工位机-提交")
    @PostMapping("/maintain/submit")
    public Result maintainSubmit(@RequestBody MaintainSubmitDTO maintainSubmitDTO) {
        //分布式锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + maintainSubmitDTO.getProductFlowCode(), new Date(), 1, TimeUnit.MINUTES);
        if (lockStatus == null || !lockStatus) {
            throw new ResponseException("当前方法已被占用，稍后再试");
        }
        try {
            maintainSubmitDTO.setUserName(getUsername());
            scannerService.maintainSubmit(maintainSubmitDTO);
            return Result.success();
        } finally {
            redisTemplate.delete(RedisKeyPrefix.DFS_PRODUCT_FLOW_CODE + maintainSubmitDTO.getProductFlowCode());
        }
    }

}
