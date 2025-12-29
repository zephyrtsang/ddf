package com.yelink.dfs.service.impl.pack;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.pack.PackageOrderEntity;
import com.yelink.dfs.entity.pack.RecordPackageOrderStateEntity;
import com.yelink.dfs.entity.pack.dto.PackageOrderStateDTO;
import com.yelink.dfs.mapper.pack.RecordPackageOrderStateMapper;
import com.yelink.dfs.service.pack.RecordPackageOrderStateService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.dfs.pack.PackageOrderStateEnum;
import com.yelink.dfscommon.utils.DateUtil;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2021-05-21 14:14
 */
@Service
public class RecordPackageOrderStateServiceImpl extends ServiceImpl<RecordPackageOrderStateMapper, RecordPackageOrderStateEntity> implements RecordPackageOrderStateService {

    private SysUserService sysUserService;

    @Override
    public Double getPackageToFinishedDuration(String packageOrderNumber) {
        //先获取该工单包装、挂起、完成状态的所有记录并排序
        List<RecordPackageOrderStateEntity> list = this.lambdaQuery().eq(RecordPackageOrderStateEntity::getPackageOrderNumber, packageOrderNumber)
                .in(RecordPackageOrderStateEntity::getState, PackageOrderStateEnum.PACKAGING.getCode(), PackageOrderStateEnum.HANG_UP.getCode(), PackageOrderStateEnum.FINISHED.getCode())
                .orderByAsc(RecordPackageOrderStateEntity::getTime)
                .list();
        //计算期间包装到挂起的时长
        double totalTime = 0.0;
        if (CollectionUtils.isEmpty(list)) {
            return totalTime;
        }
        //如果最后一次是包装则加上当前时间
        if (PackageOrderStateEnum.PACKAGING.getCode().equals(list.get(list.size() - 1).getState())) {
            list.add(RecordPackageOrderStateEntity.builder().time(new Date()).build());
        }
        for (int i = 0; i < list.size() - 1; i++) {
            if (list.get(i).getState().equals(PackageOrderStateEnum.PACKAGING.getCode())) {
                totalTime += DateUtil.getDifferenceHour(list.get(i).getTime(), list.get(i + 1).getTime());
            }
        }
        return totalTime;
    }

    @Override
    public void save(PackageOrderEntity orderEntity) {
        RecordPackageOrderStateEntity orderStateEntity = RecordPackageOrderStateEntity.builder()
                .packageOrderId(orderEntity.getId())
                .packageOrderNumber(orderEntity.getPackageOrderNumber())
                .state(orderEntity.getState())
                .time(orderEntity.getUpdateTime())
                .operator(orderEntity.getUpdateBy())
                .build();
        this.save(orderStateEntity);
    }

    @Override
    public List<RecordPackageOrderStateEntity> getList(PackageOrderStateDTO dto) {
        LambdaQueryWrapper<RecordPackageOrderStateEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(RecordPackageOrderStateEntity::getPackageOrderNumber, dto.getPackageOrderNumber())
                .eq(StringUtils.isNotBlank(dto.getOperator()), RecordPackageOrderStateEntity::getOperator, dto.getOperator())
                .between(StringUtils.isNoneBlank(dto.getStartTime(), dto.getEndTime()), RecordPackageOrderStateEntity::getTime, dto.getStartTime(), dto.getEndTime())
        ;
        // 多个状态过滤
        if (StringUtils.isNotBlank(dto.getStates())) {
            List<Integer> stateList = Arrays.stream(dto.getStates().split(Constants.SEP)).map(Integer::parseInt).collect(Collectors.toList());
            wrapper.in(RecordPackageOrderStateEntity::getState, stateList);
        }
        wrapper.orderByDesc(RecordPackageOrderStateEntity::getTime).orderByDesc(RecordPackageOrderStateEntity::getId);
        List<RecordPackageOrderStateEntity> list = this.list(wrapper);
        showName(list);
        return null;
    }

    private void showName(List<RecordPackageOrderStateEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Set<String> usernameSet = list.stream().map(RecordPackageOrderStateEntity::getOperator).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, String> userNameNickMap = sysUserService.getUserNameNickMap(new ArrayList<>(usernameSet));
        for (RecordPackageOrderStateEntity entity : list) {
            entity.setOperatorName(userNameNickMap.getOrDefault(entity.getOperator(), entity.getOperator()));
        }
    }
}
