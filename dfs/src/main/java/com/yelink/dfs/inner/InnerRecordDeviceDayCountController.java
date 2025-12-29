package com.yelink.dfs.inner;

import com.yelink.dfs.entity.order.RecordDeviceDayCountEntity;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.order.RecordDeviceDayCountService;
import com.yelink.dfscommon.api.dfs.RecordDeviceDayCountInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author sunwu
 * @Date 2022/12/23 16:28
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerRecordDeviceDayCountController implements RecordDeviceDayCountInterface {
    private final DictService dictService;
    private final RecordDeviceDayCountService recordDeviceDayCountService;


    @Override
    public ResponseData getCompletedByDate(Integer deviceId) {
        Date date = new Date();
        // yyyy-MM-dd
        Date recordDate = dictService.getRecordDate(date);

        RecordDeviceDayCountEntity one = recordDeviceDayCountService.lambdaQuery()
                .eq(RecordDeviceDayCountEntity::getDeviceId, deviceId)
                .eq(RecordDeviceDayCountEntity::getTime, recordDate)
                .one();
        return ResponseData.success(one);
    }
}
