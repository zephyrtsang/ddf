package com.yelink.dfs.open.v1.model;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.open.v1.model.dto.GridInsertDTO;
import com.yelink.dfs.open.v1.model.dto.GridPageDTO;
import com.yelink.dfs.open.v1.model.dto.GridUpdateDTO;
import com.yelink.dfs.service.model.FacCalEuiService;
import com.yelink.dfs.service.model.GridService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.extensions.Extension;
import io.swagger.v3.oas.annotations.extensions.ExtensionProperty;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Objects;


/**
 * @description: 车间管理接口
 * @author: shuang
 * @time: 2020/12/9
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/grids")
@AllArgsConstructor
@Tag(name = "工作中心/V1/车间管理接口")
public class GridOpenController extends BaseController {

    private GridService gridService;
    private RedisTemplate redisTemplate;


    /**
     * 查询指定id车间详细信息
     *
     * @param id
     * @return
     */
    @Operation(summary = "查询指定id车间详细信息")
    @Parameter(name = "id", description = "车间id")
    @GetMapping("/detail/{id}")
    public Result<GridEntity> detail(@PathVariable Integer id) {
        GridEntity gridEntity = gridService.getDetailById(id);
        if (gridEntity == null) {
            return Result.success();
        }
        return Result.success(gridEntity);
    }


    /**
     * 分页条件、模糊查询本厂区下的车间列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "分页条件查询车间列表")
    @PostMapping("/list")
    public Result<PageResult<GridEntity>> list(@RequestBody GridPageDTO dto) {
        return Result.success(gridService.list(dto.getAid(), dto.getGcode(), dto.getGname(), dto.getCurrent(), dto.getSize(), dto.getGcodes(), dto.getGnames()));
    }

    /**
     * 添加车间并绑定员工（员工为负责人）
     *
     * @param dto
     * @return
     */
    @Operation(summary = "添加车间并绑定员工（员工为负责人）", description = "返回状态码说明：\n" +
            "5110：所填写车间名称已存在\n" +
            "5109：所填写车间编号已存在\n" +
            "1208：操作此条数据失败")
    @PostMapping("/add")
    public Result add(@RequestBody @Valid GridInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        GridEntity gridEntity = JacksonUtil.convertObject(dto, GridEntity.class);
        gridService.add(gridEntity);
        return Result.success(gridEntity.getGid());
    }

    /**
     * 通过车间id删除车间
     *
     * @param id
     * @return
     */
    @Operation(summary = "通过车间id删除车间", description = "返回状态码说明：\n" +
            "5116：车间下存在未删除的产线\n" +
            "1208：操作此条数据失败")
    @Parameter(name = "id", description = "车间id")
    @DeleteMapping("/delete/{id}")
    public Result delete(@PathVariable Integer id) {
        gridService.deleteGrid(id, getUsername());
        return Result.success();
    }

    /**
     * 更新车间信息
     *
     * @param dto
     * @return
     */
    @Operation(summary = "更新车间信息", description = "更新车间信息")
    @PutMapping("/update")
    public Result update(@RequestBody @Valid GridUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        GridEntity gridEntity = JacksonUtil.convertObject(dto, GridEntity.class);
        gridEntity.setUpdateTime(new Date());
        boolean update = gridService.updateById(gridEntity);
        FacCalEuiService facCalEuiService = SpringUtil.getBean(FacCalEuiService.class);
        facCalEuiService.refreshByGid(gridEntity.getGid());
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        if (update) {
            return Result.success();
        } else {
            return Result.fail();
        }
    }

    /**
     * 根据id或者编码查询车间详情
     */
    @Operation(summary = "根据id或者编码查询车间详情", description = "传入id或者编码即可查询车间信息")
    @Parameters({
            @Parameter(name = "id", description = "车间id"),
            @Parameter(name = "gridCode", description = "车间编码"),
    })
    @GetMapping("/select/detail")
    public Result<GridEntity> getDetail(@RequestParam(value = "id", required = false) Integer id,
                                            @RequestParam(value = "gridCode", required = false) String gridCode) {
        if (Objects.isNull(id) && StringUtils.isBlank(gridCode)) {
            throw new ResponseException(RespCodeEnum.PARAM_NOT_NULL);
        }
        GridEntity gridEntity;
        if (StringUtils.isNotBlank(gridCode)) {
            gridEntity = gridService.lambdaQuery().eq(GridEntity::getGcode, gridCode).one();
        } else {
            gridEntity = gridService.getById(id);
        }
        if (Objects.isNull(gridEntity)) {
            return Result.success();
        }
        return Result.success(gridService.getDetailById(gridEntity.getGid()));
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            grid.add：新增车间
            grid.update：更新车间
            grid.delete：删除车间""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增车间", description = "grid.add"),
                    @Parameter(name = "更新车间", description = "grid.update"),
                    @Parameter(name = "删除车间", description = "grid.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<GridEntity>> message() {
        return KafkaMessageResult.success();
    }

}
