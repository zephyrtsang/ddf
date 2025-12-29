package com.yelink.dfs.mapper.target.record;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.target.record.ReportLineEntity;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;


/**
 * @Description:
 * @Author: zengzhengfu
 * @Date: 2022/1/16
 */
@Repository
public interface ReportLineMapper extends BaseMapper<ReportLineEntity> {

    /**
     * 更新自动记录
     *
     * @param workOrder
     * @param finishCount
     * @param time
     * @param type
     * @param batch
     */
    void updateReportLine(@Param("workOrder") String workOrder, @Param("finishCount") double finishCount, @Param("time") Date time, @Param("type") String type, @Param("batch") String batch);

    /**
     * 工单进度更新自动记录，乐观锁，如果时间和数量和原来的不一致则不更新
     *
     * @param entity
     * @param finishCount
     * @param now
     * @return
     */
    int updateReportLineByProgress(ReportLineEntity entity, Double finishCount, Date now);

    /**
     * 工单进度更新自动记录，乐观锁，如果时间和数量和原来的不一致则不更新
     *
     * @param entity
     * @param unqualified
     * @param now
     * @return
     */
    int updateUnqualifiedLineByProgress(ReportLineEntity entity, Double unqualified, Date now);

    /**
     * 新增 主键回显
     *
     * @param reportLineEntity
     * @return
     */
    int insertWriteBackId(ReportLineEntity reportLineEntity);

    /**
     * 按人员统计产出
     *
     * @param lineModelId
     * @param recordDate
     * @return
     */
    List<ReportLineEntity> getFinishCountGroupByUser(Integer lineModelId, Date recordDate);

    /**
     * 统计批次的工艺工序报工次数
     *
     * @param productFlowCode
     * @return
     */
    List<ProcedureProcessVO> batchProcedureCount(String productFlowCode);

    Page<ReportLineEntity> getList(String sql, Page<ReportLineEntity> page);
}
