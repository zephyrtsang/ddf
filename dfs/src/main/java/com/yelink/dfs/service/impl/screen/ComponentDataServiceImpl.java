package com.yelink.dfs.service.impl.screen;

import com.alibaba.excel.util.IoUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.screen.ComponentDataEntity;
import com.yelink.dfs.mapper.screen.ComponentDataMapper;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.screen.ComponentDataService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.DynamicEasyExcelImportUtils;
import com.yelink.dfscommon.utils.DynamicEasyExcelListener;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author yijx
 * @Date 2021-10-25 12:44
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ComponentDataServiceImpl extends ServiceImpl<ComponentDataMapper, ComponentDataEntity> implements ComponentDataService {

    private final ImportProgressService importProgressService;
    private final KafkaWebSocketPublisher kafkaWebSocketPublisher;

    private final String TIME = "数据展示时间";
    private static final String PREFIX = "#{";
    private static final String SUFFIX = "}";

    @Async
    @Transactional(rollbackFor = Exception.class)
    @Override
    public void sycImportData(String originalFilename, InputStream inputStream, String username, ComponentDataEntity dataEntity) {
        String appId = dataEntity.getAppId();
        String componentId = dataEntity.getComponentId();
        Object dataTemplate = JSONObject.parse(dataEntity.getData());
        //1、初始化锁 + 进度
        importProgressService.initLockProgress(getLock(appId, componentId), getProgress(appId, componentId));
        // 2、 删除旧数据
        this.lambdaUpdate().eq(ComponentDataEntity::getAppId, appId).eq(ComponentDataEntity::getComponentId, componentId).remove();
        try {
            //3、读取Excel数据
            byte[] stream = IoUtils.toByteArray(inputStream);
            DynamicEasyExcelListener readListener = new DynamicEasyExcelListener();
            List<Map<String, String>> dataList = DynamicEasyExcelImportUtils.parseExcelToView(stream, 0, 2, readListener);
            log.info("excel读取的数据:{}", JSON.toJSONString(dataList));
            Map<String, List<Map<String, String>>> map = dataList.stream().collect(Collectors.groupingBy(o -> o.get(TIME)));
            // 获取表头，第一行为注意事项说明，第二行为表头
            List<Map<Integer, String>> allHeadList = readListener.getHeadList();
            List<String> headList = allHeadList.get(allHeadList.size() - 1).values()
                    .stream().filter(StringUtils::isNotBlank).collect(Collectors.toList());
            List<ComponentDataEntity> list = new ArrayList<>();
            Date date = new Date();
            int successCount = 0;
            // 4、将Excel数据映射到json模板里
            for (Map.Entry<String, List<Map<String, String>>> entry : map.entrySet()) {
                // 组件某个时间点展示的一组数据 values
                List<Map<String, String>> values = entry.getValue();
                if (CollectionUtils.isEmpty(values)) {
                    continue;
                }
                JSONArray jsonArray = new JSONArray();
                ComponentDataEntity entity = ComponentDataEntity.builder().appId(appId).componentId(componentId).createBy(username)
                        .createTime(date).time(entry.getKey()).build();
                for (Map<String, String> rowValue : values) {
                    // 组件内的一条数据 rowValue
                    String data = dataEntity.getData();
                    for (String head : headList) {
                        // 组件一条数据的具体列数据 columnValue
                        String columnValue = rowValue.get(head) == null ? "" : rowValue.get(head);
                        // 解析描述中的占位符
                        String key = PREFIX + head + SUFFIX;
                        if (data.contains(key)) {
                            data = data.replace(key, columnValue);
                        }
                    }
                    if (dataTemplate instanceof JSONObject) {
                        entity.setData(data);
                    } else if (dataTemplate instanceof JSONArray) {
                        jsonArray.addAll(JSONObject.parseArray(data));
                    }
                    successCount++;
                    importProgressService.updateProgress(getProgress(appId, componentId), false, dataList.size(), successCount, 0);
                }
                if (!jsonArray.isEmpty()) {
                    entity.setData(jsonArray.toJSONString());
                }
                list.add(entity);
            }
            // 根据时间排序
            list.sort(Comparator.comparing(ComponentDataEntity::getTime));
            //5、保存数据
            this.saveBatch(list);
            // 更新进度
            importProgressService.updateProgress(getProgress(appId, componentId), true, dataList.size(), 0, 0, "");
        } catch (Exception e) {
            importProgressService.importProgressException(getProgress(appId, componentId), e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            IOUtils.closeQuietly(inputStream);
            importProgressService.releaseLock(getLock(appId, componentId));
            //6、发送websocket消息到前端
            String topic = TopicEnum.COMPONENT_DATA_TOPIC.getTopic().replace("+", appId);
            kafkaWebSocketPublisher.sendMessage(topic, MessageContent.builder()
                    .time(new Date())
                    .message(JSON.toJSONString(dataEntity))
                    .build());
        }
    }

    private String getLock(String appId, String componentId) {
        return RedisKeyPrefix.COMPONENT_DATA_IMPORT_LOCK + ":" + appId + "_" + componentId;
    }

    private String getProgress(String appId, String componentId) {
        return RedisKeyPrefix.COMPONENT_DATA_IMPORT_PROGRESS + ":" + appId + "_" + componentId;
    }

    @Override
    public ImportProgressDTO importProgress(String appId, String componentId) {
        return importProgressService.importProgress(getProgress(appId, componentId));
    }

}
