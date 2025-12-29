package com.yelink.dfs.open.v2.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.target.record.dto.CheckReportBackDTO;
import com.yelink.dfs.open.v2.code.dto.CodeCheckReportDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordAddDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordCheckDTO;
import com.yelink.dfs.open.v2.code.dto.ProductFlowCodeRecordQueryDTO;
import com.yelink.dfs.open.v2.code.vo.CodeRecordResultVO;
import com.yelink.dfs.open.v2.code.vo.ProductFlowCodeRecordVO;
import com.yelink.dfs.service.code.ProductFlowCodeRecordService;
import com.yelink.dfs.service.code.v2.ProductFlowCodeRecordV2Service;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.simpleframework.xml.core.Validate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 标识中心/条码过站记录接口V2
 *
 * @author shiqidi
 */
@Tag(name = "标识中心/V2/条码过站记录接口")
@Slf4j
@RestController
@RequestMapping("/v2/open/code/record")
public class ProductFlowCodeRecordOpenV2Controller extends BaseController {

    @Resource
    private ProductFlowCodeRecordService productFlowCodeRecordService;
    @Resource
    private ProductFlowCodeRecordV2Service productFlowCodeRecordV2Service;

    /**
     * 查询过站记录列表
     *
     * @param dto 查询过站记录实体
     * @return 过站记录列表
     */
    @Operation(summary = "查询过站记录列表", description = "查询过站记录列表")
    @PostMapping("/list")
    public Result<PageResult<ProductFlowCodeRecordVO>> recordList(@RequestBody ProductFlowCodeRecordQueryDTO dto) {
        Page<ProductFlowCodeRecordVO> page = productFlowCodeRecordService.getList(dto);
        return Result.success(page);
    }

    /**
     * 过站记录校验
     *
     * @param dto 校验过站记录实体
     */
    @Operation(summary = "过站记录校验", description = "过站记录校验")
    @PostMapping("/check")
    public Result<?> checkCodeRecord(@RequestBody ProductFlowCodeRecordCheckDTO dto) {
        if (StringUtils.isBlank(dto.getCode())) {
            throw new ResponseException("条码号不能为空");
        }
        if (dto.getCraftProcedureId()==null) {
            throw new ResponseException("工艺工序id不能为空");
        }
        productFlowCodeRecordV2Service.checkAddCodeRecord(dto);
        return Result.success();
    }


    /**
     * 新增过站记录接口
     *
     * @param dto 新增过站记录实体
     */
    @Operation(summary = "新增过站记录", description = "新增过站记录")
    @PostMapping("/add")
    public Result<CodeRecordResultVO> addCodeRecord(@RequestBody ProductFlowCodeRecordAddDTO dto) {
        return Result.success(productFlowCodeRecordV2Service.addCodeRecord(dto));
    }

    @Operation(summary = "报工前检查")
    @PostMapping("/check/report")
    public Result<CheckReportBackDTO> checkReport(@RequestBody @Validate CodeCheckReportDTO dto) {
        return Result.success(productFlowCodeRecordV2Service.checkReport(dto));
    }

}
