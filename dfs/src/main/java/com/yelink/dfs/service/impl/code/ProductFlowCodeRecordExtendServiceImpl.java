package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.code.ProductFlowCodeRecordExtendEntity;
import com.yelink.dfs.mapper.code.ProductFlowCodeRecordExtendMapper;
import com.yelink.dfs.service.code.ProductFlowCodeRecordExtendService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author yangyang
 * @Description 生产流水码记录扩展
 * @Date 2022/3/31 14:40
 */
@Slf4j
@Service
public class ProductFlowCodeRecordExtendServiceImpl extends ServiceImpl<ProductFlowCodeRecordExtendMapper, ProductFlowCodeRecordExtendEntity> implements ProductFlowCodeRecordExtendService {

    @Override
    public ProductFlowCodeRecordExtendEntity getEntity(Integer codeRecordId) {
        ProductFlowCodeRecordExtendEntity extendEntity = this.lambdaQuery().eq(ProductFlowCodeRecordExtendEntity::getCodeRecordId, codeRecordId).one();
        if (extendEntity != null) {
            return extendEntity;
        }
        return ProductFlowCodeRecordExtendEntity.builder()
                .codeRecordId(codeRecordId)
                .supplementaryReport(false)
                .build();
    }
}
