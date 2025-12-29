package com.yelink.dfs.service.weight;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.controller.weight.constant.WeightTypeEnum;
import com.yelink.dfs.controller.weight.dto.WeightRecordPageDto;
import com.yelink.dfs.entity.PullDownSelectorGeneralEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.BomRawMaterialEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.weight.WeightRecordEntity;
import com.yelink.dfs.entity.weight.WeightRecordExtendEntity;
import com.yelink.dfs.mapper.weight.WeightRecordMapper;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.math.RoundingMode;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @description: 称重记录
 * @author: shuang
 * @time: 2022/7/14
 */
@AllArgsConstructor
@Service
@Slf4j
public class WeightRecordServiceImpl extends ServiceImpl<WeightRecordMapper, WeightRecordEntity> implements WeightRecordService {

    private final WorkOrderService workOrderService;
    private final SysUserService sysUserService;
    private final WeightTargetService weightTargetService;
    private final BomService bomService;
    private final MaterialService materialService;

    @Override
    public Page<WeightRecordExtendEntity> pageBy(WeightRecordPageDto weightRecordPageDto) {
        Page<WeightRecordExtendEntity> page = this.baseMapper.pageBy(new Page<>(weightRecordPageDto.getCurrent(), weightRecordPageDto.getSize()), weightRecordPageDto);
        // 设置名字
        List<WeightRecordExtendEntity> records = page.getRecords();
        if (!CollectionUtils.isEmpty(records)) {
            Set<String> usernames = records.stream().map(WeightRecordEntity::getOperator).collect(Collectors.toSet());
            List<SysUserEntity> sysUserEntities = sysUserService.selectByUsernames(usernames.toArray(new String[1]));
            Map<String, String> usernameNickMap = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, SysUserEntity::getNickname));
            records.forEach(record -> record.setCreateByName(usernameNickMap.get(record.getOperator())));
        }
        return page;
    }

    @Override
    public WeightRecordExtendEntity detailById(Integer id) {
        //查询称重记录
        WeightRecordEntity weightRecordEntity = getById(id);
        if (weightRecordEntity == null) {
            throw new ResponseException(RespCodeEnum.NOT_FOUND_WEIGHT_RECORD);
        }
        //查询称重记录关联的工单
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(weightRecordEntity.getWorkOrderCode());
        MaterialEntity materialEntity = materialService.getSimpleMaterialByCode(workOrderEntity.getMaterialCode());

        //构建返回数据
        WeightRecordExtendEntity weightRecordExtendEntity = new WeightRecordExtendEntity();
        weightRecordExtendEntity.setProductCode(workOrderEntity.getMaterialCode());
        weightRecordExtendEntity.setProductName(materialEntity.getName());
        weightRecordExtendEntity.setPlanQuantity(workOrderEntity.getPlanQuantity());
        weightRecordExtendEntity.setFinishCount(workOrderEntity.getFinishCount());
        weightRecordExtendEntity.setUnqualified(workOrderEntity.getUnqualified());
        BeanUtils.copyProperties(weightRecordEntity, weightRecordExtendEntity);
        //查询更新人创建人等信息
        String createByName = Optional.ofNullable(sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, weightRecordEntity.getCreateBy()).one())
                .orElse(SysUserEntity.builder().nickname(weightRecordEntity.getCreateBy()).build()).getNickname();
        String updateByName = Optional.ofNullable(sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, weightRecordEntity.getUpdateBy()).one())
                .orElse(SysUserEntity.builder().nickname(weightRecordEntity.getUpdateBy()).build()).getNickname();
        weightRecordExtendEntity.setCreateByName(createByName);
        weightRecordExtendEntity.setUpdateByName(updateByName);
        return weightRecordExtendEntity;
    }

    @Override
    public void saveCalculationWeightRecordEntity(WeightRecordEntity weightRecordEntity) {
        // 上料防错, 校验数据
        WeightTypeEnum weightType = weightRecordEntity.getWeightType();
        if (WeightTypeEnum.FEEDING_TYPE == weightType && checkFeedingData(weightRecordEntity)) {
            throw new ResponseException("上料数据校验不正确");
        } else if (WeightTypeEnum.BLANKING_TYPE == weightType && checkBlankingData(weightRecordEntity)) {
            throw new ResponseException("下料数据校验不正确");
        } else if (WeightTypeEnum.WASTE_TYPE == weightType && checkWasteData(weightRecordEntity)) {
            throw new ResponseException("废料数据校验不正确");
        }
        save(weightRecordEntity);
        //更新称重统计指标数据
        weightTargetService.calculationWeightTarget(weightRecordEntity);
    }

    @Override
    public List<PullDownSelectorGeneralEntity> weightTypeList() {
        return Arrays.stream(WeightTypeEnum.values())
                .map(weightTypeEnum -> PullDownSelectorGeneralEntity.builder()
                        .label(weightTypeEnum.getName())
                        .value(weightTypeEnum.name())
                        .id(weightTypeEnum.ordinal())
                        .build())
                .collect(Collectors.toList());
    }

    /**
     * 上料数据校验
     *
     * @return true:校验出错,false:校验正确
     */
    private boolean checkFeedingData(WeightRecordEntity weightRecordEntity) {
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(weightRecordEntity.getWorkOrderCode());
        // 上料
        //通过工单编号查询到产品编码
        //通过产品编码找到对应的bom下的子物料，并且去匹配扫描到的物料编码，
        //如果子物料编码不存在，或者子物料的数量为负数，则上料错误
        boolean flag = false;
        BomEntity bom = bomService.getLatestBomByCode(workOrder.getMaterialCode(), workOrder.getSkuId());
        List<BomRawMaterialEntity> bomRawMaterials = bom.getBomRawMaterialEntities();
        double num = 0;
        for (BomRawMaterialEntity bomRawMaterial : bomRawMaterials) {
            if (weightRecordEntity.getMaterialCode().equals(bomRawMaterial.getCode())) {
                num = bomRawMaterial.getNum().divide(bomRawMaterial.getNumber(), 2, RoundingMode.HALF_UP).doubleValue();
                // 匹配到了
                flag = true;
                break;
            }
        }
        return !flag || num < 0;
    }

    /**
     * 下料数据校验
     *
     * @return true:校验出错,false:校验正确
     */
    private boolean checkBlankingData(WeightRecordEntity weightRecordEntity) {
        WorkOrderEntity workOrder = workOrderService.getSimpleWorkOrderByNumber(weightRecordEntity.getWorkOrderCode());
        // 下料
        //通过工单编号查询到产品编码
        //如果产品编码不相同，则下料错误
        return !weightRecordEntity.getMaterialCode().equals(workOrder.getMaterialCode());
    }

    /**
     * 废料数据校验
     *
     * @return true:校验出错,false:校验正确
     */
    private boolean checkWasteData(WeightRecordEntity weightRecordEntity) {
        WorkOrderEntity workOrderEntity = workOrderService.getSimpleWorkOrderByNumber(weightRecordEntity.getWorkOrderCode());
        // 废料
        //通过工单编号查询到产品编码
        //通过产品编码找到对应的bom下的子物料，并且去匹配扫描到的物料编码，
        //如果物料编码不存在，或者存在的物料的数量为非负数，则废料错误
        boolean flag = false;
        BomEntity bom = bomService.getLatestBomByCode(workOrderEntity.getMaterialCode(), workOrderEntity.getSkuId());
        List<BomRawMaterialEntity> bomRawMaterials = bom.getBomRawMaterialEntities();
        double num = 0;
        for (BomRawMaterialEntity bomRawMaterial : bomRawMaterials) {
            if (weightRecordEntity.getMaterialCode().equals(bomRawMaterial.getCode())) {
                // 匹配到了
                num = bomRawMaterial.getNum().divide(bomRawMaterial.getNumber(), 2, RoundingMode.HALF_UP).doubleValue();
                flag = true;
                break;
            }
        }
        return !flag || num > 0;
    }

}
