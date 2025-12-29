package com.yelink.dfs.inner;

import com.yelink.dfs.entity.product.ReplaceSchemeMaterialEntity;
import com.yelink.dfs.service.product.ReplaceSchemeMaterialService;
import com.yelink.dfscommon.api.dfs.ReplaceSchemeInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/9/1 19:15
 */
@AllArgsConstructor
@RestController
public class InnerReplaceSchemeMaterialController implements ReplaceSchemeInterface {

    private ReplaceSchemeMaterialService replaceSchemeMaterialService;

    @Override
    public ResponseData getDetailByReplaceSchemeMaterialIds(List<Integer> replaceSchemeMaterialIds) {
        List<ReplaceSchemeMaterialEntity> replaceSchemeMaterialEntities = replaceSchemeMaterialService.lambdaQuery()
                .in(ReplaceSchemeMaterialEntity::getId, replaceSchemeMaterialIds)
                .list();
        return ResponseData.success(replaceSchemeMaterialEntities);
    }
}
