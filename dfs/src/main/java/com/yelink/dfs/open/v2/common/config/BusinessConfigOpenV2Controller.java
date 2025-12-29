package com.yelink.dfs.open.v2.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.common.config.dto.FullPathCodeV2DTO;
import com.yelink.dfs.open.v2.common.config.vo.BusinessConfigVO;
import com.yelink.dfs.open.v2.common.config.vo.BusinessConfigValueVO;
import com.yelink.dfs.service.common.config.BusinessConfigService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfscommon.dto.common.config.FullPathCodeDTO;
import com.yelink.dfscommon.entity.dfs.BusinessConfigEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

/**
 * @author sunwu
 * @Date 2022/11/1 15:01
 */
@Tag(name = "配置中心/V2/软件参数配置接口")
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/business/config")
public class BusinessConfigOpenV2Controller extends BaseController {

    private final BusinessConfigService businessConfigService;
    private final BusinessConfigValueService businessConfigValueService;

    /**
     * 根据编码查询配置详情
     *
     * @return
     */
    @Operation(summary = "根据编码查询配置详情", description = "根据编码查询配置详情")
    @PostMapping("/detail")
    public Result<BusinessConfigVO> detailByFullPathCode(@RequestBody @Validated FullPathCodeV2DTO dto) {
        BusinessConfigEntity one = businessConfigService.lambdaQuery().select(BusinessConfigEntity::getId)
                .eq(BusinessConfigEntity::getFullPathCode, dto.getFullPathCode()).one();
        if (one != null) {
            return Result.success(businessConfigService.getEntityById(one.getId()), BusinessConfigVO.class);
        }
        return Result.success();
    }

    /**
     * 查询某节点下的配置值，并包装成map返回，value是json格式数据
     *
     * @return
     */
    @Operation(summary = "查询某节点下的配置值，并包装成map返回，value是json格式数据", description = "查询某节点下的配置值，并包装成map返回，value是json格式数据")
    @PostMapping("/value/map")
    public Result<Map<String, String>> getValueMap(@RequestBody @Validated FullPathCodeV2DTO dto) {
        return Result.success(businessConfigService.getValueMap(JacksonUtil.convertObject(dto, FullPathCodeDTO.class)));
    }

    /**
     * 查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值
     *
     * @return
     */
    @Operation(summary = "查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值", description = "查询所有配置值列表，包含该节点和该节点下的所有子节点的配置值")
    @PostMapping("/get/all/value/list")
    public Result<List<BusinessConfigValueVO>> getAllValueList(@RequestBody @Validated FullPathCodeV2DTO dto) {
        return Result.success(businessConfigValueService.getAllValueList(dto.getFullPathCode()), BusinessConfigValueVO.class);
    }

    @Operation(summary = "根据全路径查询配置值")
    @PostMapping("/value")
    public Result<String> getValue(@RequestBody @Validated FullPathCodeV2DTO dto) {
        return Result.success(businessConfigValueService.getValue(dto.getFullPathCode()), String.class);
    }

}
