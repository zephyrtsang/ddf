package com.yelink.dfs.open.v1.unit;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.DictTypeEnum;
import com.yelink.dfs.open.v1.unit.dto.UnitDeleteDTO;
import com.yelink.dfs.open.v1.unit.dto.UnitDetailDTO;
import com.yelink.dfs.open.v1.unit.dto.UnitInsertDTO;
import com.yelink.dfs.open.v1.unit.dto.UnitSelectDTO;
import com.yelink.dfs.service.common.DictService;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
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
 * @Description: 获取系统常用单位（对接宝安信通院）
 * @Author: SQ
 * @Date: 2022/1/26 15:36
 * @Version:1.0
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open")
@Tag(name = "工艺中心/V1/单位接口")
public class UnitOpenController extends BaseController {

    private DictService dictService;

    /**
     * 查询单位列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/units")
    @Operation(summary = "查询单位列表", description = "查询单位列表")
    public Result<PageResult<DictEntity>> unitList(@RequestBody UnitSelectDTO dto) {
        Integer current = dto.getCurrent();
        Integer size = dto.getSize();
        current = current == null ? 1 : current;
        size = size == null ? 100 : size > 100 ? 100 : size;

        Page<DictEntity> list = dictService.unitOpenList(dto.getName(), current, size);
        return Result.success(list);
    }

    @GetMapping("/unit/detail/{id}")
    @Operation(summary = "获取单位详情", description = "获取单位详情")
    @Parameter(name = "id", description = "主键id")
    public Result<DictEntity> getUnitDetail(@PathVariable(value = "id") Integer id) {
        DictEntity entity = dictService.getById(id);
        return Result.success(entity);
    }

    @PostMapping("/unit/detail/name")
    @Operation(summary = "通过单位名称获取单位详情", description = "通过单位名称获取单位详情")
    public Result<DictEntity> getUnitDetailByName(@RequestBody UnitDetailDTO dto) {
        QueryWrapper<DictEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq(StringUtils.isNotBlank(dto.getName()), "BINARY name", dto.getName());
        queryWrapper.lambda().eq(DictEntity::getType, DictTypeEnum.UNIT.getType());
        DictEntity entity = dictService.getOne(queryWrapper);
        return Result.success(entity);
    }

    @PostMapping("/unit/insert")
    @Operation(summary = "新增单位信息", description = "新增单位信息")
    public Result addUnits(@RequestBody UnitInsertDTO dto) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        dictService.addUnits(entity);
        return Result.success();
    }

    @PostMapping("/unit/upsert")
    @Operation(summary = "新增-更新单位信息", description = "新增-更新单位信息，唯一标识:单位名称，不存在新增，存在则更新")
    public Result upsertUnits(@RequestBody UnitInsertDTO dto) {
        DictEntity entity = JacksonUtil.convertObject(dto, DictEntity.class);
        Date now = new Date();
        entity.setCreateTime(now);
        entity.setUpdateTime(now);
        dictService.upsertUnits(entity);
        return Result.success();
    }

    @PutMapping("/unit/update")
    @Operation(summary = "修改单位信息", description = "修改单位信息")
    public Result updateUnit(@RequestBody DictEntity entity) {
        entity.setUpdateTime(new Date());
        dictService.updateUnit(entity);
        return Result.success();
    }

    @DeleteMapping("/unit/delete/{id}")
    @Parameter(name = "id", description = "主键id")
    @Operation(summary = "删除单位")
    public Result deleteUnit(@PathVariable Integer id) {
        DictEntity entity = dictService.getById(id);
        dictService.deleteUnit(id);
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

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            materialUnit.add：新增物料单位
            materialUnit.update：修改物料单位
            materialUnit.delete：删除物料单位
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增物料单位", description = "materialUnit.add"),
                    @Parameter(name = "修改物料单位", description = "materialUnit.update"),
                    @Parameter(name = "删除物料单位", description = "materialUnit.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<DictEntity>> message() {
        return KafkaMessageResult.success();
    }

}
