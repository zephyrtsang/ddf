package com.yelink.dfs.open.v2.common;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v2.common.dto.BatchDeleteDTO;
import com.yelink.dfs.open.v2.common.dto.DictInsertReturnVO;
import com.yelink.dfs.open.v2.common.dto.DictInsertV2DTO;
import com.yelink.dfs.open.v2.common.dto.DictQueryDTO;
import com.yelink.dfs.open.v2.common.dto.DictUpdateV2DTO;
import com.yelink.dfs.open.v2.common.dto.DictVO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.MyPage;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/dicts")
@Tag(name = "配置中心/V2/查询字段接口")
@Validated
public class DictOpenV2Controller extends BaseController {

    private DictService dictService;

    /**
     * 批量删除条款
     * @param batchDeleteDTO
     * @return
     */
    @Operation(summary = "批量删除条款")
    @DeleteMapping("/terms/delete")
    public Result delete(@RequestBody BatchDeleteDTO batchDeleteDTO) {
        dictService.batchDeleteTerms(batchDeleteDTO);
        return Result.success();
    }

    /**
     * 批量新增条款信息列表
     * @param insertDTOS
     * @return
     */
    @Operation(summary = "批量新增条款", description = """
            返回状态码说明：
            5142：传入的参数不能为空
            """)
    @PostMapping("/terms/insert")
    public Result<List<DictInsertReturnVO>> insert(@RequestBody @Valid List<DictInsertV2DTO> insertDTOS) {
        if (CollectionUtils.isEmpty(insertDTOS)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        return Result.success(dictService.batchAddTerms(insertDTOS));
    }

    /**
     * 获取条款列表信息
     */
    @Operation(description = "查询条款列表")
    @PostMapping("/terms/list")
    public Result<PageResult<DictEntity>> termsList(@RequestBody DictQueryDTO dictQueryDTO) {
         MyPage<DictVO> dictEntityPage = dictService.queryList(dictQueryDTO);
         return Result.success(dictEntityPage,DictEntity.class);
    }

    /**
     * 查询条款类型详情
     */
    @Operation(description = "查询条款类型详情")
    @GetMapping("/terms/type")
    public Result<List<CommonType>> termsType(){
        List<CommonType> commonTypes = dictService.termsType();
        return Result.success(commonTypes);
    }

    @Operation(summary = "批量更新条款", description = """
            返回状态码说明：
            5142: 传入的参数不能为空
            4501: 条款名称重复
            4566: 条款不存在""")
    @PostMapping("/terms/update")
    public Result updateTerms(@RequestBody @Valid List<DictUpdateV2DTO> dictUpdateDTOS) {
        if (CollectionUtils.isEmpty(dictUpdateDTOS)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        dictService.batchUpdateTerms(dictUpdateDTOS);
        return Result.success();
    }
}
