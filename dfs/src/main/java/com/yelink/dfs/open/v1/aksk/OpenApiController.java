package com.yelink.dfs.open.v1.aksk;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiAddDTO;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiDeleteDTO;
import com.yelink.dfs.open.v1.aksk.dto.OpenApiRequestDTO;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;


/**
 * @Description: AQL对外接口
 * @Author: Chensn
 * @Date: 2023/05/31
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/api")
@Tag(name = "V1/对外API模块/API接口")
public class OpenApiController extends BaseController {

    private OpenApiConfigService openApiConfigService;
    private static String OPEN = "open";

    /**
     * 获取openApi列表
     *
     * @return
     */
    @Operation(summary = "获取openApi列表", description = "获取openApi列表", hidden = true)
    @Parameters({
            @Parameter(name = "modelCode", description = "模块编号"),
            @Parameter(name = "interfaceCode", description = "接口编号"),
    })
    @GetMapping("/list")
    public Result<List<ExtApiConfig>> apiList(@RequestParam(value = "modelCode", required = false) String modelCode,
                                              @RequestParam(value = "interfaceCode", required = false) String interfaceCode) {
        // 只能获取open类型的接口，内部接口不能获取也不能编辑
        List<ExtApiConfig> open = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getService, OPEN)
                .like(StringUtils.isNotBlank(modelCode), ExtApiConfig::getModel, modelCode)
                .like(StringUtils.isNotBlank(interfaceCode), ExtApiConfig::getInterfaceCode, interfaceCode)
                .list();
        return Result.success(open);
    }

    /**
     * 更新openApi接口
     *
     * @return
     */
    @Operation(summary = "更新openApi接口", description = "更新openApi接口(只能允许更新接口路径)", hidden = true)
    @PostMapping("/update")
    public Result updateApi(@RequestBody ExtApiConfig extApiConfig) {
        // 只能获取open类型的接口，内部接口不能获取也不能编辑
        if (!extApiConfig.getService().equals(OPEN)) {
            throw new ResponseException("只能编辑service为open的接口");
        }
        openApiConfigService.lambdaUpdate()
                .eq(ExtApiConfig::getModel, extApiConfig.getModel())
                .eq(ExtApiConfig::getInterfaceCode, extApiConfig.getInterfaceCode())
                .set(ExtApiConfig::getPath, extApiConfig.getPath())
                .update();
        return Result.success();
    }

    /**
     * 新增openApi接口
     *
     * @return
     */
    @PostMapping("/add")
    @Operation(summary = "新增openApi接口", hidden = true)
    public Result addApi(@RequestBody OpenApiAddDTO dto) {
        ExtApiConfig extApiConfig = JacksonUtil.convertObject(dto, ExtApiConfig.class);
        openApiConfigService.save(extApiConfig);
        return Result.success();
    }

    /**
     * 删除openApi接口
     *
     * @return
     */
    @DeleteMapping("/delete")
    @Operation(summary = "删除openApi接口", hidden = true)
    public Result deleteApi(@RequestBody OpenApiDeleteDTO dto) {
        openApiConfigService.lambdaUpdate()
                .eq(ExtApiConfig::getService, dto.getService())
                .eq(ExtApiConfig::getModel, dto.getModel())
                .eq(ExtApiConfig::getInterfaceCode, dto.getInterfaceCode())
                .remove();
        return Result.success();
    }

    /**
     * 调用openApi接口
     *
     * @return
     */
    @PostMapping("/request")
    @Operation(summary = "调用openApi接口", hidden = true)
    public Result requestApi(@RequestBody OpenApiRequestDTO dto) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getService, dto.getService())
                .eq(ExtApiConfig::getModel, dto.getModel())
                .eq(ExtApiConfig::getInterfaceCode, dto.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(dto.getBody()).param(dto.getParam()).build();
        JSONObject request = ExtApiUtil.call(req);
        return Result.success(request);
    }


}
