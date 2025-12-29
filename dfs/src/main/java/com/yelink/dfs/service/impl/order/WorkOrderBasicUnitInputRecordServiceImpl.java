package com.yelink.dfs.service.impl.order;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.order.WorkOrderBasicUnitInputRecordEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.WorkOrderBasicUnitInputRecordMapper;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordQueryDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordSelectDTO;
import com.yelink.dfs.open.v2.order.dto.WorkOrderBasicUnitInputRecordVO;
import com.yelink.dfs.service.order.WorkOrderBasicUnitInputRecordService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.springframework.stereotype.Service;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @author idea
 */
@Service
public class WorkOrderBasicUnitInputRecordServiceImpl extends ServiceImpl<WorkOrderBasicUnitInputRecordMapper, WorkOrderBasicUnitInputRecordEntity> implements WorkOrderBasicUnitInputRecordService {

    @Resource
    private SysUserService userService;
    @Override
    public Page<WorkOrderBasicUnitInputRecordVO> getPage(WorkOrderBasicUnitInputRecordQueryDTO dto) {
        Page<WorkOrderBasicUnitInputRecordEntity> page = dto.buildPage();

        LambdaQueryWrapper<WorkOrderBasicUnitInputRecordEntity> wrapper = Wrappers.lambdaQuery(WorkOrderBasicUnitInputRecordEntity.class)
                .eq(StrUtil.isNotBlank(dto.getWorkCenterType()), WorkOrderBasicUnitInputRecordEntity::getWorkCenterType, dto.getWorkCenterType())
                .eq(dto.getProductionBasicUnitId() != null, WorkOrderBasicUnitInputRecordEntity::getProductionBasicUnitId, dto.getProductionBasicUnitId())
                .like(StrUtil.isNotBlank(dto.getProductionBasicUnitName()), WorkOrderBasicUnitInputRecordEntity::getProductionBasicUnitName, dto.getProductionBasicUnitName())
                .eq(StrUtil.isNotBlank(dto.getWorkOrderNumber()), WorkOrderBasicUnitInputRecordEntity::getWorkOrderNumber, dto.getWorkOrderNumber())
                .eq(StrUtil.isNotBlank(dto.getUsername()), WorkOrderBasicUnitInputRecordEntity::getUsername, dto.getUsername())
                .ge(dto.getStartTimeLower() != null, WorkOrderBasicUnitInputRecordEntity::getStartTime, dto.getStartTimeLower())
                .le(dto.getStartTimeUpper() != null, WorkOrderBasicUnitInputRecordEntity::getStartTime, dto.getStartTimeUpper())
                .ge(dto.getEndTimeLower() != null, WorkOrderBasicUnitInputRecordEntity::getEndTime, dto.getEndTimeLower())
                .le(dto.getEndTimeUpper() != null, WorkOrderBasicUnitInputRecordEntity::getEndTime, dto.getEndTimeUpper())
                .orderByDesc(WorkOrderBasicUnitInputRecordEntity::getId);
        if(StrUtil.isNotBlank(dto.getNickname())) {
            // 昵称
            SysUserEntity user = userService.getOneByNickname(dto.getNickname());
            if(user == null) {
                wrapper.eq(WorkOrderBasicUnitInputRecordEntity::getId, -1);
            }else {
                wrapper.eq(WorkOrderBasicUnitInputRecordEntity::getUsername, user.getUsername());
            }
        }
        this.page(page, wrapper);
        Page<WorkOrderBasicUnitInputRecordVO> result = JacksonUtil.convertPage(page, WorkOrderBasicUnitInputRecordVO.class);
        showName(result.getRecords());
        return result;
    }

    private void showName(List<WorkOrderBasicUnitInputRecordVO> records) {
        List<String> usernames = records.stream().map(WorkOrderBasicUnitInputRecordVO::getUsername).distinct().collect(Collectors.toList());
        Map<String, String> userNameNickMap = CollUtil.isEmpty(usernames)? Collections.emptyMap() : userService.getUserNameNickMap(usernames);
        for (WorkOrderBasicUnitInputRecordVO record : records) {
            record.setNickname(userNameNickMap.get(record.getUsername()));
        }
    }

    @Override
    public Page<WorkOrderBasicUnitInputRecordVO> getList(WorkOrderBasicUnitInputRecordSelectDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<WorkOrderBasicUnitInputRecordEntity> page = this.baseMapper.getList(sql, dto.getPage());
        Page<WorkOrderBasicUnitInputRecordVO> result = JacksonUtil.convertPage(page, WorkOrderBasicUnitInputRecordVO.class);
        showName(result.getRecords());
        return result;
    }

}
