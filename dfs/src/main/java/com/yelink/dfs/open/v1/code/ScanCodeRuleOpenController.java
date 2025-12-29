package com.yelink.dfs.open.v1.code;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.code.ScanCodeRuleStateEnum;
import com.yelink.dfs.entity.code.ScanCodeRuleEntity;
import com.yelink.dfs.open.v1.code.dto.ScanCodeRuleInsertDTO;
import com.yelink.dfs.open.v1.code.dto.ScanCodeRuleUpdateDTO;
import com.yelink.dfs.service.code.ScanCodeRuleService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleResolverDTO;
import com.yelink.dfscommon.dto.ScanCodeRuleSelectDTO;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author huangxiaocheng
 * @Description 扫码规则
 * @Date 2022/3/31 14:36
 */
@Tag(name = "标识中心/V1/解码规则接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/scan/code/rule")
public class ScanCodeRuleOpenController extends BaseController {

    private ScanCodeRuleService scanCodeRuleService;

    /**
     * 获取解码规则列表
     *
     * @return
     */
    @Operation(summary = "获取解码规则列表", description = "获取解码规则列表")
    @PostMapping("/list")
    public Result<PageResult<ScanCodeRuleEntity>> list(@RequestBody ScanCodeRuleSelectDTO scanCodeRuleSelectDTO) {
        return Result.success(scanCodeRuleService.list(scanCodeRuleSelectDTO));
    }

    /**
     * 获取解码规则
     *
     * @return
     */
    @Operation(summary = "获取解码规则", description = "获取解码规则")
    @PostMapping("/get")
    public Result<ScanCodeRuleEntity> get(@RequestBody ScanCodeRuleGetDTO scanCodeRuleGetDTO) {
        return Result.success(scanCodeRuleService.getByCode(scanCodeRuleGetDTO));
    }

    /**
     * 添加解码规则
     *
     * @param dto
     * @return
     */
    @Operation(summary = "添加解码规则", description = "添加解码规则")
    @PostMapping("/add")
    public Result add(@RequestBody @Valid ScanCodeRuleInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ScanCodeRuleEntity scanCodeRuleEntity = JacksonUtil.convertObject(dto, ScanCodeRuleEntity.class);
        scanCodeRuleEntity.setCreateBy(getUsername());
        scanCodeRuleEntity.setCreateTime(new Date());
        scanCodeRuleEntity.setCanDelete(false);
        scanCodeRuleEntity.setState(ScanCodeRuleStateEnum.ENABLE.getCode());
        scanCodeRuleService.add(scanCodeRuleEntity);
        return Result.success();
    }

    /**
     * 修改解码规则
     *
     * @param dto
     * @return
     */
    @Operation(summary = "修改解码规则", description = "修改解码规则")
    @PutMapping("/edit")
    public Result edit(@RequestBody @Valid ScanCodeRuleUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        ScanCodeRuleEntity scanCodeRuleEntity = JacksonUtil.convertObject(dto, ScanCodeRuleEntity.class);
        scanCodeRuleEntity.setUpdateBy(getUsername());
        scanCodeRuleEntity.setUpdateTime(new Date());
        scanCodeRuleService.edit(scanCodeRuleEntity);
        return Result.success();
    }

    /**
     * 删除解码规则
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "解码规则id", required = true)
    })
    @Operation(summary = "删除解码规则", description = "删除解码规则")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        scanCodeRuleService.removeById(id);
        return Result.success();
    }

    /**
     * 解码规则详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "解码规则id", required = true)
    })
    @Operation(summary = "解码规则详情", description = "解码规则详情")
    @GetMapping("/detail/{id}")
    public Result<ScanCodeRuleEntity> detail(@PathVariable Integer id) {
        return Result.success(scanCodeRuleService.detailById(id));
    }

    /**
     * 条码解析
     *
     * @return
     */
    @Operation(summary = "条码解析", description = "条码解析")
    @PostMapping("/resolver")
    public Result resolver(@RequestBody ScanCodeRuleResolverDTO dto) {
        return Result.success(scanCodeRuleService.resolver(dto));
    }

}
