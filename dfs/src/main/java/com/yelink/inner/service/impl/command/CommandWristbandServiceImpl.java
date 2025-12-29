package com.yelink.inner.service.impl.command;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.inner.constant.ProductInfoConstant;
import com.yelink.inner.data.access.SensorIotSetInfo;
import com.yelink.inner.provider.SensorHandler;
import com.yelink.inner.service.CommandService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;


/**
 * @Description: 机器手环命令下发
 * @Author: zengzhengfu
 * @Date: 2020/12/15
 */
@Slf4j
@AllArgsConstructor
@Service(ProductInfoConstant.YELINK_WRISTBAND)
public class CommandWristbandServiceImpl implements CommandService {
    private static final String FIELD_VALUE_KEY = "fieldValue";
    private static final String VALUE_KEY = "value";
    private static final String ATTR_VALUE_KEY = "attrValue";

    private SensorHandler sensorHandler;


    @Override
    public ResponseData sendCommand(SensorIotSetInfo sensorIotSetInfo) {

        List<JSONObject> list = JSONObject.parseArray(sensorIotSetInfo.getSetData(), JSONObject.class);
        JSONObject value = new JSONObject();

        for (JSONObject object : list) {
            for (Map.Entry<String, Object> entry : object.entrySet()) {
                value.put(entry.getKey(), entry.getValue());
            }
        }
        List<JSONObject> config = JSONObject.parseObject(sensorHandler.getAlarmConfig(sensorIotSetInfo.getEui()), List.class);
        for (JSONObject object : config) {
            List<JSONObject> fieldList = (List<JSONObject>) object.get(FIELD_VALUE_KEY);
            for (JSONObject field : fieldList) {
                Object o = value.get(field.getString(ATTR_VALUE_KEY));
                if (o != null) {
                    field.put(VALUE_KEY, o);
                }
            }
        }
        boolean success = sensorHandler.updateAlarmConfig(sensorIotSetInfo.getEui(), JSON.toJSONString(config));

        return success ? ResponseData.success() : ResponseData.fail();
    }
}
