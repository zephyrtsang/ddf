package com.yelink.dfs.service.impl.user;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.user.SysRoleProductionBasicUnitEntity;
import com.yelink.dfs.mapper.user.SysRoleProductionBasicUnitMapper;
import com.yelink.dfs.service.user.SysRoleProductionBasicUnitService;
import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Service
@AllArgsConstructor
public class SysRoleProductionBasicUnitServiceImpl extends ServiceImpl<SysRoleProductionBasicUnitMapper, SysRoleProductionBasicUnitEntity>
        implements SysRoleProductionBasicUnitService {

    @Override
    public List<String> getIsolationIdsByRoleIds(List<Integer> roleIds) {
        List<String> isolationIds = new ArrayList<>();
        if (CollectionUtils.isEmpty(roleIds)) {
            return isolationIds;
        }
        isolationIds = this.lambdaQuery().in(SysRoleProductionBasicUnitEntity::getRoleId, roleIds)
                .list()
                .stream().map(o -> o.getWorkCenterId() + Constants.CROSSBAR + o.getProductionBasicUnitId())
                .distinct().collect(Collectors.toList());
        return isolationIds;
    }

    @Override
    public List<SysRoleProductionBasicUnitEntity> getList(List<Integer> roleIds, String type, Integer workCenterId) {
        List<SysRoleProductionBasicUnitEntity> list = this.lambdaQuery()
                .in(!CollectionUtils.isEmpty(roleIds), SysRoleProductionBasicUnitEntity::getRoleId, roleIds)
                .eq(StringUtils.isNotBlank(type), SysRoleProductionBasicUnitEntity::getProductionBasicUnitType, type)
                .eq(workCenterId != null, SysRoleProductionBasicUnitEntity::getWorkCenterId, workCenterId)
                .list();
        return list;
    }
}
