package com.yelink.dfs.mapper.code;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfscommon.dto.BatchGenerateCodeDTO;
import com.yelink.dfscommon.dto.BatchGenerateCodeReqDTO;
import org.apache.ibatis.annotations.Param;
import org.springframework.scheduling.annotation.Async;

import java.util.List;

/**
 * @author yangyang
 * @Description 生产流水码
 * @Date 2022/3/31 14:42
 */
public interface ProductFlowCodeMapper extends BaseMapper<ProductFlowCodeEntity> {
    /**
     * 删除关联单据重复的 流水码
     *
     * @param relationNumber
     */
    @Async
    void deleteDuplicateProductFlowCodeData(String relationNumber);


    /**
     * 根据单号列表查询流水码生成数量
     *
     * @param dto
     * @return
     */
    List<BatchGenerateCodeDTO> generateCount(@Param("dto") BatchGenerateCodeReqDTO dto);

    /**
     * 根据过站记录查询条码
     *
     * @param dto
     * @return
     */
    Page<ProductFlowCodeEntity> selectByRecord(Page<Object> objectPage,@Param("dto") ProductFlowCodeSelectDTO dto);

    /**
     * 查询无过站记录条码
     *
     * @param dto
     * @return
     */
    Page<ProductFlowCodeEntity> selectByRecordNot(Page<Object> objectPage,@Param("dto") ProductFlowCodeSelectDTO dto);

    /**
     * 查询流水码关联的单据号
     *
     * @param relatedType 关联单据类型
     * @return
     */
    List<String> getRelationNumberListByRelatedType(String relatedType, String relationNumber);

    /**
     * 导出查询
     *
     * @param productFlowCodeSelectDTO
     * @return
     */
    List<ProductFlowCodeEntity> exportList(@Param("productFlowCodeSelectDTO")ProductFlowCodeSelectDTO productFlowCodeSelectDTO);


    /**
     * 导出总数查询
     *
     * @param productFlowCodeSelectDTO
     * @return
     */
    Double exportListTotal(@Param("productFlowCodeSelectDTO")ProductFlowCodeSelectDTO productFlowCodeSelectDTO);
}
