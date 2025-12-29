package com.yelink.dfs.open.v1.user;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.open.v1.user.dto.SysPostInsertDTO;
import com.yelink.dfs.service.user.SysPostService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.entity.dfs.SysPostEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.pojo.message.KafkaMessageResult;
import com.yelink.dfscommon.pojo.message.NewMessageEntity;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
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

import java.util.Date;
import java.util.List;


/**
 * @description: 岗位信息
 * @author: zhenghengqiu
 * @time: 2022/5/31 16:37
 */
@Tag(name = "工作中心/V1/岗位信息接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/posts")
public class SysPostOpenController extends BaseController {

    private SysPostService sysPostService;

    /**
     * 岗位列表分页
     *
     * @return
     */
    @Parameters({
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "size", description = "每页显示条数"),
            @Parameter(name = "status", description = "岗位状态")
    })
    @Operation(summary = "岗位列表分页", description = "岗位列表分页")
    @GetMapping("/list")
    public Result<PageResult<SysPostEntity>> list(@RequestParam(value = "current", defaultValue = "1") Integer current,
                                                  @RequestParam(value = "size", defaultValue = "100") Integer size,
                                                  @RequestParam(value = "status", required = false) String status) {
        Page<SysPostEntity> list = sysPostService.list(current, size, status);
        return Result.success(list);
    }

    /**
     * 根据岗位id查询岗位详细信息
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "岗位id")
    })
    @Operation(summary = "根据岗位id查询岗位详细信息", description = "根据岗位id查询岗位详细信息")
    @GetMapping("/select/{id}")
    public Result<SysPostEntity> selectById(@PathVariable Integer id) {
        SysPostEntity sysPostEntity = sysPostService.getById(id);
        return Result.success(sysPostEntity);
    }

    /**
     * 添加岗位
     *
     * @param sysPostInsertDTO
     * @param bindingResult
     * @return
     */
    @Operation(summary = "添加岗位", description = "添加岗位")
    @PostMapping("/insert")
    // @OperLog(module = "岗位管理", type = OperationType.ADD, desc = "新增了岗位编号为#{postCode}的岗位")
    @OpLog(module = "岗位管理",
            opType = OperationType.ADD,
            objectType = "岗位",
            detail = "新增了岗位编号为#{postCode}的岗位",
            serviceClass = SysPostService.class,
            idField = "#sysPostEntity.id"
    )
    public Result add(@RequestBody SysPostInsertDTO sysPostInsertDTO, BindingResult bindingResult) {
        SysPostEntity sysPostEntity = JacksonUtil.convertObject(sysPostInsertDTO, SysPostEntity.class);

        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        sysPostEntity.setCreateBy(getUsername());
        sysPostEntity.setCreateTime(new Date());
        sysPostEntity.setUpdateBy(getUsername());
        sysPostEntity.setUpdateTime(new Date());
        sysPostService.saveEntity(sysPostEntity);
        return Result.success();
    }

    /**
     * 修改信息
     *
     * @param sysPostEntity
     * @return
     */
    @Operation(summary = "修改信息", description = "修改信息")
    @PutMapping("/update")
    // @OperLog(module = "岗位管理", type = OperationType.UPDATE, desc = "修改了岗位编号为#{postCode}的岗位")
    @OpLog(module = "岗位管理",
            opType = OperationType.UPDATE,
            objectType = "岗位",
            detail = "修改了岗位编号为#{postCode}的岗位",
            serviceClass = SysPostService.class,
            idField = "#sysPostEntity.id"
    )
    public Result update(@RequestBody SysPostEntity sysPostEntity) {
        sysPostEntity.setUpdateTime(new Date());
        sysPostEntity.setUpdateBy(getUsername());
        sysPostService.updateEntity(sysPostEntity);
        return Result.success();
    }

    /**
     * 通过Id删除岗位
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "岗位id")
    })
    @Operation(summary = "通过Id删除岗位", description = "通过Id删除岗位")
    @DeleteMapping("/delete/{id}")
    // @OperLog(module = "岗位管理", type = OperationType.DELETE, desc = "删除了岗位编号为#{postCode}的岗位")
    @OpLog(module = "岗位管理",
            opType = OperationType.DELETE,
            objectType = "岗位",
            detail = "删除了岗位编号为#{postCode}的岗位",
            serviceClass = SysPostService.class,
            idField = "#id"
    )
    public Result deleteById(@PathVariable Integer id) {
        sysPostService.deleteById(id);
        return Result.success();
    }

    /**
     * 获取该岗位已存在的其他等级
     *
     * @param postName
     * @return
     */
    @Parameters({
            @Parameter(name = "postName", description = "岗位名称"),
            @Parameter(name = "id", description = "岗位id")
    })
    @Operation(summary = "获取该岗位已存在的其他等级", description = "获取该岗位已存在的其他等级")
    @GetMapping("/other/levels")
    public Result<List<SysPostEntity>> getOtherLevels(@RequestParam(value = "postName") String postName,
                                                      @RequestParam(value = "id") Integer id) {
        List<SysPostEntity> list = sysPostService.getOtherLevels(postName, id);
        return Result.success(list);
    }

    /**
     * 岗位添加组员
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "岗位id"),
            @Parameter(name = "userIds", description = "用户id（多个用逗号拼接）")
    })
    @Operation(summary = "岗位添加组员", description = "岗位添加组员")
    @PostMapping("/bind/{id}")
    public Result bind(@PathVariable("id") Integer id, String userIds) {
        sysPostService.bind(id, userIds);
        return Result.success();
    }

    /**
     * 获取该岗位对应的用户列表
     *
     * @param id 岗位id
     */
    @Parameters({
            @Parameter(name = "id", description = "岗位id")
    })
    @Operation(summary = "获取该岗位对应的用户列表", description = "获取该岗位对应的用户列表")
    @GetMapping("/members/{id}")
    public Result<List<SysUserEntity>> getMemberList(@PathVariable(value = "id") Integer id) {
        List<SysUserEntity> list = sysPostService.getMemberList(id);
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
            post.add：新增岗位
            post.update：更新岗位
            post.delete：删除岗位""",
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增岗位", description = "post.add"),
                    @Parameter(name = "更新岗位", description = "post.update"),
                    @Parameter(name = "删除岗位", description = "post.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<SysPostEntity>> message() {
        return KafkaMessageResult.success();
    }

}
