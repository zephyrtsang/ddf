package com.yelink.dfs.service.impl.iot;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.iot.WorkOrderBarcodeEntity;
import com.yelink.dfs.mapper.iot.WorkOrderBarcodeMapper;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.iot.WorkOrderBarcodeService;
import com.yelink.dfs.service.model.FacilitiesService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.PageData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Service
 *
 * @author zhuang
 * @Date 2022-01-20 17:20
 */
@Service
@Slf4j
@AllArgsConstructor
public class WorkOrderBarcodeServiceImpl extends ServiceImpl<WorkOrderBarcodeMapper, WorkOrderBarcodeEntity> implements WorkOrderBarcodeService {

    private ProductFlowCodeService productFlowCodeService;
    private final FacilitiesService facilitiesService;

    /**
     * 通过条码获取工单号
     *
     * @param barcode
     */
    @Override
    public String getWorkOrderByBarcode(String barcode) {
        if (StringUtils.isBlank(barcode)) {
            return null;
        }
        LambdaQueryWrapper<ProductFlowCodeEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ProductFlowCodeEntity::getProductFlowCode, barcode);
        ProductFlowCodeEntity entity;
        try {
            entity = productFlowCodeService.getOne(wrapper);
        } catch (Exception e) {
            throw new ResponseException(barcode + "条码存在多条绑定记录");
        }
        return entity == null ? null : entity.getRelationNumber();
    }

    /**
     * 获取工单成品码
     */
    @Override
    public PageData<WorkOrderBarcodeEntity> getBarcodeEntities(Integer current, Integer size, String workOrderNumber, String barcode) {
        LambdaQueryWrapper<WorkOrderBarcodeEntity> barcodeWrapper = new LambdaQueryWrapper<>();
        barcodeWrapper.eq(WorkOrderBarcodeEntity::getWorkOrderNum, workOrderNumber);
        barcodeWrapper.eq(WorkOrderBarcodeEntity::getBarcode, barcode);
        Page<WorkOrderBarcodeEntity> page = this.page(new Page<>(current, size));
        List<WorkOrderBarcodeEntity> barcodeEntities = page.getRecords();
        if (!CollectionUtils.isEmpty(barcodeEntities)) {
            for (WorkOrderBarcodeEntity barcodeEntity : barcodeEntities) {
                // 获取工位名称
                if (barcodeEntity.getInputFid() != null) {
                    String inputFname = facilitiesService.getNameById(barcodeEntity.getInputFid());
                    barcodeEntity.setInputFname(inputFname);
                }
                if (barcodeEntity.getProduceFid() != null) {
                    String produceFname = facilitiesService.getNameById(barcodeEntity.getProduceFid());
                    barcodeEntity.setProduceFname(produceFname);
                }
            }
        }
        return new PageData<>(current, size, Long.valueOf(page.getTotal()).intValue(), page.getRecords());
    }
}
