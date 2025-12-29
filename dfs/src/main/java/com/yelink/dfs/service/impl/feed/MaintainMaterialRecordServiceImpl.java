package com.yelink.dfs.service.impl.feed;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.feed.FeedBackDefinitionEntity;
import com.yelink.dfs.entity.feed.FeedRecordEntity;
import com.yelink.dfs.entity.feed.FeedRecordFileEntity;
import com.yelink.dfs.entity.feed.MaintainMaterialRecordEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.mapper.feed.FeedRecordFileMapper;
import com.yelink.dfs.mapper.feed.MaintainMaterialRecordMapper;
import com.yelink.dfs.open.v1.supplier.dto.SupplierDetailDTO;
import com.yelink.dfs.service.feed.FeedBackDefinitionService;
import com.yelink.dfs.service.feed.FeedRecordService;
import com.yelink.dfs.service.feed.MaintainMaterialRecordService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @author yangyang
 * @Date 2022/3/29 18:03
 */
@Slf4j
@AllArgsConstructor
@Service
public class MaintainMaterialRecordServiceImpl extends ServiceImpl<MaintainMaterialRecordMapper, MaintainMaterialRecordEntity> implements MaintainMaterialRecordService {

    private FeedRecordFileMapper feedRecordFileMapper;
    private SysUserService sysUserService;
    private FeedRecordService feedRecordService;
    private FeedBackDefinitionService feedBackDefinitionService;
    private SupplierService supplierService;

    /**
     * 获取质检返工记录对应的质检材料说明记录
     *
     * @param maintainId
     * @return
     */
    @Override
    public List<MaintainMaterialRecordEntity> listByMaintainId(Integer maintainId) {
        LambdaQueryWrapper<MaintainMaterialRecordEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(MaintainMaterialRecordEntity::getMaintainRecordId, maintainId);
        List<MaintainMaterialRecordEntity> list = this.list(lambdaQueryWrapper);
        for (MaintainMaterialRecordEntity maintainMaterialRecordEntity : list) {
            //拿到对应文件
            LambdaQueryWrapper<FeedRecordFileEntity> feedRecordFileQueryWrapper = new LambdaQueryWrapper<>();
            feedRecordFileQueryWrapper.eq(FeedRecordFileEntity::getRecordId, maintainMaterialRecordEntity.getId());
            List<FeedRecordFileEntity> feedRecordFileEntityList = feedRecordFileMapper.selectList(feedRecordFileQueryWrapper);
            maintainMaterialRecordEntity.setFeedRecordFileEntityList(feedRecordFileEntityList);
            //真实姓名
            maintainMaterialRecordEntity.setDescriptionByName(sysUserService.getNicknameByUsername(maintainMaterialRecordEntity.getDescriptionBy()));
            //拿到对应扫码机补上对应数据
            FeedRecordEntity feedRecordEntity = feedRecordService.getById(maintainMaterialRecordEntity.getFeedRecordId());
            if (feedRecordEntity != null) {
                feedRecordService.showStateAndName(feedRecordEntity);
                maintainMaterialRecordEntity.setFacName(feedRecordEntity.getFacName());
                maintainMaterialRecordEntity.setCraftProcedureName(feedRecordEntity.getCraftProcedureName());
                // 查询供应商相关信息
                SupplierEntity supplierEntity = supplierService.getEntityByCode(SupplierDetailDTO.builder().code(feedRecordEntity.getSupplierCode()).build());
                maintainMaterialRecordEntity.setSupplierName(supplierEntity.getName());
            }
        }
        return list;
    }

    /**
     * 根据质检反馈定义拿到需要上报质检返工记录
     *
     * @param startTime
     * @param endTime
     * @return
     */
    @Override
    public List<MaintainMaterialRecordEntity> listByBackDefine(Date startTime, Date endTime) {
        List<FeedBackDefinitionEntity> feedBackDefinitionEntityList = feedBackDefinitionService.list();
        if (CollectionUtils.isEmpty(feedBackDefinitionEntityList)) {
            return new ArrayList<>();
        }
        List<String> materialList = feedBackDefinitionEntityList.stream().map(FeedBackDefinitionEntity::getMaterialCode).collect(Collectors.toList());
        LambdaQueryWrapper<MaintainMaterialRecordEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.in(MaintainMaterialRecordEntity::getMaterialCode, materialList);
        if (startTime != null && endTime != null) {
            lambdaQueryWrapper.between(MaintainMaterialRecordEntity::getDescriptionTime, startTime, endTime);
        }
        List<MaintainMaterialRecordEntity> resultList = this.list(lambdaQueryWrapper);
        if (!CollectionUtils.isEmpty(resultList)) {
            for (MaintainMaterialRecordEntity maintainMaterialRecordEntity : resultList) {
                //拿到对应文件
                LambdaQueryWrapper<FeedRecordFileEntity> feedRecordFileQueryWrapper = new LambdaQueryWrapper<>();
                feedRecordFileQueryWrapper.eq(FeedRecordFileEntity::getRecordId, maintainMaterialRecordEntity.getId());
                List<FeedRecordFileEntity> feedRecordFileEntityList = feedRecordFileMapper.selectList(feedRecordFileQueryWrapper);
                maintainMaterialRecordEntity.setFeedRecordFileEntityList(feedRecordFileEntityList);
            }
        }
        return resultList;
    }
}
