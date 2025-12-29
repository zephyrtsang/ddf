package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.model.dto.InstanceDTO;
import com.yelink.dfs.entity.work.calendar.WorkCalendarDownEntity;
import com.yelink.dfs.entity.work.calendar.WorkCalendarEntity;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.work.calendar.WorkCalendarDownService;
import com.yelink.dfs.service.work.calendar.WorkCalendarService;
import com.yelink.dfscommon.api.dfs.WorkCalendarInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author sunwu
 * @Date 2023/1/4 17:33
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerWorkCalendarController implements WorkCalendarInterface {

    private final ModelService modelService;
    private final WorkCalendarService workCalendarService;
    private final WorkCalendarDownService workCalendarDownService;


    @Override
    public ResponseData listWorkCalendar(Integer instanceId, String modelType) {
        Date now = new Date();
        List<InstanceDTO> instanceTree = modelService.getInstanceTree(modelType);
        List<InstanceDTO> list = modelService.traceInstanceTree(instanceTree, instanceId, modelType);
        if (!CollectionUtils.isEmpty(list)) {
            for (InstanceDTO instanceDTO : list) {
                String currentModelType = instanceDTO.getModelType();
                Integer currentInstanceId = instanceDTO.getInstanceId();
                List<WorkCalendarEntity> calendarEntities = workCalendarService.getWorkCalendarEntities(currentModelType, currentInstanceId, now);
                if (!CollectionUtils.isEmpty(calendarEntities)) {
                    return ResponseData.success(calendarEntities);
                }
            }
        }
        return ResponseData.success();
    }

    @Override
    public ResponseData listWorkCalendarDown(Integer instanceId, String modelType) {
        List<InstanceDTO> instanceTree = modelService.getInstanceTree(modelType);
        List<InstanceDTO> list = modelService.traceInstanceTree(instanceTree, instanceId, modelType);
        if (!CollectionUtils.isEmpty(list)) {
            for (InstanceDTO instanceDTO : list) {
                String currentModelType = instanceDTO.getModelType();
                Integer currentInstanceId = instanceDTO.getInstanceId();
                Page<WorkCalendarDownEntity> downPage = workCalendarDownService.getList(currentModelType, currentInstanceId, null, null);
                List<WorkCalendarDownEntity> calendarEntities = downPage.getRecords();

                if (!CollectionUtils.isEmpty(calendarEntities)) {
                    return ResponseData.success(calendarEntities);
                }
            }
        }
        return ResponseData.success();
    }
}
