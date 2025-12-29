package com.yelink.dfs.open.v1.code;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.entity.code.dto.CodeInformationDTO;
import com.yelink.dfs.entity.code.dto.CodeSelectDTO;
import com.yelink.dfs.entity.code.dto.CodeTargetDTO;
import com.yelink.dfs.entity.code.dto.FlowCodeInformationDTO;
import com.yelink.dfs.entity.product.dto.ProductFlowCodeSelectDTO;
import com.yelink.dfs.open.v1.code.dto.CodeLogInsertDTO;
import com.yelink.dfs.open.v1.code.dto.CodeLogPageDTO;
import com.yelink.dfs.open.v1.code.dto.ProductFlowCodeDTO;
import com.yelink.dfs.service.code.CodeLogService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeLogEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.CodeRelevanceEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.List;


/**
 * @Description: 条码日志接口
 * @Author: zengzhengfu
 * @Date: 2021/4/8
 */
@Tag(name = "标识中心/V1/条码中心接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/code")
public class CodeOpenController extends BaseController {

    private CodeLogService codeLogService;
    private ProductFlowCodeService productFlowCodeService;

    /**
     * 查询条码列表
     *
     * @return
     */
    @Operation(summary = "查询条码列表", description = "查询条码列表")
    @PostMapping("/list")
    public Result<PageResult<ProductFlowCodeEntity>> list(@RequestBody ProductFlowCodeSelectDTO productFlowCodeSelectDTO) {
        Page<ProductFlowCodeEntity> list = productFlowCodeService.list(productFlowCodeSelectDTO);
        return Result.success(list);
    }

    /**
     * 同步条码信息
     *
     * @param entityList
     * @return
     */
    @Operation(summary = "同步条码信息", description = "同步条码信息")
    @PostMapping("/syn")
    public Result synProductFlowCode(@RequestBody List<ProductFlowCodeDTO> entityList) {
        productFlowCodeService.synProductFlowCode(JacksonUtil.convertArray(entityList, ProductFlowCodeEntity.class), getUsername());
        return Result.success();
    }

    /**
     * 同步条码属性
     *
     * @param codeTargetDTOList
     * @return
     */
    @PostMapping("/code/syn/target")
    @Operation(summary = "同步条码属性", description = "同步条码属性")
    public Result<List<CodeInformationDTO>> sysCodeTarget(@RequestBody List<CodeTargetDTO> codeTargetDTOList) {
        productFlowCodeService.sysCodeTarget(codeTargetDTOList);
        return Result.success();
    }

    /**
     * 增加条码关联关系
     *
     * @return
     */
    @Operation(summary = "增加条码关联关系", description = "增加条码关联关系")
    @PostMapping("/code/relevance/add")
    public Result addCodeRelevance(@RequestBody CodeRelevanceEntity codeRelevanceEntity) {
        productFlowCodeService.relevanceCode(codeRelevanceEntity);
        return Result.success();
    }

    /**
     * 删除条码关联关系
     *
     * @return
     */
    @Operation(summary = "删除条码关联关系", description = "删除条码关联关系")
    @DeleteMapping("/code/relevance/delete")
    public Result removeRelevance(CodeRelevanceEntity codeRelevanceEntity) {
        productFlowCodeService.removeRelevance(codeRelevanceEntity);
        return Result.success();
    }

    /**
     * 条码日志列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "条码日志列表", description = "条码日志列表")
    @PostMapping("/log/list")
    public Result<PageResult<CodeLogEntity>> getList(@RequestBody CodeLogPageDTO dto) {
        Page<CodeLogEntity> page = codeLogService.getList(dto);
        return Result.success(page);
    }

    /**
     * 添加条码日志
     *
     * @return
     */
    @Operation(summary = "添加条码日志", description = "添加条码日志")
    @PostMapping("/log/add")
    public Result add(@RequestBody @Valid CodeLogInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        CodeLogEntity entity = JacksonUtil.convertObject(dto, CodeLogEntity.class);
        if (entity.getCreateTime() == null) {
            entity.setCreateTime(new Date());
        }
        codeLogService.save(entity);
        return Result.success(entity.getId());
    }

    /**
     * 删除条码日志
     *
     * @return
     */
    @Operation(summary = "删除条码日志", description = "删除条码日志")
    @DeleteMapping("/log/delete")
    public Result deleteById(@RequestParam Integer id) {
        codeLogService.removeById(id);
        return Result.success();
    }


    /**
     * 查询条码详情信息
     *
     * @param codeSelectDTO
     * @return
     */
    @PostMapping("/get/information")
    @Operation(summary = "查询条码信息", description = "查询条码信息")
    public Result<FlowCodeInformationDTO> getCodeInformation(@RequestBody CodeSelectDTO codeSelectDTO) {
        return Result.success(productFlowCodeService.getCodeInformation(codeSelectDTO));
    }
}
