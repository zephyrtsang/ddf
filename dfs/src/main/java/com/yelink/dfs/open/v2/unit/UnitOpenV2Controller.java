package com.yelink.dfs.open.v2.unit;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.open.v2.unit.dto.UnitDeleteDTO;
import com.yelink.dfs.open.v2.unit.dto.UnitDetailDTO;
import com.yelink.dfs.open.v2.unit.dto.UnitInsertDTO;
import com.yelink.dfs.open.v2.unit.dto.UnitQueryDTO;
import com.yelink.dfs.open.v2.unit.vo.UnitVO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.swagger.annotation.CustomApiOperation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/units")
@Tag(name = "工艺中心/V2/单位接口")
public class UnitOpenV2Controller extends BaseController {

    private DictService dictService;

    /**
     * 查询单位列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/list")
    @Operation(summary = "查询单位列表", description = "查询单位列表")
    public Result<PageResult<UnitVO>> unitList(@RequestBody UnitQueryDTO dto) {
        Page<DictEntity> list = dictService.unitOpenList2(dto);
        return Result.success(list, UnitVO.class);
    }

    @PostMapping("/unit/detail/name")
    @Operation(summary = "通过单位名称获取单位详情", description = "通过单位名称获取单位详情")
    public Result<UnitVO> getUnitDetailByName(@RequestBody @Validated UnitDetailDTO dto) {
        QueryWrapper<DictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(dto.getName()), "BINARY name", dto.getName());
        queryWrapper.lambda().eq(DictEntity::getType, DictTypeEnum.UNIT.getType());
        DictEntity entity = dictService.getOne(queryWrapper);
        return Result.success(entity, UnitVO.class);
    }

    @CustomApiOperation(msgCodes = {"4502", "DFS.UNIT.0001", "DFS.UNIT.0002", "DFS.UNIT.0003", "DFS.UNIT.0004"})
    @PostMapping("/unit/insert")
    @Operation(summary = "新增单位信息", description = "新增单位信息")
    public Result addUnits(@RequestBody @Validated UnitInsertDTO dto) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        dictService.addUnits(entity);
        return Result.success(entity.getId());
    }

    @CustomApiOperation(msgCodes = {"4502", "DFS.UNIT.0001", "DFS.UNIT.0002", "DFS.UNIT.0003", "DFS.UNIT.0004"})
    @PostMapping("/unit/upsert")
    @Operation(summary = "新增-更新单位信息", description = "新增-更新单位信息，唯一标识:单位名称，不存在新增，存在则更新")
    public Result upsertUnits(@RequestBody @Validated UnitInsertDTO dto) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);
        dictService.upsertUnits(entity);
        return Result.success();
    }

    @DeleteMapping("/unit/delete")
    @Operation(summary = "通过名称/编码删除单位")
    public Result deleteUnit(@RequestBody UnitDeleteDTO dto) {
        DictEntity entity;
        if (StringUtils.isNotBlank(dto.getName())) {
            entity = dictService.lambdaQuery().eq(DictEntity::getName, dto.getName()).one();
        } else if (StringUtils.isNotBlank(dto.getCode())) {
            entity = dictService.lambdaQuery().eq(DictEntity::getCode, dto.getCode()).one();
        } else {
            return Result.fail();
        }
        if (entity == null) {
            return Result.success();
        }

        dictService.deleteUnit(entity.getId());
        return Result.success();
    }

}
