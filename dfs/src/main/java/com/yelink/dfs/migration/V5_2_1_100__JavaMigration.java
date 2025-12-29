package com.yelink.dfs.migration;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.yelink.dfs.mapper.model.WorkCenterMapper;
import com.yelink.dfs.mapper.product.ProcedureMapper;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;


/**
 * 数据迁移：根据工序定义的lineModelIds填充workCenterIds和workCenterNames
 *
 * @author XXY
 */
@Slf4j
public class V5_2_1_100__JavaMigration extends BaseJavaMigration {

    @Override
    public void migrate(Context context) {
        try {
            log.info("开始迁移工序定义的工作中心数据");
            // 迁移数据
            migrateData();
            log.info("工序定义工作中心数据迁移完成");
        } catch (Exception e) {
            log.error("工序定义工作中心数据迁移失败", e);
            throw new RuntimeException("工序定义工作中心数据迁移失败", e);
        }
    }

    /**
     * 执行数据迁移
     */
    private void migrateData() {
        // 获取 Mapper
        ProcedureMapper procedureMapper = SpringUtil.getBean(ProcedureMapper.class);
        WorkCenterMapper workCenterMapper = SpringUtil.getBean(WorkCenterMapper.class);

        // 查询dfs_procedure表中所有有lineModelIds但workCenterIds为空的工序记录
        LambdaQueryWrapper<com.yelink.dfs.entity.product.ProcedureEntity> queryWrapper =
                new LambdaQueryWrapper<>();
        queryWrapper.isNotNull(com.yelink.dfs.entity.product.ProcedureEntity::getLineModelIds)
                .ne(com.yelink.dfs.entity.product.ProcedureEntity::getLineModelIds, "")
                .and(wrapper -> wrapper.isNull(com.yelink.dfs.entity.product.ProcedureEntity::getWorkCenterIds)
                        .or()
                        .eq(com.yelink.dfs.entity.product.ProcedureEntity::getWorkCenterIds, ""));

        List<com.yelink.dfs.entity.product.ProcedureEntity> procedureList = procedureMapper.selectList(queryWrapper);

        log.info("查询到需要迁移的工序记录数：{}", procedureList.size());

        // 查询所有工作中心（因为需要在内存中进行匹配）
        LambdaQueryWrapper<WorkCenterEntity> workCenterQueryWrapper = new LambdaQueryWrapper<>();
        workCenterQueryWrapper.isNotNull(WorkCenterEntity::getLineModelId)
                .ne(WorkCenterEntity::getLineModelId, "");
        List<WorkCenterEntity> allWorkCenters = workCenterMapper.selectList(workCenterQueryWrapper);

        log.info("查询到的工作中心总数：{}", allWorkCenters.size());

        // 遍历每条工序记录
        int successCount = 0;
        int failCount = 0;

        for (com.yelink.dfs.entity.product.ProcedureEntity procedure : procedureList) {
            try {
                String lineModelIds = procedure.getLineModelIds();

                if (!StringUtils.hasText(lineModelIds)) {
                    continue;
                }

                // 将工序的lineModelIds按逗号分割成Set集合
                Set<String> procedureLineModelSet = Arrays.stream(lineModelIds.split(","))
                        .map(String::trim)
                        .filter(StringUtils::hasText)
                        .collect(Collectors.toSet());

                if (procedureLineModelSet.isEmpty()) {
                    continue;
                }

                // 查找匹配的工作中心
                List<WorkCenterEntity> matchedWorkCenters = new ArrayList<>();

                for (WorkCenterEntity workCenter : allWorkCenters) {
                    if (isWorkCenterMatched(workCenter, procedureLineModelSet)) {
                        matchedWorkCenters.add(workCenter);
                    }
                }

                if (!matchedWorkCenters.isEmpty()) {
                    // 提取工作中心的ID和名称
                    String workCenterIds = matchedWorkCenters.stream()
                            .map(wc -> String.valueOf(wc.getId()))
                            .collect(Collectors.joining(","));

                    String workCenterNames = matchedWorkCenters.stream()
                            .map(WorkCenterEntity::getName)
                            .collect(Collectors.joining(","));

                    // 更新工序记录
                    LambdaUpdateWrapper<com.yelink.dfs.entity.product.ProcedureEntity> updateWrapper =
                            new LambdaUpdateWrapper<>();
                    updateWrapper.eq(com.yelink.dfs.entity.product.ProcedureEntity::getProcedureId,
                                    procedure.getProcedureId())
                            .set(com.yelink.dfs.entity.product.ProcedureEntity::getWorkCenterIds, workCenterIds)
                            .set(com.yelink.dfs.entity.product.ProcedureEntity::getWorkCenterNames, workCenterNames);

                    procedureMapper.update(null, updateWrapper);
                    successCount++;

                    log.debug("工序ID：{} 迁移成功，匹配到 {} 个工作中心，工作中心IDs：{}，工作中心名称：{}",
                            procedure.getProcedureId(), matchedWorkCenters.size(), workCenterIds, workCenterNames);
                } else {
                    log.warn("工序ID：{} 未找到匹配的工作中心，lineModelIds：{}",
                            procedure.getProcedureId(), lineModelIds);
                }
            } catch (Exception e) {
                failCount++;
                log.error("工序ID：{} 迁移失败", procedure.getProcedureId(), e);
            }
        }

        log.info("工序工作中心数据迁移完成，成功：{}条，失败：{}条", successCount, failCount);
    }

    /**
     * 判断工作中心是否匹配工序的制造单元模型ID
     *
     * @param workCenter 工作中心
     * @param procedureLineModelSet 工序的制造单元模型ID集合
     * @return 如果工作中心的lineModelId中包含工序的任意一个lineModelId，则返回true
     */
    private boolean isWorkCenterMatched(WorkCenterEntity workCenter, Set<String> procedureLineModelSet) {
        String workCenterLineModelId = workCenter.getLineModelId();

        if (!StringUtils.hasText(workCenterLineModelId)) {
            return false;
        }

        // 将工作中心的lineModelId按逗号分割成Set集合
        Set<String> workCenterLineModelSet = Arrays.stream(workCenterLineModelId.split(","))
                .map(String::trim)
                .filter(StringUtils::hasText)
                .collect(Collectors.toSet());

        // 判断两个集合是否有交集
        // 只要工序的lineModelIds中有任意一个ID在工作中心的lineModelId中，就算匹配
        for (String procedureLineModel : procedureLineModelSet) {
            if (workCenterLineModelSet.contains(procedureLineModel)) {
                return true;
            }
        }

        return false;
    }
}