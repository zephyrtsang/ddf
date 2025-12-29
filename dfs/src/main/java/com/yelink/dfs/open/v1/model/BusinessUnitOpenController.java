package com.yelink.dfs.open.v1.model;

import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import com.yelink.dfs.entity.model.dto.BusinessUnitAddDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitSelectDTO;
import com.yelink.dfs.entity.model.dto.BusinessUnitUpdateDTO;
import com.yelink.dfs.entity.model.vo.BusinessUnitVO;
import com.yelink.dfs.service.model.BusinessUnitService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 业务主体
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "工作中心/V1/业务单元接口")
@RequestMapping("/v1/open/businessUnit")
public class BusinessUnitOpenController {

    private BusinessUnitService businessUnitService;

    @Operation(summary = "业务单元状态枚举")
    @GetMapping("/stateList")
    public Result<List<CommonType>> stateList() {
        return Result.success(CommonType.covertToList(BusinessUnitStateEnum.class));
    }

    @Operation(summary = "业务单元列表")
    @PostMapping("/list")
    public Result<List<BusinessUnitVO>> list(@RequestBody BusinessUnitSelectDTO dto) {
        return Result.success(businessUnitService.selectList(dto));
    }
    @Operation(summary = "业务单元分页")
    @PostMapping("/page")
    public Result<PageResult<BusinessUnitVO>> page(@RequestBody BusinessUnitSelectDTO dto) {
        return Result.success(businessUnitService.selectPage(dto));
    }

    @Operation(summary = "业务单元新增")
    @PostMapping("/add")
    public Result<?> add(@RequestBody @Valid BusinessUnitAddDTO dto) {
        businessUnitService.add(dto);
        return Result.success();
    }

    @Operation(summary = "业务单元更新")
    @PutMapping("/update")
    public Result<?> update(@RequestBody @Valid BusinessUnitUpdateDTO dto) {
        businessUnitService.update(dto);
        return Result.success();
    }

    @Operation(summary = "业务单元删除")
    @Parameters({
            @Parameter(name = "id", description = "业务单元id"),
    })
    @DeleteMapping("/delete")
    public Result<?> delete(@RequestParam Integer id) {
        businessUnitService.delete(id);
        return Result.success();
    }
}
