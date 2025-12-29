package com.yelink.dfs.mapper.target.record;


import com.yelink.dfs.entity.target.record.dto.RecordSaleTargetDTO;
import org.apache.ibatis.annotations.Param;

/**
 * RecordAreaStateMapper
 *
 * @author zengzhengfu
 * @Date 2021-03-13 19:02
 */
public interface RecordSaleTargetMapper  {

    /**
     * 插入销售指标记录值
     * @param dto 插入值
     */
    void insertRecord(@Param("dto") RecordSaleTargetDTO dto);

    /**
     * 找出指定的数据
     * @param dto 查询参数
     * @return 指标记录
     */
    Double selectRecord(@Param("dto") RecordSaleTargetDTO dto);
}
