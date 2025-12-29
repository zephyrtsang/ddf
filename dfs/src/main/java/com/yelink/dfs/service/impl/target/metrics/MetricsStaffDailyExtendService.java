package com.yelink.dfs.service.impl.target.metrics;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.metrics.MetricsStaffDailyEntity;
import com.yelink.dfs.entity.target.metrics.dto.MetricsStaffDailyExportDTO;
import com.yelink.dfs.entity.target.metrics.dto.MetricsStaffDailySelectDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.service.target.metrics.MetricsStaffDailyService;
import com.yelink.dfs.service.user.SysUserService;
import lombok.AllArgsConstructor;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @author sunwu
 * @Date 2023/8/17 16:46
 */
@Service
@AllArgsConstructor
public class MetricsStaffDailyExtendService {
    private final SysUserService userService;
    private final MetricsStaffDailyService metricsStaffDailyService;

    /**
     * 分页查询
     *
     * @param selectDTO
     * @return
     */
    public Page<MetricsStaffDailyEntity> pageList(MetricsStaffDailySelectDTO selectDTO) {

        List<String> usernames = null;
        if (StringUtils.isNotBlank(selectDTO.getUsernameNick())) {
            List<SysUserEntity> users = userService.listKeyword(selectDTO.getUsernameNick());
            if (CollectionUtils.isEmpty(users)) {
                return new Page<>();
            }
            usernames = users.stream().map(SysUserEntity::getUsername).collect(Collectors.toList());
        }

        Page<MetricsStaffDailyEntity> page = metricsStaffDailyService.lambdaQuery()
                .in(CollectionUtils.isNotEmpty(usernames), MetricsStaffDailyEntity::getUsername, usernames)
                .between(Objects.nonNull(selectDTO.getRecordDateStartTime()) && Objects.nonNull(selectDTO.getRecordDateEndTime()),
                        MetricsStaffDailyEntity::getRecordDate, selectDTO.getRecordDateStartTime(), selectDTO.getRecordDateEndTime())
                .page(new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        return page;
    }

    /**
     * convertToExportDTO
     *
     * @param records
     * @return
     */
    public List<MetricsStaffDailyExportDTO> convertToExportDTO(List<MetricsStaffDailyEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return new ArrayList<>();
        }
        Set<String> usernames = records.stream().map(MetricsStaffDailyEntity::getUsername).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, String> userNameNickMap = userService.getUserNameNickMap(new ArrayList<>(usernames));
        List<MetricsStaffDailyExportDTO> exportList = records.stream().map(res -> MetricsStaffDailyExportDTO.builder()
                .usernameNick(userNameNickMap.get(res.getUsername()))
                .recordDate(res.getRecordDate())
                .inputWorkingHour(res.getInputWorkingHour())
                .validWorkingHour(res.getValidWorkingHour())
                .produceQuantity(res.getProduceQuantity())
                .build())
                .collect(Collectors.toList());
        return exportList;
    }
}
