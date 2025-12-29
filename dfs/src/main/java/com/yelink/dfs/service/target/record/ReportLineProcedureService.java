package com.yelink.dfs.service.target.record;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.target.record.ReportLineProcedureEntity;
import com.yelink.dfs.entity.target.record.dto.ReportLineProcedureSelectDTO;
import com.yelink.dfs.entity.target.record.dto.ReportLineProcedureUpdateDTO;
import com.yelink.dfs.entity.target.record.vo.ReportLineProcedureVO;

import java.util.List;


/**
 * @author idea
 */
public interface ReportLineProcedureService extends IService<ReportLineProcedureEntity> {

    Page<ReportLineProcedureVO> getPage(ReportLineProcedureSelectDTO dto);

    List<ReportLineProcedureVO> getList(ReportLineProcedureSelectDTO dto);

    void edit(ReportLineProcedureUpdateDTO dto);

    /**
     * 找到工单下工位(这里由于是类型，是其实用产线去找)随机一个工艺工序
     * @param lineId 产线id
     * @param workOrderNumber 工单号
     * @return 工序id
     */
    Integer getDefaultCraftProcedureId(Integer lineId, String workOrderNumber);

}
