package com.yelink.dfs.open.v2.bom.service.impl;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.yelink.dfs.constant.product.BomStateEnum;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.open.v2.bom.service.BomOpenService;
import com.yelink.dfs.open.v2.bom.vo.BomDetailVO;
import com.yelink.dfs.service.product.BomService;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * BOM开放服务实现类
 * 基于现有的BomService.showName方法实现，参考设备台账的实现模式
 *
 * @author xuxinyu
 * @date 2025/10/13
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class BomOpenServiceImpl implements BomOpenService {

    private final BomService bomService;

    @Override
    public List<BomDetailVO> getBomDetailVOS(List<String> queryAddition, List<BomEntity> bomEntities) {
        if (CollectionUtils.isEmpty(bomEntities)) {
            return new ArrayList<>();
        }

        // 使用现有的showName方法处理附加信息
        bomService.showName(bomEntities);

        // 转换为BomDetailVO
        List<BomDetailVO> result = new ArrayList<>();
        for (BomEntity bomEntity : bomEntities) {
            BomDetailVO bomDetailVO = convertToDetailVO(bomEntity);
            result.add(bomDetailVO);
        }

        log.debug("BOM查询完成，返回 {} 条记录，附加查询参数: {}", result.size(), queryAddition);
        return result;
    }

    @Override
    public BomDetailVO getDetailVO(BomEntity bomEntity) {
        if (bomEntity == null) {
            return null;
        }

        // 使用现有的showName方法处理附加信息
        List<BomEntity> singleList = new ArrayList<>();
        singleList.add(bomEntity);
        bomService.showName(singleList);

        return convertToDetailVO(bomEntity);
    }

    /**
     * 转换BOM实体为详情VO
     */
    private BomDetailVO convertToDetailVO(BomEntity bomEntity) {
        BomDetailVO bomDetailVO = JacksonUtil.convertObject(bomEntity, BomDetailVO.class);

        // 设置状态名称（如果showName方法没有处理的话）
        if (bomDetailVO.getStateName() == null && bomEntity.getState() != null) {
            bomDetailVO.setStateName(BomStateEnum.getNameByCode(bomEntity.getState()));
        }

        // 设置审批状态名称（如果showName方法没有处理的话）
        if (bomDetailVO.getApprovalStatusName() == null && bomEntity.getApprovalStatus() != null) {
            bomDetailVO.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(bomEntity.getApprovalStatus()));
        }

        return bomDetailVO;
    }
}