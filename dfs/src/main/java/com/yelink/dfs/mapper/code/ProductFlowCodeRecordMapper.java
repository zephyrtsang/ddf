package com.yelink.dfs.mapper.code;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.CodeRecordSelectDTO;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeRecordVO;
import com.yelink.dfscommon.entity.ams.dto.ProcedureProcessVO;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @author yangyang
 * @Description 生产流水码记录
 * @Date 2022/3/31 14:42
 */
@Repository
public interface ProductFlowCodeRecordMapper extends BaseMapper<ProductFlowCodeRecordEntity> {


    /**
     * 查询流水记录所有数据
     * @param relationNumber
     * @param startTime
     * @param endTime
     * @param productFlowCode
     * @param facId
     * @deprecated  2.17.1版本废弃  由于导出大量数据会造成oom
     * @return
     */
    @Deprecated
    List<ProductFlowCodeRecordEntity> selectListDetail(String relationNumber, String startTime, String endTime, String productFlowCode, Integer facId);

    /**
     * 获得最新成品检验工序对应的扫码记录ID
     * @param flowCard   成品码或流水码ID
     * @param code       物料编码
     * @param name       成品检验工序
     * @return
     */
    Integer getCheckProduceId(String flowCard, String code, String name);


    /**
     * 根据条件查询大于某个id后的指定条数据
     * @param currentMinId
     * @param limit
     * @param codeRecordSelectDTO
     * @return
     */
    List<ProductFlowCodeRecordEntity> pageList(Integer currentMinId, Integer limit, CodeRecordSelectDTO codeRecordSelectDTO);

    /**
     *统计工单工序过站数量
     *
     * @param workOrderNumber
     */
    List<ProcedureProcessVO> procedureProcess(String workOrderNumber);

    /**
     * 查询过站记录列表
     * @param sql
     * @param page
     * @return
     */
    Page<ProductFlowCodeRecordVO> getList(String sql, Page<Object> page);

    /**
     * 统计订单工序过站数量
     *
     * @param productOrderNumber
     */
    List<ProcedureProcessVO> productOrderProcedureProcess(String productOrderNumber);
}
