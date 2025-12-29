package com.yelink.dfs.service.impl.product;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfs.entity.order.dto.WorkOrderSelectDTO;
import com.yelink.dfs.entity.product.CraftProcedureEntity;
import com.yelink.dfs.entity.product.ProductEntity;
import com.yelink.dfs.mapper.product.ProductMapper;
import com.yelink.dfs.service.order.WorkOrderService;
import com.yelink.dfs.service.product.ProductService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.entity.ams.ProductOrderEntity;
import com.yelink.dfscommon.entity.ams.ProductOrderMaterialEntity;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import com.yelink.dfscommon.utils.WrapperUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-03-08 09:32
 */
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, ProductEntity> implements ProductService {
    @Resource
    private ProductMapper productMapper;
    @Resource
    @Lazy
    private WorkOrderService workOrderService;

    @Override
    public Page<ProductEntity> list(String name, String code, Integer currentPage, Integer size) {
        QueryWrapper<ProductEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<ProductEntity> lambda = wrapper.lambda();
        WrapperUtil.like(lambda, ProductEntity::getProductName, name);
        WrapperUtil.like(lambda, ProductEntity::getProductCode, code);
        lambda.orderByDesc(ProductEntity::getCreateDate)
                .orderByDesc(ProductEntity::getProductId);
        if (currentPage == null || size == null) {
            //查询全部产品
            List<ProductEntity> list = productMapper.selectList(wrapper);
            Page<ProductEntity> page = new Page<>(1, list.size(), list.size());
            page.setRecords(list);
            return page;
        } else {
            Page<ProductEntity> page = new Page<>(currentPage, size);
            page = productMapper.selectPage(page, wrapper);
            return page;
        }


    }

    @Override
    public ProductEntity getOneByCode(String productCode) {
        QueryWrapper<ProductEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<ProductEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, ProductEntity::getProductCode, productCode);
        return productMapper.selectOne(wrapper);
    }

    @Override
    public ProductEntity selectByCode(String productCode) {
        QueryWrapper<ProductEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(ProductEntity::getProductCode, productCode);
        return getOne(queryWrapper);
    }

    @Override
    public boolean saveEntity(ProductEntity product) {
        LambdaUpdateWrapper<ProductEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(ProductEntity::getProductCode, product.getProductCode());
        ProductEntity productEntity = productMapper.selectOne(wrapper);
        if (productEntity != null) {
            throw new ResponseException(RespCodeEnum.PRODUCTION_FAIL2SAME_CODE);
        }
        int insert = productMapper.insert(product);
        return insert > 0;
    }


    /**
     * 处理工序进度详情,用于前端处理处理颜色
     */
    private List<List<ProcedureProcessVO>> convertProcessDetail(String processDetails) {
        // 压缩机组装(12)-分子筛组件装配(0)-包装(33),压缩机组装(12)-分子筛组件装配(0)-包装(33)
        List<List<ProcedureProcessVO>> processDetailVos = new ArrayList<>();
        if (StringUtils.isBlank(processDetails)) {
            return processDetailVos;
        }
        String[] processDetailArr = processDetails.split(Constants.SEP);
        for (String processDetail : processDetailArr) {
            List<ProcedureProcessVO> vos = new ArrayList<>();
            String[] procedureProcessDetails = processDetail.split("\\)-");
            for (int i = 0; i < procedureProcessDetails.length; i++) {
                String detail = procedureProcessDetails[i];
                if (!detail.contains("(")) {
                    continue;
                }
                String name = detail.substring(0, detail.lastIndexOf("("));
                String finishSum = i == procedureProcessDetails.length - 1 ? detail.substring(detail.lastIndexOf("(") + 1, detail.lastIndexOf(")")) : detail.substring(detail.lastIndexOf("(") + 1);
                vos.add(ProcedureProcessVO.builder().procedureName(name).finishSum(Double.valueOf(finishSum)).build());
            }
            processDetailVos.add(vos);
        }
        return processDetailVos;
    }

    @Override
    public void dealProcedureAlias(List<ProductOrderEntity> productOrders) {
        for (ProductOrderEntity productOrder : productOrders) {
            ProductOrderMaterialEntity productOrderMaterial = productOrder.getProductOrderMaterial();
            productOrderMaterial.setProcessVOS(convertProcessDetail(productOrderMaterial.getProcedureProcessDetail()));
            productOrder.setProductOrderMaterials(Collections.singletonList(productOrderMaterial));
        }

        // 抽离出所有的VO元素
        List<ProcedureProcessVO> procedureProcessVos = productOrders.stream()
                .map(ProductOrderEntity::getProductOrderMaterial)
                .filter(Objects::nonNull)
                .map(ProductOrderMaterialEntity::getProcessVOS)
                .filter(e -> !CollectionUtils.isEmpty(e))
                .flatMap(Collection::stream)
                .filter(e -> !CollectionUtils.isEmpty(e))
                .flatMap(Collection::stream)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
        // 找到关联工单的工艺工序，并通过生产订单号分组
        List<Integer> productOrderIds = productOrders.stream().map(ProductOrderEntity::getProductOrderId).collect(Collectors.toList());
        Page<WorkOrderEntity> page = workOrderService.getList(WorkOrderSelectDTO.builder().productOrderIds(productOrderIds).isShowCraftProcedureInfo(true).build(), null);
        Map<String, List<CraftProcedureEntity>> craftProcedureMap = page.getRecords().stream()
                .filter(workOrder -> !CollectionUtils.isEmpty(workOrder.getCraftProcedureEntities()))
                .flatMap(workOrder -> workOrder.getCraftProcedureEntities().stream()
                        .map(craftProcedure -> new AbstractMap.SimpleEntry<>(workOrder.getProductOrderNumber(), craftProcedure)))
                .collect(Collectors.groupingBy(AbstractMap.SimpleEntry::getKey,
                        Collectors.mapping(AbstractMap.SimpleEntry::getValue, Collectors.toList())));

        // 拼接， 生成带工序别名的进度
        for (ProductOrderEntity productOrder : productOrders) {
            ProductOrderMaterialEntity productOrderMaterial = productOrder.getProductOrderMaterial();
            if (Objects.isNull(productOrderMaterial)) {
                continue;
            }
            List<List<ProcedureProcessVO>> vosList = productOrderMaterial.getProcessVOS();
            if (CollectionUtils.isEmpty(vosList)) {
                continue;
            }
            List<CraftProcedureEntity> craftProcedureEntities = craftProcedureMap.get(productOrderMaterial.getProductOrderNumber());
            if (CollectionUtils.isEmpty(craftProcedureEntities)) {
                continue;
            }
            // 获取工艺工序别名
            Map<String, String> craftProcedureAliasMap = craftProcedureEntities.stream().filter(o -> StringUtils.isNotBlank(o.getAlias()))
                    .collect(Collectors.toMap(CraftProcedureEntity::getProcedureName, CraftProcedureEntity::getAlias, (v1, v2) -> v1));

            // 设置别名
            procedureProcessVos.forEach(e -> {
                String alias = craftProcedureAliasMap.getOrDefault(e.getProcedureName(), e.getProcedureAlias());
                e.setProcedureAlias(alias);
            });
            String procedureAliasProcessDetail = vosList.stream().map(vos -> vos.stream()
                    .map(e -> {
                        StringBuilder r = new StringBuilder(e.getProcedureName());
                        String alias = craftProcedureAliasMap.getOrDefault(e.getProcedureName(), e.getProcedureAlias());
                        if (StringUtils.isNotBlank(alias)) {
                            r.append(Constants.UNDER_LINE).append(alias);
                        }
                        r.append("【").append(e.getFinishSum()).append("】");
                        return r.toString();
                    })
                    .collect(Collectors.joining("→ "))
            ).collect(Collectors.joining(Constants.SEP));
            productOrderMaterial.setProcedureAliasProcessDetail(procedureAliasProcessDetail);

        }
    }
}
