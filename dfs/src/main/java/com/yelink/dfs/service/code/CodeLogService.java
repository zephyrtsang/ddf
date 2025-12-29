package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordEntity;
import com.yelink.dfs.entity.code.dto.RelationOrderDTO;
import com.yelink.dfs.open.v1.code.dto.CodeLogPageDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeLogEntity;
import org.springframework.scheduling.annotation.Async;

import java.util.List;


/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2021-02-22 17:23
 */
public interface CodeLogService extends IService<CodeLogEntity> {

    Page<CodeLogEntity> getList(CodeLogPageDTO dto);


    /**
     * 根据条码号拿到日志列表
     *
     * @param code
     * @return
     */
    List<CodeLogEntity> listByCode(String code);

    @Async
    void add(ProductFlowCodeEntity productFlowCodeEntity, ProductFlowCodeRecordEntity productFlowCodeRecordEntity, String des, String type);

    /**
     * 获取关联单据列表
     *
     * @param code
     * @return
     */
   List<RelationOrderDTO> listRelationNumberByCode(String code);

    /**
     * 添加日志
     * @param productFlowCodeEntities
     * @param des
     */
    void addCodeLog(List<ProductFlowCodeEntity> productFlowCodeEntities, String des);

    /**
     * 添加日志
     * @param codeEntities
     */
    void addCodeLog(List<ProductFlowCodeEntity> codeEntities);
}
