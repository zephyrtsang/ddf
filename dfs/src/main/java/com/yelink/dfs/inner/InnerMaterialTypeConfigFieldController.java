package com.yelink.dfs.inner;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.product.MaterialTypeConfigFieldEntity;
import com.yelink.dfs.service.product.MaterialTypeConfigFieldService;
import com.yelink.dfscommon.api.dfs.MaterialTypeConfigFieldInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/8/8 9:54
 */
@RestController
public class InnerMaterialTypeConfigFieldController implements MaterialTypeConfigFieldInterface {
    @Resource
    private MaterialTypeConfigFieldService materialTypeConfigFieldService;

    @Override
    public ResponseData listUsingMaterialField() {
        // 获取有启用字段全集
        return ResponseData.success(materialTypeConfigFieldService.listUsing());
    }

    @Override
    public ResponseData getNoEnableMaterialFields() {
        List<String> fields = materialTypeConfigFieldService.getNoEnableMaterialFields();
        return ResponseData.success(fields);
    }

    @Override
    public ResponseData getEnableMaterialFields() {
        LambdaQueryWrapper<MaterialTypeConfigFieldEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(MaterialTypeConfigFieldEntity::getIsUsing, true);
        List<MaterialTypeConfigFieldEntity> list = materialTypeConfigFieldService.list(lambdaQueryWrapper);
        Map<String, MaterialTypeConfigFieldEntity> resultMap = new HashMap<>();
        if(CollectionUtils.isEmpty(list)){
            return ResponseData.success(resultMap);
        }
        for(MaterialTypeConfigFieldEntity materialTypeConfigFieldEntity:list){
            resultMap.put(materialTypeConfigFieldEntity.getFieldCode(),materialTypeConfigFieldEntity);
        }
        return ResponseData.success(resultMap.values());
    }
}
