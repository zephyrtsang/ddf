package com.yelink.dfs.service.impl.screen;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.screen.ScreenConstant;
import com.yelink.dfs.constant.screen.ScreenShowTypeEnum;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.entity.screen.ConfigYzjScreenEntity;
import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.mapper.screen.ConfigYzjScreenMapper;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.screen.ConfigYzjScreenService;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.utils.ExcelUtil;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Date;
import java.util.List;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-06-03 11:57
 */
@Service
@AllArgsConstructor
public class ConfigYzjScreenServiceImpl extends ServiceImpl<ConfigYzjScreenMapper, ConfigYzjScreenEntity> implements ConfigYzjScreenService {

    private DeviceService deviceService;
    private ModelService modelService;
    private TargetModelService targetModelService;
    private DictService dictService;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void importFile(MultipartFile file) throws IOException {
        // 清空配置表数据
        this.remove(new QueryWrapper<>());
        List<List<String>> lists = ExcelUtil.excelImport(file);
        String screenName = null;
        for (int i = 1; i < lists.size(); i++) {
            List<String> strings = lists.get(i);
            String eui = strings.get(0);
            if (StringUtils.isEmpty(eui)) {
                continue;
            }
            if (!StringUtils.isEmpty(strings.get(1))) {
                screenName = strings.get(1);
            }
            String modelName = strings.get(2);
            String deviceName = strings.get(3);
            String showTypeName = strings.get(4);
            String targetChineseName = strings.get(5);
            String userName = strings.get(6);
            String gridName = strings.get(7);
            // 获取设备实体
            LambdaQueryWrapper<DeviceEntity> deviceWrapper = new LambdaQueryWrapper<>();
            deviceWrapper.eq(DeviceEntity::getDeviceName, deviceName);
            List<DeviceEntity> deviceList = deviceService.list(deviceWrapper);
            if (CollectionUtils.isEmpty(deviceList)) {
                throw new ResponseException(RespCodeEnum.NOT_EXIST_DEVICE.getMsgDes() + ":" + deviceName);
            }
            // 获取模型实体
            LambdaQueryWrapper<ModelEntity> modelWrapper = new LambdaQueryWrapper<>();
            modelWrapper.eq(ModelEntity::getName, modelName)
                    .eq(ModelEntity::getType, ScreenConstant.DEVICE);
            ModelEntity modelEntity = modelService.getOne(modelWrapper);
            if (modelEntity == null) {
                throw new ResponseException(RespCodeEnum.NOT_EXIST_MODEL.getMsgDes() + ":" + modelName);
            }
            // 获取指标实体
            StringBuilder sb = new StringBuilder();
            switch (showTypeName) {
                // 自动采集指标 详情
                case Constant.DETAIL:
                    dealSbWhenTypeNameEqualToDetail(targetChineseName, modelEntity, sb);
                    break;
                // 图表
                case Constant.CHART:
                    // 手动采集指标
                    dealSbWhenTypeNameEqualToChart(targetChineseName, modelEntity, sb);
                    break;
                // 人员信息
                case Constant.USER:
                    sb.append(userName).append(",");
                    break;
                // 多图表
                case Constant.CHATS:
                    dealSbWhenTypeNameEqualToDetail(targetChineseName, modelEntity, sb);
                    break;
                // 告警信息、灯检图表、产线联动、日告警TOP10、月告警TOP10
                default:
                    sb.append(",");
            }
            sb.deleteCharAt(sb.length() - 1);
            ConfigYzjScreenEntity screenEntity = ConfigYzjScreenEntity.builder()
                    .deviceId(deviceList.get(0).getDeviceId())
                    .deviceName(deviceName)
                    .eui(eui)
                    .screenName(screenName)
                    .modelId(modelEntity.getId())
                    .targetName(sb.toString())
                    .targetCnname(targetChineseName)
                    .type(ScreenShowTypeEnum.getCodeByName(showTypeName))
                    .gridName(gridName)
                    .createDate(new Date())
                    .build();
            this.save(screenEntity);
        }
    }

    private void dealSbWhenTypeNameEqualToChart(String targetChineseName, ModelEntity modelEntity, StringBuilder sb) {
        if (targetChineseName.equals(Constant.OEE)) {
            sb.append(Constant.OEE);
            sb.append(",");
        } else {
            LambdaQueryWrapper<TargetModelEntity> targetModelWrapper = new LambdaQueryWrapper<>();
            targetModelWrapper.eq(TargetModelEntity::getTargetCnname, targetChineseName);
            targetModelWrapper.eq(TargetModelEntity::getModelId, modelEntity.getId());
            TargetModelEntity targetModelEntity = targetModelService.getOne(targetModelWrapper);
            if (targetModelEntity != null) {
                sb.append(targetModelEntity.getTargetName());
                sb.append(",");
            } else {
                throw new ResponseException(RespCodeEnum.NOT_EXIST_TARGET.getMsgDes() + ":" + targetChineseName);
            }
        }
    }

    private void dealSbWhenTypeNameEqualToDetail(String targetChineseName, ModelEntity modelEntity, StringBuilder sb) {
        String[] split = targetChineseName.split(",");
        for (String targetCName : split) {
            //自动指标
            LambdaQueryWrapper<TargetModelEntity> targetModelWrapper = new LambdaQueryWrapper<>();
            targetModelWrapper.eq(TargetModelEntity::getTargetCnname, targetCName);
            targetModelWrapper.eq(TargetModelEntity::getModelId, modelEntity.getId());
            TargetModelEntity targetModelEntity = targetModelService.getOne(targetModelWrapper);
            // 为空则跳出循环
            if (targetModelEntity == null) {
                //手动指标
                LambdaQueryWrapper<DictEntity> dictWrapper = new LambdaQueryWrapper<>();
                dictWrapper.eq(DictEntity::getName, targetCName);
                dictWrapper.eq(DictEntity::getDes, modelEntity.getId());
                DictEntity dictEntity = dictService.getOne(dictWrapper);
                if (dictEntity != null) {
                    sb.append(dictEntity.getCode());
                    sb.append(",");
                } else {
                    throw new ResponseException(RespCodeEnum.NOT_EXIST_TARGET.getMsgDes() + ":" + targetCName);
                }
            } else {
                sb.append(targetModelEntity.getTargetName());
                sb.append(",");
            }
        }
    }
}
