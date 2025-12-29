package com.yelink.dfs.open.v1.pack;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.pack.PackageSchemeEntity;
import com.yelink.dfs.open.v1.pack.dto.PackageCodeParamDTO;
import com.yelink.dfs.service.pack.PackageSchemeService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Description: AQL对外接口
 * @Author: Chensn
 * @Date: 2023/05/31
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/package")
@Tag(name = "配置中心/V1/包装方案接口")
public class PackageOpenController extends BaseController {

    private PackageSchemeService packageSchemeService;

    /**
     * 通过包装方案编码获取包装方案对象
     *
     * @return
     */
    @Operation(summary = "通过包装方案编码获取包装方案对象", description = "通过包装方案编码获取包装方案对象")
    @PostMapping("/detail")
    public Result<PackageSchemeEntity> getList(@RequestBody PackageCodeParamDTO paramDTO) {
        return Result.success(packageSchemeService.getDetailByCode(paramDTO.getPackageSchemeCode()));
    }

}
