package com.yelink.dfs.open.v1.target;

import com.yelink.dfs.entity.target.TargetModelEntity;
import com.yelink.dfs.service.target.TargetModelService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author idea
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/target_model")
@Tag(name = "指标中心/V1/指标模型")
public class TargetModelController {

    @Resource
    private TargetModelService targetModelService;

    @Parameter(name = "targetName", required = true, description = "指标名称")
    @Operation(summary = "判断指标是否存在")
    @GetMapping("/exists_target")
    public Result<?> existsTarget(@RequestParam(value = "targetName") String targetName) {
        boolean exists = targetModelService.lambdaQuery().eq(TargetModelEntity::getTargetName, targetName).exists();
        return Result.success(exists);
    }

}
