package com.yelink.dfs.open.v1.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.constant.user.TeamTypeEnum;
import com.yelink.dfs.entity.order.WorkOrderTeamEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.user.dto.SysTeamBindDTO;
import com.yelink.dfs.open.v1.user.dto.SysTeamInsertDTO;
import com.yelink.dfs.open.v1.user.dto.SysTeamPageDTO;
import com.yelink.dfs.open.v1.user.dto.SysTeamPersonnelDTO;
import com.yelink.dfs.open.v1.user.dto.SysTeamUpdateDTO;
import com.yelink.dfs.service.user.SysTeamService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.CommonEnum;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.SysTeamEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;


/**
 * @description: 班组信息
 * @author: zhenghengqiu
 * @time: 2022/5/31 16:37
 */
@Tag(name = "工作中心/V1/班组接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/teams")
public class TeamOpenController extends BaseController {

    private SysTeamService sysTeamService;

    /**
     * 生产类型的班组列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "生产类型的班组列表", description = "生产类型的班组列表")
    @PostMapping("/list")
    public Result<PageResult<SysTeamEntity>> list(@RequestBody SysTeamPageDTO dto) {
        dto.setTeamType(TeamTypeEnum.PRODUCTION.getCode());
        Page<SysTeamEntity> list = sysTeamService.list(dto);
        return Result.success(list);
    }

    /**
     * 班组列表
     *
     * @param dto
     * @return
     */
    @Operation(summary = "班组列表", description = "班组列表")
    @PostMapping("/list/all")
    public Result<PageResult<SysTeamEntity>> getAllList(@RequestBody SysTeamPageDTO dto) {
        Page<SysTeamEntity> list = sysTeamService.list(dto);
        return Result.success(list);
    }

    /**
     * 添加班组
     *
     * @param dto
     * @param bindingResult
     * @return
     */
    @Operation(summary = "添加班组", description = "返回状态码说明：\n" +
            "3210：班组编号重复")
    @PostMapping("/insert")
    @OpLog(module = "班组管理",
            opType = OperationType.ADD,
            objectType = "班组",
            detail = "新增了班组编号为#{teamCode}的班组",
            serviceClass = SysTeamService.class,
            queryMethod = "detailById"
    )
    public Result add(@RequestBody @Valid SysTeamInsertDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysTeamEntity teamEntity = JacksonUtil.convertObject(dto, SysTeamEntity.class);
        teamEntity.setCreateTime(new Date());
        teamEntity.setUpdateTime(new Date());
        if (sysTeamService.saveEntity(teamEntity)) {
            return Result.success(teamEntity.getId());
        }
        return Result.fail();
    }

    /**
     * 班组绑定组员
     *
     * @param dto
     * @return
     */
    @Operation(summary = "班组绑定组员", description = "班组绑定组员")
    @PostMapping("/bind")
    public Result bind(@RequestBody SysTeamBindDTO dto) {
        sysTeamService.bind(dto.getId(), dto.getUserIds());
        return Result.success();
    }

    /**
     * 更新班组
     *
     * @param dto
     * @return
     */
    @Operation(summary = "更新班组", description = "更新班组")
    @PutMapping("/update")
    // @OperLog(module = "班组管理", type = OperationType.UPDATE, desc = "修改了班组编号为#{teamCode}的班组")
    @OpLog(module = "班组管理",
            opType = OperationType.UPDATE,
            objectType = "班组",
            detail = "修改了班组编号为#{teamCode}的班组",
            serviceClass = SysTeamService.class,
            queryMethod = "detailById",
            idField = "#teamEntity.id"
    )
    public Result update(@RequestBody @Valid SysTeamUpdateDTO dto, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        SysTeamEntity teamEntity = JacksonUtil.convertObject(dto, SysTeamEntity.class);
        teamEntity.setUpdateTime(new Date());
        sysTeamService.updateById(teamEntity);
        return Result.success(teamEntity);
    }

    /**
     * 根据Id删除班组
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "班组ID", required = true)
    })
    @Operation(summary = "根据Id删除班组", description = "根据Id删除班组")
    // @OperLog(module = "班组管理", type = OperationType.DELETE, desc = "删除了班组编号为#{teamCode}的班组")
    @OpLog(module = "班组管理",
            opType = OperationType.DELETE,
            objectType = "班组",
            detail = "删除了班组编号为#{teamCode}的班组",
            serviceClass = SysTeamService.class,
            queryMethod = "detailById",
            idField = "#id"
    )
    @DeleteMapping("/delete/{id}")
    public Result deleteById(@PathVariable Integer id) {
        SysTeamEntity one = sysTeamService.getById(id);
        if (sysTeamService.deleteById(id)) {
            return Result.success(one);
        }
        return Result.fail();
    }

    /**
     * 根据Id查询班组详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "班组ID", required = true)
    })
    @Operation(summary = "根据Id查询班组详情", description = "根据Id查询班组详情")
    @GetMapping("/detail/{id}")
    public Result<SysTeamEntity> detail(@PathVariable Integer id) {
        return Result.success(sysTeamService.detailById(id));
    }

    /**
     * 查询该班组对应的组员列表
     *
     * @param id 班组id
     */
    @Parameters({
            @Parameter(name = "id", description = "班组id", required = true)
    })
    @Operation(summary = "查询该班组对应的组员列表", description = "查询该班组对应的组员列表")
    @GetMapping("/members/{id}")
    public Result<List<SysUserEntity>> getMemberList(@PathVariable(value = "id") Integer id) {
        List<SysUserEntity> list = sysTeamService.getMemberList(id);
        return Result.success(list);
    }

    /**
     * 查询生产班组类型
     *
     * @return
     */
    @Operation(summary = "查询生产班组类型", description = "查询生产班组类型")
    @GetMapping("/type/list/production")
    public Result<List<CommonEnum>> productionTeamTypeList() {
        List<CommonEnum> list = new ArrayList<>();
        CommonEnum build = CommonEnum.builder().code(TeamTypeEnum.PRODUCTION.getCode()).name(TeamTypeEnum.PRODUCTION.getName()).build();
        list.add(build);
        return Result.success(list);
    }

    /**
     * 查询工单投产班组的成员详请
     *
     * @param dto
     */
    @Operation(summary = "查询工单投产班组的成员详请", description = "查询工单投产班组的成员详请")
    @PostMapping("/personnel/list")
    public Result<List<WorkOrderTeamEntity>> getPersonnelList(@RequestBody SysTeamPersonnelDTO dto) {
        List<WorkOrderTeamEntity> list = sysTeamService.getPersonnelList(dto.getTeamIds(), dto.getUserIds(),
                dto.getLeaderIds(), dto.getOrderNumber(), dto.getIsOperation());
        return Result.success(list);
    }

    /**
     * 查询工单投产班组默认的成员详请
     *
     * @param teamIds 班组ids
     */
    @Parameters({
            @Parameter(name = "teamIds", description = "班组ids", required = true)
    })
    @Operation(summary = "查询工单投产班组默认的成员详请", description = "查询工单投产班组默认的成员详请")
    @GetMapping("/default/personnel/list")
    public Result<List<WorkOrderTeamEntity>> getDefaultPersonnelList(@RequestParam String teamIds) {
        List<WorkOrderTeamEntity> list = sysTeamService.getDefaultPersonnelList(teamIds);
        return Result.success(list);
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            team.add：新增班组
            team.update：更新班组
            team.delete：删除班组""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增班组", description = "team.add"),
                    @Parameter(name = "更新班组", description = "team.update"),
                    @Parameter(name = "删除班组", description = "team.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<SysTeamEntity>> message() {
        return KafkaMessageResult.success();
    }

}
