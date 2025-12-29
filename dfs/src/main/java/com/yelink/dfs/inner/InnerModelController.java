package com.yelink.dfs.inner;

import com.yelink.dfs.entity.model.ModelEntity;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfscommon.api.dfs.ModelInterface;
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
public class InnerModelController implements ModelInterface {

    private final ModelService modelService;

    @Override
    public ResponseData getById(Integer modelId) {
        return ResponseData.success(modelService.getById(modelId));
    }

    @Override
    public ResponseData getByLineModelNames(List<String> lineModelNames) {
        List<ModelEntity> modelEntities = modelService.lambdaQuery().in(ModelEntity::getName, lineModelNames).list();
        return ResponseData.success(modelEntities);
    }
}
