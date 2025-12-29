package com.yelink.dfs.service.code;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;

/**
 * @author yangyang
 * @Description 生产流水码
 * @Date 2022/3/31 14:38
 */
public interface ProductFlowCodeRecordExtendService extends IService<ProductFlowCodeRecordExtendEntity> {

    /**
     * 根据记录ID查询扩展信息
     * @param codeRecordId
     * @return
     */
    ProductFlowCodeRecordExtendEntity getEntity(Integer codeRecordId);

}
