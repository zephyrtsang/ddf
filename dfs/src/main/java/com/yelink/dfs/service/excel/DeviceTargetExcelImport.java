package com.yelink.dfs.service.excel;

import cn.hutool.core.bean.BeanUtil;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.target.TargetDataTypeEnum;
import com.yelink.dfs.constant.target.TargetTypeEnum;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.excel.excel.DeviceTargetImportDTO;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.ModelEnum;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Component
public class DeviceTargetExcelImport extends AbstractExcelImport<DeviceTargetImportDTO>{
    @Resource
    private TargetModelService targetModelService;
    @Resource
    private ModelService modelService;
    @Override
    protected String lockKey() {
        return "DEVICE_TARGET_IMPORT_LOCK";
    }

    @Override
    protected String progressKey() {
        return "DEVICE_TARGET_IMPORT_PROGRESS";
    }

    @Override
    protected ImportTypeEnum importType() {
        return ImportTypeEnum.DEVICE_TARGET_IMPORT;
    }

    @Override
    protected void verifyFormat(List<DeviceTargetImportDTO> allRecord) {
        List<String> deviceModelCodes = allRecord.stream().map(DeviceTargetImportDTO::getDeviceModelCode).distinct().collect(Collectors.toList());
        Map<String, ModelEntity> modelCodeMap = modelService.getCodeMapByCodes(deviceModelCodes, ModelEnum.DEVICE);
        for (DeviceTargetImportDTO dto : allRecord) {
            StringBuilder msg = new StringBuilder();

            String deviceModelCode = dto.getDeviceModelCode();
            if(StringUtils.isEmpty(deviceModelCode)) {
                msg.append("设备模型编码不能为空\n\t");
            }else {
                ModelEntity model = modelCodeMap.get(deviceModelCode);
                if(model == null) {
                    msg.append("设备模型编码不存在\n\t");
                }else {
                    dto.setModelId(model.getId());
                }
            }

            if(StringUtils.isEmpty(dto.getTargetName())) {
                msg.append("设备编码不能为空\n\t");
            }

            String frequencyUnit = dto.getFrequencyUnit();
            if(StringUtils.isEmpty(frequencyUnit)) {
                msg.append("计算周期单位不能为空\n\t");
            }else {
                if(!Constant.HOUR.equals(frequencyUnit) && !Constant.MINUTE.equals(frequencyUnit) && !Constant.SECOND.equals(frequencyUnit)) {
                    msg.append("计算周期单位错误\n\t");
                }
            }

            Integer frequency = dto.getFrequency();
            if(frequency == null ) {
                msg.append("计算周期不能为空\n\t");
            }else if (frequency < 0) {
                msg.append("计算周期不能小于0\n\t");
            }

            String dataType = dto.getDataType();
            if(dataType == null ) {
                msg.append("数据类型不能为空\n\t");
            }else {
                TargetDataTypeEnum dataTypeEnum = TargetDataTypeEnum.getByCode(dataType);
                if(dataTypeEnum == null) {
                    msg.append("数据类型格式异常\n\t");
                }
            }

            Integer dataDecimalPoint = dto.getDataDecimalPoint();
            if(dataDecimalPoint == null) {
                dto.setDataDecimalPoint(1);
            }else if (TargetDataTypeEnum.NUMERICAL_TYPE.getCode().equals(dataType) && dataDecimalPoint < 0) {
                msg.append("小数位数不能小于0\n\t");
            }

            dto.setImportResult(msg.toString());
        }

    }


    @Override
    protected void save(DeviceTargetImportDTO record) {
        TargetModelEntity targetModel = BeanUtil.copyProperties(record, TargetModelEntity.class);
        targetModel.setTargetType(String.valueOf(TargetTypeEnum.ADMINISTRATION.getCode()));
        targetModel.setSource("自动");
        targetModelService.addAutoTarget(targetModel);
    }
}
