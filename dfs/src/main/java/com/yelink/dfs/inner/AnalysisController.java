package com.yelink.dfs.inner;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.model.FacilitiesTypeEnum;
import com.yelink.dfs.constant.sensor.SensorParamEnum;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.model.FacilitiesEntity;
import com.yelink.dfs.entity.target.TargetDictEntity;
import com.yelink.dfs.entity.target.record.RecordYzjSpecialTargetEntity;
import com.yelink.dfs.entity.target.record.SterilizationLimitSettingEntity;
import com.yelink.dfs.entity.target.record.YzjSpecialTargetReferenceEntity;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfs.service.target.TargetDictService;
import com.yelink.dfs.service.target.record.RecordYzjSpecialTargetService;
import com.yelink.dfs.service.target.record.SterilizationLimitSettingService;
import com.yelink.dfs.service.target.record.YzjSpecialTargetReferenceService;
import com.yelink.dfscommon.api.dfs.AnalysisInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;

/**
 * @author huangxiaocheng
 * @description: 专家分析系统统一对外接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class AnalysisController implements AnalysisInterface {

    private YzjSpecialTargetReferenceService yzjSpecialTargetReferenceService;
    private RecordYzjSpecialTargetService recordYzjSpecialTargetService;
    private IndicatorService indicatorService;
    private TargetDictService targetDictService;
    private SterilizationLimitSettingService sterilizationLimitSettingService;
    private FurnaceService furnaceService;
    private FacilitiesService facilitiesService;

    /**
     * 获取指标参考值
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public ResponseData listReferenceByState(@RequestParam(defaultValue = "10", value = "pageSize") int pageSize,
                                             @RequestParam(defaultValue = "1", value = "currentPage") int currentPage) {
        //查找所有
        Page<YzjSpecialTargetReferenceEntity> page = yzjSpecialTargetReferenceService.page(new Page<>(currentPage, pageSize));
        return ResponseData.success(page);
    }

    /**
     * 拿到需要展示的指标
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public ResponseData getShowReference() {
        //找到需要展示的指标
        LambdaQueryWrapper<YzjSpecialTargetReferenceEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(YzjSpecialTargetReferenceEntity::getState, 1);
        List<YzjSpecialTargetReferenceEntity> list = yzjSpecialTargetReferenceService.list(wrapper);
        JSONArray jsonArray = JSONArray.parseArray(JSONObject.toJSONString(list));
        return ResponseData.success(jsonArray);
    }

    /**
     * 拿到符合条件的指标记录
     *
     * @return
     * @author huangxiaocheng
     */
    @Override
    public ResponseData getShowTarget(String batches, Date startTime, Date endTime, String targetName) {
        //找到所有符合条件的指标值
        LambdaQueryWrapper<RecordYzjSpecialTargetEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordYzjSpecialTargetEntity::getTargetName, targetName);
        if (StringUtils.isNotBlank(batches)) {
            String[] batchList = batches.split(",");
            wrapper.in(RecordYzjSpecialTargetEntity::getBatch, batchList);
        }
        if (startTime != null) {
            wrapper.ge(RecordYzjSpecialTargetEntity::getTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(RecordYzjSpecialTargetEntity::getTime, endTime);
        }
        wrapper.orderByAsc(RecordYzjSpecialTargetEntity::getBatch);
        List<RecordYzjSpecialTargetEntity> valueList = recordYzjSpecialTargetService.list(wrapper);
        JSONArray jsonArray = JSONArray.parseArray(JSONObject.toJSONString(valueList));
        return ResponseData.success(jsonArray);
    }

    /**
     * 根据指标名和批次拿到特殊指标集合
     *
     * @param targetName
     * @param batches
     * @return
     * @author huangxiaocheng
     */
    @Override
    public ResponseData getListByTargetAndBatch(String targetName, String batches) {
        LambdaQueryWrapper<RecordYzjSpecialTargetEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordYzjSpecialTargetEntity::getTargetName, targetName);
        if (StringUtils.isNotBlank(batches)) {
            String[] batchList = batches.split(",");
            wrapper.in(RecordYzjSpecialTargetEntity::getBatch, batchList);
        }
        wrapper.orderByAsc(RecordYzjSpecialTargetEntity::getBatch);
        List<RecordYzjSpecialTargetEntity> valueList = recordYzjSpecialTargetService.list(wrapper);
        JSONArray jsonArray = JSONArray.parseArray(JSONObject.toJSONString(valueList));
        return ResponseData.success(jsonArray);
    }

    /**
     * 获取指标的对应的最新值
     *
     * @param deviceId
     * @param targetName
     * @param batch
     * @return
     * @author huangxiaocheng
     */
    @Override
    public ResponseData getNewValByBatch(String targetName, Integer deviceId, String batch) {
        return ResponseData.success(JSONObject.parseObject(JSONObject.toJSONString(indicatorService.getNewValByBatch(targetName, deviceId, batch))));
    }

    @Override
    public ResponseData getTargetRecords(Integer deviceId, String targetName, Integer limit, Date startTime) {
        List<IndicatorEntityDTO> records = indicatorService.getTargetRecords(deviceId, targetName, limit, startTime);
        JSONArray jsonArray = JSONArray.parseArray(JSONObject.toJSONString(records));
        return ResponseData.success(jsonArray);
    }


    /**
     * 获取设备相关参考值
     */
    @Override
    public ResponseData getSterilizationLimit(String targetName, String batch) {
        QueryWrapper<SterilizationLimitSettingEntity> wrapper = new QueryWrapper<>();
        if (StringUtils.isEmpty(batch)) {
            wrapper.lambda().eq(SterilizationLimitSettingEntity::getTargetName, targetName)
                    .isNull(SterilizationLimitSettingEntity::getBatch);
        } else {
            wrapper.lambda().eq(SterilizationLimitSettingEntity::getTargetName, targetName)
                    .eq(SterilizationLimitSettingEntity::getBatch, batch);
        }
        SterilizationLimitSettingEntity settingEntity = sterilizationLimitSettingService.getOne(wrapper);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(settingEntity));
        return ResponseData.success(jsonObject);
    }

    @Override
    public ResponseData getTargetDictEntity(String targetName) {
        QueryWrapper<TargetDictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(TargetDictEntity::getTargetName, targetName);
        TargetDictEntity targetDictEntity = targetDictService.getOne(queryWrapper);
        JSONObject jsonObject = JSONObject.parseObject(JSONObject.toJSONString(targetDictEntity));
        return ResponseData.success(jsonObject);
    }

    @Override
    public ResponseData setSterilizationUpperLowerLimit(Object param) {
        SterilizationLimitSettingEntity settingEntity = JacksonUtil.convertObject(param, SterilizationLimitSettingEntity.class);
        String ename = SensorParamEnum.getCodeByName(settingEntity.getTargetName());
        settingEntity.setTargetName(ename);
        sterilizationLimitSettingService.saveOrUpdate(settingEntity);
        return ResponseData.success();
    }

    @Override
    public ResponseData getBatchByTime(String targetName, String theSterilizationEndTime, Integer deviceId) {
        if (StringUtils.isEmpty(theSterilizationEndTime)) {
            return ResponseData.success();
        }
        IndicatorEntityDTO dto = indicatorService.getFieldNameAndTableName(targetName);
        String tableName = dto.getTableName();
        return ResponseData.success(indicatorService.getBatchByTime(tableName, theSterilizationEndTime, deviceId));
    }

    @Override
    public ResponseData getPowerByDate(Integer fid, String dateString) {
        LambdaQueryWrapper<FurnaceEntity> wrapper = new LambdaQueryWrapper<>();
        Date date = DateUtil.parse(dateString, DateUtil.DATETIME_FORMAT_ZERO);
        Date startDate = DateUtil.formatToDate(date, DateUtil.DATETIME_FORMAT_ZERO);
        Date dateTemp = DateUtil.addDate(date, 1);
        wrapper.ge(FurnaceEntity::getEndTime, startDate);
        wrapper.le(FurnaceEntity::getEndTime, dateTemp);
        List<FurnaceEntity> list = furnaceService.list(wrapper);
        if (CollectionUtils.isEmpty(list)) {
            return ResponseData.success();
        }
        return ResponseData.success(list);

    }

    @Override
    public ResponseData getFacList() {
        LambdaQueryWrapper<FacilitiesEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(FacilitiesEntity::getTypeOneCode, FacilitiesTypeEnum.CUBICLE.getCode());
        List<FacilitiesEntity> resultList = facilitiesService.list(wrapper);
        return ResponseData.success(resultList);
    }
}
