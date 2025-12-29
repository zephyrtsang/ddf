package com.yelink.dfs.service.oplog;

import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.constant.mongodb.OperatorEnum;
import com.yelink.dfs.entity.oplog.OpLogEntity;
import com.yelink.dfs.entity.oplog.OpLogMongoEntity;
import com.yelink.dfs.entity.oplog.OpLogQueryDTO;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.mongodb.dto.ConditionDTO;
import com.yelink.dfs.open.v1.mongodb.dto.SortDTO;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.BeanUtils;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 操作日志智能查询路由
 * <p>
 * 功能：
 * 1. 热数据查询（MySQL）- 0-6个月
 * 2. 冷数据查询（MongoDB）- 6个月以上
 * 3. 自动路由 - 根据查询条件自动选择数据源
 *
 * @author yelink
 * @version 2.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class OpLogQueryRouter {

    private final OpLogService opLogService;

    @Resource
    private MongodbService mongodbService;
    @Resource
    private SysUserService userService;

    /**
     * 热数据保留天数（6个月）
     */
    private static final int HOT_DATA_DAYS = 180;


    /**
     * 智能查询路由
     * <p>
     * 根据查询条件自动判断查询热数据还是冷数据：
     * 1. 如果查询时间范围在热数据范围内 → 查询MySQL
     * 2. 如果查询时间范围在冷数据范围内 → 查询MongoDB
     * 3. 如果查询时间范围跨越热冷数据 → 分别查询后合并
     * 4. 如果没有指定时间范围 → 默认查询MySQL热数据
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    public Page<OpLogEntity> query(OpLogQueryDTO queryDTO) {
        // 判断查询数据源
        DataSourceType dataSourceType = determineDataSource(queryDTO);

        log.debug("操作日志查询路由：数据源={}, 查询条件={}", dataSourceType, queryDTO);

        return switch (dataSourceType) {
            case HOT ->
                // 查询热数据（MySQL）
                    queryHotData(queryDTO);
            case COLD ->
                // 查询冷数据（MongoDB）
                    queryColdData(queryDTO);
            case MIXED ->
                // 跨热冷数据查询（分别查询后合并）
                    queryMixedData(queryDTO);
        };
    }

    /**
     * 判断数据源类型
     *
     * @param queryDTO 查询条件
     * @return 数据源类型
     */
    private DataSourceType determineDataSource(OpLogQueryDTO queryDTO) {
        // 如果没有指定时间范围，默认查询热数据
        if (StringUtils.isBlank(queryDTO.getStartTime()) || StringUtils.isBlank(queryDTO.getEndTime())) {
            return DataSourceType.HOT;
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime hotDataBoundary = now.minusDays(HOT_DATA_DAYS);

        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern(DateUtil.DATETIME_FORMAT);

            // 解析查询时间范围
            LocalDateTime startTime = null;
            LocalDateTime endTime = null;

            startTime = LocalDateTime.parse(queryDTO.getStartTime(), formatter);
            endTime = LocalDateTime.parse(queryDTO.getEndTime(), formatter);

            // 判断数据源类型
            if (startTime.isAfter(hotDataBoundary)) {
                // 开始时间在热数据范围内 → 热数据
                return DataSourceType.HOT;
            } else if (endTime.isBefore(hotDataBoundary)) {
                // 结束时间在冷数据范围内 → 冷数据
                return DataSourceType.COLD;
            } else {
                // 跨越热冷数据边界 → 混合查询
                return DataSourceType.MIXED;
            }
        } catch (Exception e) {
            log.warn("解析时间范围失败，降级到热数据查询：{}", e.getMessage());
        }

        // 默认查询热数据
        return DataSourceType.HOT;
    }

    /**
     * 查询热数据（MySQL）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    private Page<OpLogEntity> queryHotData(OpLogQueryDTO queryDTO) {
        log.debug("从MySQL查询热数据");
        Page<OpLogEntity> page = opLogService.queryPage(queryDTO);

        // 填充用户姓名
        fillUserNicknames(page.getRecords());

        return page;
    }

    /**
     * 查询冷数据（MongoDB）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    private Page<OpLogEntity> queryColdData(OpLogQueryDTO queryDTO) {
        log.debug("从MongoDB查询冷数据");

        try {
            // 1. 构建查询条件
            List<ConditionDTO> conditions = buildMongoConditions(queryDTO);

            // 2. 构建排序条件
            SortDTO sort = SortDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getOperateTime))
                    .method("desc")
                    .build();

            // 3. 执行查询
            com.baomidou.mybatisplus.extension.plugins.pagination.Page<OpLogMongoEntity> mongoPage =
                    mongodbService.page(conditions, sort, OpLogMongoEntity.class,
                            queryDTO.getCurrent(), queryDTO.getSize());

            // 4. 转换为OpLogEntity
            List<OpLogEntity> records = mongoPage.getRecords().stream()
                    .map(this::convertToOpLogEntity)
                    .collect(Collectors.toList());

            // 5. 构建分页结果
            Page<OpLogEntity> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
            page.setRecords(records);
            page.setTotal(mongoPage.getTotal());

            // 6. 填充用户姓名
            fillUserNicknames(records);

            log.debug("从MongoDB查询到{}条冷数据记录", records.size());
            return page;

        } catch (Exception e) {
            log.error("从MongoDB查询冷数据失败", e);
            // 返回空结果
            Page<OpLogEntity> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
            page.setTotal(0);
            return page;
        }
    }

    /**
     * 查询混合数据（MySQL + MongoDB）
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    private Page<OpLogEntity> queryMixedData(OpLogQueryDTO queryDTO) {
        log.debug("从MySQL和MongoDB查询混合数据");

        try {
            // 1. 查询热数据（MySQL）
            Page<OpLogEntity> hotPage = queryHotData(queryDTO);
            List<OpLogEntity> hotRecords = hotPage.getRecords();

            // 2. 查询冷数据（MongoDB）
            Page<OpLogEntity> coldPage = queryColdData(queryDTO);
            List<OpLogEntity> coldRecords = coldPage.getRecords();

            // 3. 合并结果
            List<OpLogEntity> allRecords = new ArrayList<>();
            allRecords.addAll(hotRecords);
            allRecords.addAll(coldRecords);

            // 4. 按操作时间降序排序
            allRecords.sort(Comparator.comparing(OpLogEntity::getOperateTime).reversed());

            // 5. 手动分页
            int current = queryDTO.getCurrent();
            int size = queryDTO.getSize();
            int start = (current - 1) * size;
            int end = Math.min(start + size, allRecords.size());

            List<OpLogEntity> pagedRecords;
            if (start >= allRecords.size()) {
                pagedRecords = new ArrayList<>();
            } else {
                pagedRecords = allRecords.subList(start, end);
            }

            // 6. 构建分页结果
            Page<OpLogEntity> page = new Page<>(current, size);
            page.setRecords(pagedRecords);
            page.setTotal(hotPage.getTotal() + coldPage.getTotal());

            // 7. 填充用户姓名（只需要填充分页后的数据）
            fillUserNicknames(pagedRecords);

            log.debug("查询到{}条热数据记录和{}条冷数据记录，总计：{}",
                    hotRecords.size(), coldRecords.size(), page.getTotal());

            return page;

        } catch (Exception e) {
            log.error("查询混合数据失败", e);
            // 降级到只查询热数据
            log.warn("降级到仅查询热数据");
            return queryHotData(queryDTO);
        }
    }

    /**
     * 构建MongoDB查询条件
     *
     * @param queryDTO 查询DTO
     * @return MongoDB查询条件列表
     */
    private List<ConditionDTO> buildMongoConditions(OpLogQueryDTO queryDTO) {
        List<ConditionDTO> conditions = new ArrayList<>();

        // 时间范围条件
        if (StringUtils.isNotBlank(queryDTO.getStartTime())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getOperateTime))
                    .operator(OperatorEnum.gte.name())
                    .value(DateUtil.parseDateTime(queryDTO.getStartTime()))
                    .build());
        }

        if (StringUtils.isNotBlank(queryDTO.getEndTime())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getOperateTime))
                    .operator(OperatorEnum.lte.name())
                    .value(DateUtil.parseDateTime(queryDTO.getEndTime()))
                    .build());
        }

        // 用户名条件（处理姓名转用户名）
        List<String> usernamesFromNicknames = convertNicknamesToUsernames(queryDTO.getNicknames());
        List<String> allUsernames = mergeUsernames(queryDTO.getUsernames(), usernamesFromNicknames);

        if (StringUtils.isNotBlank(queryDTO.getUsername())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getUsername))
                    .operator(OperatorEnum.alike.name())
                    .value(queryDTO.getUsername())
                    .build());
        }

        // 用户名列表条件（包含从姓名转换的用户名）
        if (CollectionUtils.isNotEmpty(allUsernames)) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getUsername))
                    .operator(OperatorEnum.in.name())
                    .value(allUsernames)
                    .build());
        }

        // 业务模块条件
        if (StringUtils.isNotBlank(queryDTO.getModule())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getModule))
                    .operator(OperatorEnum.alike.name())
                    .value(queryDTO.getModule())
                    .build());
        }

        // 操作类型条件
        if (StringUtils.isNotBlank(queryDTO.getOpType())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getOpType))
                    .operator(OperatorEnum.alike.name())
                    .value(queryDTO.getOpType())
                    .build());
        }

        // 业务单元编码条件
        if (StringUtils.isNotBlank(queryDTO.getBusUnitCode())) {
            conditions.add(ConditionDTO.builder()
                    .field(ColumnUtil.getField(OpLogMongoEntity::getBusUnitCode))
                    .operator(OperatorEnum.alike.name())
                    .value(queryDTO.getBusUnitCode())
                    .build());
        }

        return conditions;
    }

    /**
     * 将MongoDB实体转换为OpLogEntity
     *
     * @param mongoEntity MongoDB实体
     * @return OpLogEntity
     */
    private OpLogEntity convertToOpLogEntity(OpLogMongoEntity mongoEntity) {
        OpLogEntity entity = new OpLogEntity();
        BeanUtils.copyProperties(mongoEntity, entity);
        entity.setId(null); // MongoDB的_id不需要映射到MySQL的id
        return entity;
    }

    /**
     * 填充用户姓名
     * <p>
     * 从用户服务批量查询用户名对应的姓名，并填充到日志记录中
     *
     * @param records 日志记录列表
     */
    private void fillUserNicknames(List<OpLogEntity> records) {
        if (records == null || records.isEmpty()) {
            return;
        }

        try {
            // 1. 收集所有用户名（去重）
            List<String> usernames = records.stream()
                    .map(OpLogEntity::getUsername)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());

            if (usernames.isEmpty()) {
                return;
            }

            // 2. 批量查询用户名和姓名的映射
            Map<String, String> usernameNicknameMap = userService.getUserNameNickMap(usernames);

            // 3. 填充姓名到每条记录
            records.forEach(record -> {
                if (StringUtils.isNotBlank(record.getUsername())) {
                    String nickname = usernameNicknameMap.get(record.getUsername());
                    record.setNickname(nickname);
                }
            });

            log.debug("成功填充{}个用户的姓名信息", usernames.size());

        } catch (Exception e) {
            log.error("填充用户姓名失败", e);
            // 填充失败不影响主流程，只记录日志
        }
    }

    /**
     * 将姓名列表转换为用户名列表
     *
     * @param nicknames 姓名列表
     * @return 用户名列表
     */
    private List<String> convertNicknamesToUsernames(List<String> nicknames) {
        if (CollectionUtils.isEmpty(nicknames)) {
            return new ArrayList<>();
        }

        try {
            // 根据姓名列表查询用户
            List<SysUserEntity> users = userService.getListByNickNames(nicknames);

            // 提取用户名
            return users.stream()
                    .map(SysUserEntity::getUsername)
                    .filter(StringUtils::isNotBlank)
                    .distinct()
                    .collect(Collectors.toList());
        } catch (Exception e) {
            log.error("将姓名转换为用户名失败: nicknames={}", nicknames, e);
            return new ArrayList<>();
        }
    }

    /**
     * 合并用户名列表
     *
     * @param usernames1 用户名列表1
     * @param usernames2 用户名列表2
     * @return 合并后的用户名列表（去重）
     */
    private List<String> mergeUsernames(List<String> usernames1, List<String> usernames2) {
        List<String> result = new ArrayList<>();

        if (CollectionUtils.isNotEmpty(usernames1)) {
            result.addAll(usernames1);
        }

        if (CollectionUtils.isNotEmpty(usernames2)) {
            result.addAll(usernames2);
        }

        if (result.isEmpty()) {
            return null; // 返回null表示不需要添加username条件
        }

        // 去重
        return result.stream().distinct().collect(Collectors.toList());
    }

    /**
     * 数据源类型枚举
     */
    private enum DataSourceType {
        /**
         * 热数据（MySQL）
         */
        HOT,

        /**
         * 冷数据（MongoDB）
         */
        COLD,

        /**
         * 混合数据（MySQL + MongoDB）
         */
        MIXED
    }
}

