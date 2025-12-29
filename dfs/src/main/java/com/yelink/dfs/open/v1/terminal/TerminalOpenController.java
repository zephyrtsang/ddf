package com.yelink.dfs.open.v1.terminal;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.terminal.SysPadEntity;
import com.yelink.dfs.entity.terminal.vo.PadPermissionVO;
import com.yelink.dfs.open.v1.terminal.dto.SysPadInsertDTO;
import com.yelink.dfs.open.v1.terminal.dto.SysPadUpdateDTO;
import com.yelink.dfs.service.terminal.SysPadService;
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
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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

/**
 * 终端设备 - 对外开放接口
 *
 * @author liangyurong
 * @date 2022-09-20
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/terminal")
@Tag(name = "设备设施中心/V1/终端设备接口")
public class TerminalOpenController extends BaseController {

    @Autowired
    private SysPadService sysPadService;

    @GetMapping("/list")
    @Operation(summary = "查询Pad权限列表", description = "查询Pad权限列表")
    @Parameters({
            @Parameter(name = "name", description = "Pad 名称"),
            @Parameter(name = "mac", description = "Pad Mac地址"),
            @Parameter(name = "current", description = "当前页"),
            @Parameter(name = "size", description = "每页显示条数")
    })
    public Result<PageResult<PadPermissionVO>> list(@RequestParam(value = "name", required = false) String name,
                                                    @RequestParam(value = "mac", required = false) String mac,
                                                    @RequestParam(value = "current", required = false) Integer current,
                                                    @RequestParam(value = "size", required = false) Integer size) {
        current = current == null ? 1 : current;
        size = size == null ? 100 : size > 100 ? 100 : size;
        Page<PadPermissionVO> list = sysPadService.list(current, size, name, mac, getUsername());
        return Result.success(list);
    }


    @GetMapping("/detail/{id}")
    @Operation(summary = "通过ID查询Pad", description = "返回状态码说明: \n" +
            "3109: Pad不存在")
    @Parameters({
            @Parameter(name = "id", description = "Pad ID")
    })
    public Result<SysPadEntity> selectById(@PathVariable Integer id) {
        if (sysPadService.padIdIsExist(id)) {
            throw new ResponseException(RespCodeEnum.PAD_NOT_EXIST);
        } else {
            SysPadEntity entity = sysPadService.selectById(id);
            return Result.success(entity);
        }
    }

    /**
     * 根据终端设备mac获取设备详情
     *
     * @param mac
     * @return
     */
    @Parameter(name = "mac", required = true, description = "终端设备mac")
    @Operation(summary = "根据终端设备mac获取设备详情")
    @GetMapping("/detail/by/mac")
    public Result getByMac(@RequestParam(value = "mac") String mac) {
        SysPadEntity entity = sysPadService.getByMac(mac);
        return Result.success(entity);
    }


    @PostMapping("/insert")
    @Operation(summary = "新增终端设备", description = "新增终端设备")
    public Result<SysPadEntity> addTerminal(@RequestBody @Valid SysPadInsertDTO sysPadInsertDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ParamException(bindingResult);
        }
        return Result.success(sysPadService.addTerminal(JacksonUtil.convertObject(sysPadInsertDTO, SysPadEntity.class)));
    }


    @PutMapping("/update/detail")
    @Operation(summary = "终端设备详情编辑", description = "返回状态码说明: \n" +
            "3109: Pad不存在")
    public Result<SysPadEntity> updateDetail(@RequestBody SysPadUpdateDTO sysPadUpdateDTO) {
        if (sysPadService.padIdIsExist(sysPadUpdateDTO.getId())) {
            throw new ResponseException(RespCodeEnum.PAD_NOT_EXIST);
        } else {
            return Result.success(sysPadService.updateDetailById(JacksonUtil.convertObject(sysPadUpdateDTO, SysPadEntity.class), null));
        }
    }


    @DeleteMapping("/delete/{id}")
    @Operation(summary = "通过Id删除Pad", description = "返回状态码说明: \n" +
            "3109: Pad不存在")
    @Parameter(name = "id", description = "Pad ID", required = true)
    public Result deleteById(@PathVariable Integer id) {
        if (sysPadService.padIdIsExist(id)) {
            throw new ResponseException(RespCodeEnum.PAD_NOT_EXIST);
        } else {
            return Result.success(sysPadService.deleteByPadId(id, null));
        }
    }

    /**
     * kafka消息说明（返回参数说明，非接口）
     *
     * @return
     */
    @Operation(summary = "kafka消息说明（返回参数说明，非接口）", description = """
            topic:event_main_data
            kafka消息method参数说明：
            terminalEquipment.add：新增终端设备
            terminalEquipment.update：修改终端设备
            terminalEquipment.delete：删除终端设备
            """,
            parameters = {
                    @Parameter(name = "topic", description = "event_main_data"),
                    @Parameter(name = "新增终端设备", description = "terminalEquipment.add"),
                    @Parameter(name = "修改终端设备", description = "terminalEquipment.update"),
                    @Parameter(name = "删除终端设备", description = "terminalEquipment.delete")
            })
    @GetMapping("/kafka/message")
    public KafkaMessageResult<NewMessageEntity<SysPadEntity>> message() {
        return KafkaMessageResult.success();
    }


}
