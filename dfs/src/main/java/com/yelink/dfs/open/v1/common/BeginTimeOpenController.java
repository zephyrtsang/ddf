package com.yelink.dfs.open.v1.common;

import com.yelink.dfs.common.BaseController;
import com.yelink.oplog.constant.OperationType;
import com.yelink.dfs.service.common.DictService;
// import com.yelink.dfscommon.annotation.OperLog;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Optional;
/**
 * 首班时间配置 - 对外开放接口
 * @author liangyurong
 * @date 2022-09-16
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/begintime")
@Tag(name = "配置中心/V1/首班时间配置")
public class BeginTimeOpenController extends BaseController{

    @Autowired
    private DictService dictService;

    @Operation(summary = "查询首班开始时间")
    @GetMapping("/get/begin/time")
    public Result<DictEntity> getBeginTimeEntity() {
        DictEntity entity = dictService.getBeginTimeEntity();
        return Result.success(entity);
    }

    @Operation(summary = "修改首班开始时间")
    @PutMapping("/update")
    // @OperLog(module = "首班开始时间", type = OperationType.UPDATE, desc = "修改首班开始时间")
    @OpLog(module = "首班开始时间",
            opType = OperationType.UPDATE,
            objectType = "首班开始时间",
            detail = "修改首班开始时间")
    public Result update(@RequestBody DictEntity entity) {
        Optional.ofNullable(entity.getId()).orElseThrow(() -> new ParamException("对象Id不能为空"));
        entity.setUpdateBy(getUsername());
        entity.setUpdateTime(new Date());
        boolean update = dictService.updateById(entity);
        if (update) {
            return Result.success();
        } else {
            return Result.fail(RespCodeEnum.OPERATION_FAILED);
        }
    }

}

