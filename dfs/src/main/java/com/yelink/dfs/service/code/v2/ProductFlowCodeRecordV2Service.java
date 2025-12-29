package com.yelink.dfs.service.code.v2;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.open.v2.code.dto.CodeCheckReportDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordAddDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordCheckDTO;
import com.yelink.dfs.open.v2.code.vo.CodeRecordResultVO;


/**
 * Service
 *
 * @author zengzhengfu
 * @date 2021-02-22 17:23
 */
public interface ProductFlowCodeRecordV2Service extends IService<ProductFlowCodeRecordEntity> {
    /**
     * 新增过站记录
     */
    CodeRecordResultVO addCodeRecord(ProductFlowCodeRecordAddDTO dto);


    /**
     * 过站记录校验
     *
     */
    void checkAddCodeRecord(ProductFlowCodeRecordCheckDTO productFlowCodeRecordCheckDTO);

    /**
     * 报工前检查
     * @param dto
     * @return
     */
    CheckReportBackDTO checkReport(CodeCheckReportDTO dto);
}
