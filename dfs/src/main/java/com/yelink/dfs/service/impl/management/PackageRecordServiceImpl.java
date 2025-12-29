package com.yelink.dfs.service.impl.management;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.pack.PackageRecordTypeEnum;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfs.entity.device.DeviceSensorEntity;
import com.yelink.dfs.entity.management.PackageRecordEntity;
import com.yelink.dfs.entity.management.dto.PackageRecordExportDTO;
import com.yelink.dfs.entity.management.dto.PackagingPropertiesDTO;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.pack.PackageLevelEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialEntitySelectDTO;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.management.PackageRecordMapper;
import com.yelink.dfs.service.barcode.BarCodeService;
import com.yelink.dfs.service.device.DeviceSensorService;
import com.yelink.dfs.service.device.DeviceService;
import com.yelink.dfs.service.management.PackageRecordService;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.pack.PackageLevelService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.dto.dfs.PackageRecordAddDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-11-16 17:58
 */
@Service
@AllArgsConstructor
public class PackageRecordServiceImpl extends ServiceImpl<PackageRecordMapper, PackageRecordEntity> implements PackageRecordService {
    private DeviceService deviceService;
    private BarCodeService barCodeService;
    private DeviceSensorService deviceSensorService;
    private MaterialService materialService;
    private SysUserService sysUserService;
    private PackageLevelService packageLevelService;
    private WorkOrderService workOrderService;

    @Override
    public Page<PackageRecordEntity> getList(String workOrderNumber, String barCode, String materialName,
                                             String materialCode, Integer deviceId, String reportStartTime, String reportEndTime,
                                             Integer current, Integer size, Integer packageLevel, String productSn, String packType,
                                             String containerSn, String operatorName) {
        Page<PackageRecordEntity> page = new Page<>();
        //查询条件
        LambdaQueryWrapper<PackageRecordEntity> wrapper =
                dealSelectCriteria(workOrderNumber, barCode, materialName, materialCode, deviceId, reportStartTime,
                        reportEndTime, productSn, packType, containerSn);
        if (StringUtils.isNotBlank(operatorName)) {
            List<SysUserEntity> userEntities = sysUserService.listKeyword(operatorName);
            if (CollectionUtils.isEmpty(userEntities)) {
                return null;
            }
            List<String> userNames = userEntities.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
            wrapper.in(!CollectionUtils.isEmpty(userNames), PackageRecordEntity::getOperator, userNames);
        }
        wrapper.orderByDesc(PackageRecordEntity::getReportTime)
                .orderByDesc(PackageRecordEntity::getId);
        if (current == null || size == null) {
            List<PackageRecordEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        setDeviceName(page.getRecords());
        for (PackageRecordEntity entity : page.getRecords()) {
            List<PackagingPropertiesDTO> packagingPropertiesList = JSONArray.parseArray(entity.getPackageAttribute(), PackagingPropertiesDTO.class);
            if (!CollectionUtils.isEmpty(packagingPropertiesList)) {
                entity.setPackageAttributeMap(packagingPropertiesList);
                String str = "%s:%s";
                //拼接包装属性
                String collect = packagingPropertiesList.stream().map(o -> String.format(str, o.getName(), o.getValue())).collect(Collectors.joining(","));
                entity.setAttribute(collect);
            }
            MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(entity.getMaterialCode());
            if (materialEntity != null) {
                entity.setMaterialName(materialEntity.getName());
            }
            entity.setPackTypeName(PackageRecordTypeEnum.getNameByCode(entity.getPackType()));
            entity.setOperatorName(sysUserService.getNicknameByUsername(entity.getOperator()));
        }
        // 层级过滤
        filterLevel(page, packageLevel);
        return page;
    }

    /**
     * 层级过滤
     *
     * @param page
     * @param level
     */
    private void filterLevel(Page<PackageRecordEntity> page, Integer level) {
        List<PackageRecordEntity> pageList;
        List<PackageRecordEntity> records = page.getRecords();
        for (PackageRecordEntity record : records) {
            Integer packageLevel = null;
            PackageLevelEntity packageLevelEntity = packageLevelService.getById(record.getPackageLevelId());
            if (packageLevelEntity != null) {
                packageLevel = packageLevelEntity.getLevel();
            }
            record.setPackageLevel(packageLevel);
        }
        if (level != null) {
            pageList = records.stream().filter(o -> o.getPackageLevel().equals(level)).collect(Collectors.toList());
            page.setRecords(pageList);
        }

    }

    private void setDeviceName(List<PackageRecordEntity> records) {
        List<Integer> deviceIds = records.stream().filter(o -> o.getDeviceId() != null)
                .map(PackageRecordEntity::getDeviceId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isEmpty(deviceIds)) {
            return;
        }
        List<DeviceEntity> deviceEntities = deviceService.listByIds(deviceIds);
        Map<Integer, String> map = deviceEntities.stream().collect(Collectors.toMap(DeviceEntity::getDeviceId, DeviceEntity::getDeviceName));
        records.forEach(o -> o.setDeviceName(map.get(o.getDeviceId())));
    }

    @Override
    public void export(String workOrderNumber, String barCode, String materialName, String materialCode,
                       Integer deviceId, String reportStartTime, String reportEndTime, Integer packageLevel,
                       String productSn, String packType, String containerSn, String operator, HttpServletResponse response) throws IOException {
        //1.新建一个文件名
        String fileName = "table";
        //2.新建一个sheet名
        String sheet = "000";
        //获取相对应的数据
        Page<PackageRecordEntity> page = this.getList(workOrderNumber, barCode, materialName, materialCode, deviceId,
                reportStartTime, reportEndTime, null, null, packageLevel, productSn, packType, containerSn, operator);
        String s = JSONObject.toJSONString(page.getRecords());
        List<PackageRecordExportDTO> list = JSONArray.parseArray(s, PackageRecordExportDTO.class);
        //导出操作,
        EasyExcelUtil.export(response, fileName, sheet, list, PackageRecordExportDTO.class);

    }


    private LambdaQueryWrapper<PackageRecordEntity> dealSelectCriteria(String workOrderNumber, String barCode, String materialName,
                                                                       String materialCode, Integer deviceId, String reportStartTime,
                                                                       String reportEndTime, String productSn, String packType, String containerSn) {
        LambdaQueryWrapper<PackageRecordEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.eq(wrapper,PackageRecordEntity::getIsDelete, Constant.ZERO);
        WrapperUtil.like(wrapper, PackageRecordEntity::getWorkOrderNumber, workOrderNumber);
        WrapperUtil.like(wrapper, PackageRecordEntity::getBarCode, barCode);
        WrapperUtil.like(wrapper, PackageRecordEntity::getMaterialCode, materialCode);
        WrapperUtil.like(wrapper, PackageRecordEntity::getDeviceId, deviceId);
        wrapper.like(StringUtils.isNotBlank(productSn), PackageRecordEntity::getProductSn, productSn);
        wrapper.like(StringUtils.isNotBlank(containerSn), PackageRecordEntity::getContainerSn, containerSn);
        if (StringUtils.isNotBlank(packType)) {
            List<String> packTypes = Arrays.asList(packType.split(com.yelink.dfscommon.constant.Constant.SEP));
            wrapper.in(!CollectionUtils.isEmpty(packTypes), PackageRecordEntity::getPackType, packTypes);
        }
        //使用物料条件查询
        MaterialEntitySelectDTO materialFields = new MaterialEntitySelectDTO();
        materialFields.setName(materialName);
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder()
                .materialFields(materialFields).build();
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            List<Integer> skuIds = skuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(materialCodes) && com.baomidou.mybatisplus.core.toolkit.CollectionUtils.isEmpty(skuIds)) {
                wrapper.isNull(PackageRecordEntity::getId);
            }
            wrapper.in(CollectionUtils.isNotEmpty(materialCodes), PackageRecordEntity::getMaterialCode, materialCodes);
        }

        //上报时间
        if (StringUtils.isNotBlank(reportStartTime) && StringUtils.isNotBlank(reportEndTime)) {
            wrapper.between(PackageRecordEntity::getReportTime, reportStartTime, reportEndTime);
        }
        return wrapper;
    }


    /**
     * 添加扫码和称重匹配的数据
     *
     * @param entity
     */
    @Override
    public void addScanAndWeight(PackageRecordEntity entity, String weighingEui) {
        String barCode = entity.getBarCode();
        //查工单
        BarCodeEntity barCodeEntity = barCodeService.getBarCodeByCode(barCode);
        if (barCodeEntity != null) {
            entity.setMaterialCode(barCodeEntity.getMaterialCode());
            String materialName = materialService.lambdaQuery().select(MaterialEntity::getName)
                    .eq(MaterialEntity::getCode, barCodeEntity.getMaterialCode()).one().getName();
            entity.setMaterialName(materialName);
        }
        //查设备
        List<DeviceSensorEntity> list = deviceSensorService.getDeviceSensorEntity(weighingEui);
        if (!CollectionUtils.isEmpty(list)) {
            entity.setDeviceId(list.get(0).getDeviceId());
        }
        this.save(entity);
    }

    @Override
    public void batchAdd(List<PackageRecordAddDTO> batchAdds) {
        if (CollectionUtils.isEmpty(batchAdds)) {
            return;
        }
        List<PackageRecordEntity> records = new ArrayList<>();
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(batchAdds.get(0).getWorkOrderNumber());
        for (PackageRecordAddDTO batchAdd : batchAdds) {
            if (StringUtils.isBlank(batchAdd.getMaterialCode())) {
                batchAdd.setMaterialCode(workOrder.getMaterialCode());
            }
            records.add(PackageRecordEntity.builder()
                    .workOrderNumber(batchAdd.getWorkOrderNumber())
                    .productSn(batchAdd.getSn())
                    .packType(batchAdd.getPackType())
                    .packageLevelId(batchAdd.getPackageLevelId())
                    .containerSn(batchAdd.getBoxNumber())
                    .materialCode(batchAdd.getMaterialCode())
                    .reportTime(new Date())
                    .operator(batchAdd.getUsername())
                    .number(batchAdd.getNumber())
                    .weight(batchAdd.getWeight())
                    .lineId(batchAdd.getLineId())
                    .fid(batchAdd.getFid())
                    .build());
        }
        this.saveBatch(records);
    }
}
