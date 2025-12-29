package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSON;
import com.alibaba.nacos.client.naming.utils.CollectionUtils;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.service.shift.ShiftService;
import com.yelink.dfscommon.api.dfs.ShiftInterface;
import com.yelink.dfscommon.dto.dfs.ShiftListDTO;
import com.yelink.dfscommon.dto.dfs.TimeDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * @author Chen
 * @description: Shift接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerShiftController implements ShiftInterface {

    private ShiftService shiftService;
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public ResponseData selectById(Integer id) {
        return ResponseData.success(shiftService.selectById(id));
    }

    @Override
    public ResponseData listAll(ShiftListDTO dto) {
        return ResponseData.success(shiftService.listAll(dto.getTime()));
    }

    /**
     * 获取最近的工作时间
     * @param date
     * @return
     */
    @Override
    public ResponseData getWorkShitByTime(Long date, Long shiftDate) {
        return ResponseData.success(shiftService.getWorkShitByTime(new Date(date), new Date(shiftDate),1));
    }

    /**
     * 获取一段时间内理论休息时间列表
     * @param startDate
     * @param endDate
     * @return
     */
    @Override
    public ResponseData getStopShitByTime(Long startDate, Long endDate) {
        Date start = new Date(startDate);
        Date end= new Date(endDate);
        String shitTimeKey = RedisKeyPrefix.getStopTimeKey(DateUtil.format(start,DateUtil.DATETIME_FORMAT_C),DateUtil.format(end,DateUtil.DATETIME_FORMAT_C));
        String shiftsJson = redisTemplate.opsForValue().get(shitTimeKey);
        List<TimeDTO> timeDTOS = JSON.parseArray(shiftsJson, TimeDTO.class);
        if (CollectionUtils.isEmpty(timeDTOS)) {
            timeDTOS=shiftService.getStopShitByTime(start,end);
            redisTemplate.opsForValue().set(shitTimeKey, JSON.toJSONString(timeDTOS), 1, TimeUnit.DAYS);
        }
        return ResponseData.success(timeDTOS);
    }
}
