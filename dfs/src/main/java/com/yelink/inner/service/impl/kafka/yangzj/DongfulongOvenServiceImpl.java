package com.yelink.inner.service.impl.kafka.yangzj;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.inner.data.access.JsonObjectEntity;
import com.yelink.inner.data.access.SensorValueTemplate;
import com.yelink.inner.service.SensorDataByKafkaService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * @author xiong
 * 东富龙隧道烘箱机数据处理
 * 与楚天烘箱的区别为压差不用除以10
 * @Date 2021/5/24 19:47
 */
@Slf4j
@AllArgsConstructor
@Service("dongfulongOven")
@ConditionalOnProperty(value = "factory", havingValue = "yzj", matchIfMissing = true)
public class DongfulongOvenServiceImpl implements SensorDataByKafkaService {
    TunnelOvenMachineServiceImpl tunnelOvenMachine;

    @Override
    public void converterData(JsonObjectEntity jsonDataEntity) {
        String sensorValue = getSensorValue(jsonDataEntity);
        tunnelOvenMachine.deal(jsonDataEntity, sensorValue);
    }

    @Override
    public void converterAlarm(JsonObjectEntity jsonDataEntity) {

    }

    public String getSensorValue(JsonObjectEntity jsonDataEntity) {
        JSONObject params = jsonDataEntity.getParams();
        List<SensorValueTemplate> sensorValueList = new ArrayList<>();
        for (Map.Entry<String, Object> entry : params.entrySet()) {
            String key = entry.getKey();
            double aDouble = Double.parseDouble(entry.getValue().toString());
            String value = String.valueOf(MathUtil.round(aDouble, 1));
            SensorParamEnum sensorParamEnum = SensorParamEnum.getByEname(key);
            if (sensorParamEnum != null) {
                SensorValueTemplate template = new SensorValueTemplate(sensorParamEnum, value);
                //将烘箱机的状态独立成采集器，供其他设备使用
                tunnelOvenMachine.dealState(jsonDataEntity, sensorParamEnum, template);
                sensorValueList.add(template);
            }
        }
        return JSONObject.toJSONString(sensorValueList);
    }
}
