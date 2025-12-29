package com.yelink.fakedata.task;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yelink.dfs.entity.sensor.SensorEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.impl.common.WorkPropertise;
import com.yelink.dfs.service.sensor.SensorService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.fakedata.constant.DeviceAndTargetEnum;
import com.yelink.fakedata.entity.DeviceTargetToKafkaDTO;
import com.yelink.fakedata.entity.ReportDTO;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author xiong
 * @Date 2021/7/14 15:39
 */
@Slf4j
@Service
@AllArgsConstructor
public class TargetTask {
    private static final String RUN = "deviceRunningDuration";
    private static final String STATE = "deviceState";
    private static final String PAUSE = "devicePauseDuration";
    private static final String STOP = "deviceStopDuration";
    private static final String COUNT = "count";
    private static final String NUMBER = "number";
    private TargetModelService targetModelService;
    private KafkaTemplate kafkaTemplate;
    private SensorService sensorService;
    private WorkPropertise workPropertise;

    /**
     * 自动上报指标数据
     */
    @Scheduled(cron = "0 0/1 * * * ?")
    public void targetTask() {
        if (workPropertise.getAutoExecutionTargetDate()) {
            log.info("开始自动生成指标");
            DeviceAndTargetEnum[] values = DeviceAndTargetEnum.values();
            for (DeviceAndTargetEnum value : values) {
                //查询此类设备下的所有指标
                QueryWrapper<TargetModelEntity> qw = new QueryWrapper<>();
                qw.lambda().eq(TargetModelEntity::getModelId, value.getModelId());
                List<TargetModelEntity> targetList = targetModelService.list(qw);
                for (TargetModelEntity targetModelEntity : targetList) {
                    generatingData(targetModelEntity);
                }
                List<Map<String, Object>> collect = targetList.stream()
                        .filter(o -> o.getTargetVal() != null).map(TargetModelEntity::getTargetVal).collect(Collectors.toList());
                Map<String, Object> messageMap = new HashMap<>();
                for (Map<String, Object> collectMap : collect) {
                    messageMap.putAll(collectMap);
                }
                long time = System.currentTimeMillis();
                DeviceTargetToKafkaDTO build = DeviceTargetToKafkaDTO.builder()
                        .productKey(value.getProductKey())
                        .devName(value.getDevName())
                        .id(null)
                        .version("1.0")
                        .time(time)
                        .method("fakeDate")
                        .params(messageMap)
                        .build();
                String message = JSONObject.toJSONString(build);
                //将每个生好的指标值存入到kafka中
                kafkaTemplate.send(Constants.TARGET_TOPIC, message);
            }
        }
    }

    /**
     * 自动上报计数器数据
     */
    //@Scheduled(cron = "0 0/1 * * * ?")
    public void counterTask() {
        if (workPropertise.getAutoExecutionTargetDate()) {
            //拿到最近一次上报的记录
            QueryWrapper<SensorEntity> qw = new QueryWrapper<>();
            qw.lambda().eq(SensorEntity::getEui, DeviceAndTargetEnum.COUNTER.getDevName());
            SensorEntity sensorEntity = sensorService.getOne(qw);
            List<ReportDTO> reportDTOS = JSONArray.parseArray(sensorEntity.getSensorValue(), ReportDTO.class);
            ReportDTO reportDTO;
            if (reportDTOS.size() != 0) {
                reportDTO = reportDTOS.get(0);
            } else {
                reportDTO = ReportDTO.builder().value(0.0).build();
            }
            Double val = reportDTO.getValue();
            Double random = MathUtil.getRandom(1, 100);
            Double randomVal = MathUtil.round(random, 2);
            //累加记录
            double reportVal = val + randomVal;
            HashMap<String, Object> messageMap = new HashMap<>();
            messageMap.put("name", "color_1");
            messageMap.put("count", (int) reportVal);
            long time = System.currentTimeMillis();
            DeviceTargetToKafkaDTO build = DeviceTargetToKafkaDTO.builder()
                    .productKey(DeviceAndTargetEnum.COUNTER.getProductKey())
                    .devName(DeviceAndTargetEnum.COUNTER.getDevName())
                    .id(null)
                    .version("1.0")
                    .time(time)
                    .method("fakeDate")
                    .params(messageMap)
                    .build();
            String message = JSONObject.toJSONString(build);
            kafkaTemplate.send(Constants.COUNTER_TOPIC, message);
        }

    }

    /**
     * 给指标值生成一个随机值
     */
    private void generatingData(TargetModelEntity targetModelEntity) {
        String targetName = targetModelEntity.getTargetName();
        Map<String, Object> targetMap = new HashMap<>();
        if (targetName.equals(STATE)) {
            int random = MathUtil.getIntRandom(0, 2);
            String[] state = {"stopState", "pauseState", "runningState"};
            for (int i = state.length - 1; i >= 0; i--) {
                if (i == random) {
                    targetMap.put(state[i], 1);
                } else {
                    targetMap.put(state[i], 0);
                }
            }
            targetModelEntity.setTargetVal(targetMap);
            return;
        }
        if (targetName.toLowerCase().contains(COUNT) || targetName.toLowerCase().contains(NUMBER)) {
            Double random = MathUtil.getRandom(1, 100);
            Double val = MathUtil.round(random, 0);
            targetMap.put(targetName, val.intValue());
            targetModelEntity.setTargetVal(targetMap);
            return;
        }
        if (targetName.equals(RUN) || targetName.equals(PAUSE) || targetName.equals(STOP)) {
            return;
        }
        Double random = MathUtil.getRandom(1, 100);
        Double val = MathUtil.round(random, 2);
        targetMap.put(targetName, val);
        targetModelEntity.setTargetVal(targetMap);
    }

}



