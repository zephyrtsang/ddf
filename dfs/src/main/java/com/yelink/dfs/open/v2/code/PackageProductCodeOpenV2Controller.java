package com.yelink.dfs.open.v2.code;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.filter.search.impl.ProductFlowCodeSearchHandler;
import com.yelink.dfs.open.v2.code.dto.CodeBatchDeleteDTO;
import com.yelink.dfs.open.v2.code.dto.CodeDetailSelectDTO;
import com.yelink.dfs.open.v2.code.dto.PackageProductCodeInsertDTO;
import com.yelink.dfs.open.v2.code.dto.PackageProductCodeUpdateDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeQueryDTO;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeVO;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.filter.domain.WebPageResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 标识中心/包装成品码接口
 *
 * @author shiqidi
 */
@Tag(name = "标识中心/V2/生产模块/包装成品码接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/package_product/code")
public class PackageProductCodeOpenV2Controller extends BaseController {

    @Resource
    private ProductFlowCodeService productFlowCodeService;
    @Resource
    private ProductFlowCodeSearchHandler productFlowCodeSearchHandler;

    /**
     * 查询包装成品码详情
     *
     * @param dto
     * @return
     */
    @PostMapping("/detail")
    @Operation(summary = "查询包装成品码详情", description = "查询包装成品码详情")
    public Result<ProductFlowCodeVO> detail(@RequestBody CodeDetailSelectDTO dto) {
        ProductFlowCodeEntity productFlowCodeEntity = productFlowCodeService.detail(dto);
        return Result.success(productFlowCodeEntity, ProductFlowCodeVO.class);
    }

    /**
     * 批量新增包装成品码
     *
     * @param dtos
     * @return
     */
    @PostMapping("/batch/add")
    @Operation(summary = "批量新增包装成品码", description = "批量新增包装成品码")
    public Result batchAddProductionCode(@RequestBody @Validated List<PackageProductCodeInsertDTO> dtos) {
        List<ProductFlowCodeEntity> list = JacksonUtil.convertArray(dtos, ProductFlowCodeEntity.class);
        productFlowCodeService.batchAddProductionCode(list, getUsername());
        return Result.success();
    }

    /**
     * 批量更新包装成品码
     *
     * @param dtos
     * @return
     */
    @PostMapping("/batch/update")
    @Operation(summary = "批量更新包装成品码", description = "批量更新包装成品码")
    public Result batchUpdate(@RequestBody @Validated List<PackageProductCodeUpdateDTO> dtos) {
        List<ProductFlowCodeEntity> list = JacksonUtil.convertArray(dtos, ProductFlowCodeEntity.class);
        productFlowCodeService.batchUpdate(list, false);
        return Result.success();
    }

    /**
     * 批量删除包装成品码和过站记录
     *
     * @param dto
     * @return
     */
    @DeleteMapping("/batch/delete")
    @Operation(summary = "批量删除包装成品码和过站记录", description = "批量删除包装成品码和过站记录")
    public Result batchDelete(@RequestBody @Validated CodeBatchDeleteDTO dto) {
        productFlowCodeService.batchDelete(dto);
        return Result.success();
    }

    /**
     * 同步包装成品码
     *
     * @param dtos
     * @return
     */
    @PostMapping("/upsert")
    @Operation(summary = "同步包装成品码", description = """
            唯一标识:包装成品码，不存在新增，存在则更新。
            返回状态码说明：
            10065: 该流水码在系统中未找到，请检查""")
    public Result upsert(@RequestBody @Validated List<PackageProductCodeUpdateDTO> dtos) {
        List<ProductFlowCodeEntity> list = JacksonUtil.convertArray(dtos, ProductFlowCodeEntity.class);
        productFlowCodeService.batchUpdate(list, true);
        return Result.success();
    }

    /**
     * 查询包装成品码列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "查询包装成品码列表", description = "查询包装成品码列表")
    @PostMapping("/list")
    public Result<WebPageResult<ProductFlowCodeVO>> list(@RequestBody ProductFlowCodeQueryDTO dto) {
        WebPageResult<ProductFlowCodeVO> page = productFlowCodeSearchHandler.webSearchRead(dto);
        return Result.success(page);
    }

}
