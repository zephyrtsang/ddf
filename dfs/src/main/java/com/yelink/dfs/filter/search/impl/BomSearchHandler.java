package com.yelink.dfs.filter.search.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.dto.BomPageDTO;
import com.yelink.dfs.open.v2.bom.service.BomOpenService;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.QueryDTO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.filter.orm.search.AbstractModelWebSearchHandler;
import com.yelink.filter.service.CommonQueryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

/**
 * BOM增强Web搜索读取处理器
 *
 * @author xuxinyu
 * @date 2025/9/30 15:24
 */

@Component
@Slf4j
@RequiredArgsConstructor
public class BomSearchHandler extends AbstractModelWebSearchHandler<BomEntity, BomDetailVO> {

    private final CommonQueryService commonQueryService;
    private final BomService bomService;
    private final BomOpenService bomOpenService;

    /**
     * 默认数值常量
     */
    private static final Double DEFAULT_ZERO_VALUE = 0.0;

    @Override
    public String getModelName() {
        return QueryConstants.ModelNames.BOM;
    }

    @Override
    public WebPageResult<BomDetailVO> doWebSearchRead(QueryDTO<?> queryDTO) {
        List<String> queryAddition = queryDTO.getQueryAddition();

        // 执行基础查询
        Page<BomEntity> bomEntityPage = commonQueryService.queryByConditions(getModelName(), queryDTO,
                BomEntity.class);

        // 转换为WebPageResult
        WebPageResult<BomEntity> result = new WebPageResult<>();
        BeanUtils.copyProperties(bomEntityPage, result);

        // 设置BOM的附加信息并转换数据
        List<BomDetailVO> bomDetailVOS = bomOpenService.getBomDetailVOS(queryAddition, result.getRecords());

        // 查询相关数量的总数
        WebPageResult<BomDetailVO> convertResult = new WebPageResult<>(result.getCurrent(), result.getSize(), result.getTotal());

        if (queryAddition != null && queryAddition.contains("sum")) {
            BomPageDTO bomPageDTO = calculateStatistics(bomDetailVOS);
            convertResult.setSum(bomPageDTO);
        }

        convertResult.setRecords(bomDetailVOS);

        return convertResult;
    }

    /**
     * 计算BOM统计信息
     *
     * @param bomDetailVOS BOM详情VO列表
     * @return BOM统计DTO
     */
    public BomPageDTO calculateStatistics(List<BomDetailVO> bomDetailVOS) {
        if (CollectionUtils.isEmpty(bomDetailVOS)) {
            return BomPageDTO.builder()
                    .totalCount(DEFAULT_ZERO_VALUE)
                    .enabledCount(DEFAULT_ZERO_VALUE)
                    .disabledCount(DEFAULT_ZERO_VALUE)
                    .templateCount(DEFAULT_ZERO_VALUE)
                    .approvedCount(DEFAULT_ZERO_VALUE)
                    .pendingApprovalCount(DEFAULT_ZERO_VALUE)
                    .build();
        }

        // BOM总数
        double totalCount = bomDetailVOS.size();

        // 启用状态BOM数量（状态为2）
        long enabledCount = bomDetailVOS.stream()
                .filter(bom -> Objects.equals(bom.getState(), 2))
                .count();

        // 停用状态BOM数量（状态为3）
        long disabledCount = bomDetailVOS.stream()
                .filter(bom -> Objects.equals(bom.getState(), 3))
                .count();

        // 模板BOM数量
        long templateCount = bomDetailVOS.stream()
                .filter(bom -> Boolean.TRUE.equals(bom.getIsTemplate()))
                .count();

        // 已审批BOM数量（审批状态为通过）
        long approvedCount = bomDetailVOS.stream()
                .filter(bom -> Objects.equals(bom.getApprovalStatus(), 2))
                .count();

        // 待审批BOM数量（审批状态为待审批）
        long pendingApprovalCount = bomDetailVOS.stream()
                .filter(bom -> Objects.equals(bom.getApprovalStatus(), 1))
                .count();

        return BomPageDTO.builder()
                .totalCount(totalCount)
                .enabledCount((double) enabledCount)
                .disabledCount((double) disabledCount)
                .templateCount((double) templateCount)
                .approvedCount((double) approvedCount)
                .pendingApprovalCount((double) pendingApprovalCount)
                .build();
    }
}
