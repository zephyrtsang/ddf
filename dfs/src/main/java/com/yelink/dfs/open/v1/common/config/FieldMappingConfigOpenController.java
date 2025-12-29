package com.yelink.dfs.open.v1.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.config.FieldMappingService;
import com.yelink.dfscommon.dto.common.config.FieldMappingSelectDTO;
import com.yelink.dfscommon.entity.dfs.FieldMappingEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V1/字段映射关系接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/field/mapping")
public class FieldMappingConfigOpenController extends BaseController {

    private final FieldMappingService fieldMappingService;

    /**
     * 获取字段下推映射关系列表
     *
     * @return
     */
    @Operation(summary = "获取字段下推映射关系列表", description = "获取字段下推映射关系列表")
    @PostMapping("/list")
    public Result<List<FieldMappingEntity>> getFieldMappingList(@RequestBody FieldMappingSelectDTO selectDTO) {
        return Result.success(fieldMappingService.getFieldMappingList(selectDTO));
    }

}
