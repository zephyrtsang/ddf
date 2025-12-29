package com.yelink.dfs.service.impl.furnace;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.SocketMessageType;
import com.yelink.dfs.constant.furnace.LaboratoryStateEnum;
import com.yelink.dfs.constant.model.ModelIdEnum;
import com.yelink.dfs.constant.target.TargetConst;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.dto.IndicatorEntityDTO;
import com.yelink.dfs.entity.furnace.ConfigDefValEntity;
import com.yelink.dfs.entity.furnace.FurnaceEntity;
import com.yelink.dfs.entity.furnace.LaboratoryReportEntity;
import com.yelink.dfs.entity.furnace.SecondaryMaterialEntity;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportAndMaterialDto;
import com.yelink.dfs.entity.furnace.dto.LaboratoryReportDto;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.mapper.device.DeviceMapper;
import com.yelink.dfs.mapper.device.IndicatorMapper;
import com.yelink.dfs.mapper.furnace.SecondaryMaterialMapper;
import com.yelink.dfs.service.device.IndicatorService;
import com.yelink.dfs.service.furnace.ConfigDefValService;
import com.yelink.dfs.service.furnace.FurnaceService;
import com.yelink.dfs.service.furnace.LaboratoryReportService;
import com.yelink.dfs.service.furnace.SecondaryMaterialService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.DataConversionUtil;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-03 16:11
 */
@Service
@AllArgsConstructor
public class SecondaryMaterialServiceImpl extends ServiceImpl<SecondaryMaterialMapper, SecondaryMaterialEntity> implements SecondaryMaterialService {

    private LaboratoryReportService laboratoryReportService;
    private DeviceMapper deviceMapper;
    private IndicatorMapper indicatorMapper;
    private BomService bomService;
    private WorkOrderService workOrderService;
    private ConfigDefValService configDefValService;
    private MaterialService materialService;
    private FurnaceService furnaceService;
    private KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private IndicatorService indicatorService;

    @Override
    public LaboratoryReportAndMaterialDto getNewestTestAndMaterial(String furnaceCode, Integer fid) {
        //找到未提交的那条数据
        return this.getOneReportAndMaterialDto(furnaceCode, null);
    }

    @Override
    public List<LaboratoryReportDto> getAllTestAndMaterial(String furnaceCode, Integer fid) {
        //找到炉次对应的所有化验
        LambdaQueryWrapper<LaboratoryReportEntity> laboratoryReportWrapper = new LambdaQueryWrapper<>();
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode);
        laboratoryReportWrapper.eq(LaboratoryReportEntity::getFid, fid);
        List<LaboratoryReportEntity> list = laboratoryReportService.list(laboratoryReportWrapper);
        List<LaboratoryReportDto> resultList = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return resultList;
        }
        for (LaboratoryReportEntity laboratoryReportEntity : list) {
            LaboratoryReportDto dto = laboratoryReportService.getNewestVal(laboratoryReportEntity);
            resultList.add(dto);

        }
        return resultList;
    }

    /**
     * 获取一条物料信息和出钢量信息
     *
     * @param furnaceCode
     * @param seq
     * @return
     * @author huangxiaocheng
     */
    private LaboratoryReportAndMaterialDto getOneReportAndMaterialDto(String furnaceCode, Integer seq) {
        LambdaQueryWrapper<SecondaryMaterialEntity> qw = new LambdaQueryWrapper<>();

        qw.eq(SecondaryMaterialEntity::getFurnaceCode, furnaceCode);
        if (seq != null) {
            qw.eq(SecondaryMaterialEntity::getSeq, seq);
        } else {
            //不穿seq的话就找没有绑定seq的数据
            qw.isNull(SecondaryMaterialEntity::getSeq);
        }

        List<SecondaryMaterialEntity> list = this.list(qw);
        if (!CollectionUtils.isEmpty(list)) {
            for (SecondaryMaterialEntity secondaryMaterialEntity : list) {
                getMaterialInfo(secondaryMaterialEntity, null);
            }
        }
        // 获取实际出钢量
        Double tappingCapacityVal = null;
        if (!CollectionUtils.isEmpty(list)) {
            tappingCapacityVal = list.get(0).getTappingCapacityVal();
        }

        return LaboratoryReportAndMaterialDto.builder()
                .materialEntities(list)
                .tappingCapacityVal(tappingCapacityVal)
                .build();
    }

    @Override
    public void confirmMaterialInfo(String furnaceCode, Integer fid, Integer sequence) {
        LambdaUpdateWrapper<LaboratoryReportEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(LaboratoryReportEntity::getFurnaceCode, furnaceCode)
                .eq(LaboratoryReportEntity::getFid, fid)
                .eq(LaboratoryReportEntity::getSequence, sequence)
                .set(LaboratoryReportEntity::getState, LaboratoryStateEnum.AFFIRM.getCode());
        laboratoryReportService.update(uw);
    }

    @Override
    public SecondaryMaterialEntity refreshWeigh(Integer id) {
        SecondaryMaterialEntity entity = this.getById(id);
        List<DeviceEntity> deviceEntities = deviceMapper.getDeviceByModelCode(ModelIdEnum.ELECTRONIC_SCALE.getCode());
        if (CollectionUtils.isEmpty(deviceEntities)) {
            throw new ResponseException(RespCodeEnum.STOCK_STATE_UPDATE_WRONGFUL);
        }
        // 获取电子秤指标表的最新值，更新到该条数据上去
        IndicatorEntityDTO tableDTO = indicatorService.getFieldNameAndTableName(TargetConst.ALLOY_ADDITION_WEIGHT);
        String fieldName = tableDTO.getFieldName();
        String tableName = tableDTO.getTableName();

        IndicatorEntityDTO dto = indicatorMapper.getNewVal(tableName, fieldName, deviceEntities.get(0).getDeviceId());
        LambdaUpdateWrapper<SecondaryMaterialEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(SecondaryMaterialEntity::getId, id)
                .set(SecondaryMaterialEntity::getWeigh, Double.valueOf(dto == null ? Constant.ZERO_VALUE : dto.getDataVal()));
        this.update(uw);
        return entity;
    }

    @Override
    public void confirmAddMaterial(Integer id) {
        LambdaUpdateWrapper<SecondaryMaterialEntity> uw = new LambdaUpdateWrapper<>();
        uw.eq(SecondaryMaterialEntity::getId, id)
                .set(SecondaryMaterialEntity::getIsAdd, true);
        this.update(uw);
    }


    /**
     * 获取辅料信息
     */
    private void getMaterialInfo(SecondaryMaterialEntity secondaryMaterialEntity, Integer refiningFurnaceFid) {
        // 获取辅料其他信息
        LambdaQueryWrapper<MaterialEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(MaterialEntity::getCode, secondaryMaterialEntity.getMaterialCode());
        MaterialEntity materialEntity = materialService.getOne(qw);
        if (materialEntity == null) {
            return;
        }
        secondaryMaterialEntity.setMaterialName(materialEntity.getName());
        secondaryMaterialEntity.setMaterialStandard(materialEntity.getStandard());
        secondaryMaterialEntity.setMaterialUnit(materialEntity.getComp());
        // 如果辅料实际添加量为空，则获取缺省值
        if (secondaryMaterialEntity.getCorrectionValue() == null) {
            LambdaQueryWrapper<ConfigDefValEntity> configQw = new LambdaQueryWrapper<>();
            configQw.eq(ConfigDefValEntity::getCode, secondaryMaterialEntity.getMaterialCode())
                    .eq(ConfigDefValEntity::getFid, secondaryMaterialEntity.getFid());
            ConfigDefValEntity defValEntity = configDefValService.getOne(configQw);
            // 更新辅料的缺省值
            secondaryMaterialEntity.setCorrectionValue(defValEntity == null ? null : defValEntity.getDefVal());
            this.updateById(secondaryMaterialEntity);
        }
        //如果精炼炉环节辅料实际添加量为空，则获取缺省值
        if (secondaryMaterialEntity.getRefiningFurnaceVal() == null && refiningFurnaceFid != null) {
            ConfigDefValEntity defValEntity = configDefValService.getByFidCode(secondaryMaterialEntity.getMaterialCode(), refiningFurnaceFid);
            secondaryMaterialEntity.setRefiningFurnaceVal(defValEntity == null ? null : defValEntity.getDefVal());
            this.updateById(secondaryMaterialEntity);
        }
    }


    @Override
    public SecondaryMaterialEntity getEntityById(Integer id) {
        SecondaryMaterialEntity materialEntity = this.getById(id);
        getMaterialInfo(materialEntity, null);
        return materialEntity;
    }

    @Override
    public void submitMessage(LaboratoryReportAndMaterialDto dto, Integer fid, String furanceCode) {
        kafkaWebSocketPublisher.sendMessage(TopicEnum.SECONDARY_MATERIAL_TOPIC.getTopic().replace("+", fid + furanceCode),
                MessageContent.builder()
                        .time(new Date())
                        .messageType(SocketMessageType.FURNACE_MATERIAL.getType())
                        .message(JSON.toJSONString(dto))
                        .build());
    }

    @Override
    public List<SecondaryMaterialEntity> getConfirmMaterialByFurnace() {
        FurnaceEntity furnaceEntity = furnaceService.getNewestFurnaceEntity();
        if (furnaceEntity == null) {
            return null;
        }
        LambdaQueryWrapper<SecondaryMaterialEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SecondaryMaterialEntity::getFid, furnaceEntity.getFid())
                .eq(SecondaryMaterialEntity::getFurnaceCode, furnaceEntity.getFurnaceCode())
                .orderByDesc(SecondaryMaterialEntity::getCreateTime);
        List<SecondaryMaterialEntity> list = this.list(qw);
        if (!CollectionUtils.isEmpty(list)) {
            for (SecondaryMaterialEntity secondaryMaterialEntity : list) {
                getMaterialInfo(secondaryMaterialEntity, null);
            }
        }
        return list;
    }

    @Override
    public List<SecondaryMaterialEntity> getMaterialListByWorkOrder(String workOrderNumber, Integer fid, String furnaceCode, Integer refiningFurnaceFid) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(workOrderNumber);
        if (workOrderEntity == null) {
            return new ArrayList<>();
        }
        BomEntity bomEntity = bomService.getLatestBomByCode(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId());
        List<String> materialCodeCollect = bomEntity.getBomRawMaterialEntities().stream().map(BomRawMaterialEntity::getCode).collect(Collectors.toList());
        QueryWrapper<SecondaryMaterialEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(SecondaryMaterialEntity::getFid, fid)
                .eq(SecondaryMaterialEntity::getFurnaceCode, furnaceCode)
                .in(SecondaryMaterialEntity::getMaterialCode, materialCodeCollect);
        List<SecondaryMaterialEntity> list = this.list(wrapper);
        if (!CollectionUtils.isEmpty(list)) {
            for (SecondaryMaterialEntity secondaryMaterialEntity : list) {
                getMaterialInfo(secondaryMaterialEntity, refiningFurnaceFid);
            }
        }
        return list;
    }
}
