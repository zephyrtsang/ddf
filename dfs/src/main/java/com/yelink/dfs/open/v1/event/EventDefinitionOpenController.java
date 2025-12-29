package com.yelink.dfs.open.v1.event;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.event.EventDefinitionEntity;
import com.yelink.dfs.open.v1.event.dto.EventDefinitionOpenSelectDTO;
import com.yelink.dfs.service.event.EventDefinitionService;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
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


/**
 * @author huangxiaocehng
 * @Date 2021/11/2 19:28
 */
@Tag(name = "任务中心/V1/事件定义接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/definition/event")
public class EventDefinitionOpenController extends BaseController {
    private EventDefinitionService eventDefinitionService;


    /**
     * 查询事件定义列表
     *
     * @param pageSize
     * @param currentPage
     * @param eventClassifyName
     * @return
     */
    @Parameters({
            @Parameter(name = "pageSize", description = ""),
            @Parameter(name = "currentPage", description = ""),
            @Parameter(name = "eventClassifyName", description = ""),
            @Parameter(name = "eventDefinitionName", description = "")
    })
    @Operation(summary = "查询事件定义列表", description = "查询事件定义列表")
    @GetMapping("/list")
    public ResponseData list(@RequestParam(value = "pageSize", required = false) Integer pageSize,
                             @RequestParam(value = "currentPage", required = false) Integer currentPage,
                             @RequestParam(value = "eventClassifyName", required = false) String eventClassifyName,
                             @RequestParam(value = "eventDefinitionName", required = false) String eventDefinitionName) {
        return success(eventDefinitionService.listByPage(pageSize, currentPage, eventClassifyName,eventDefinitionName));
    }

    /**
     * 查询事件定义分页列表
     *
     * @return
     */
    @Operation(summary = "查询事件定义分页列表", description = "查询事件定义分页列表")
    @PostMapping("/page")
    public ResponseData page(@RequestBody EventDefinitionOpenSelectDTO dto) {
        return success(eventDefinitionService.listByPage(dto.getSize(), dto.getCurrent(), dto.getEventClassifyName(), dto.getEventDefinitionName()));
    }

    /**
     * 新增事件定义
     *
     * @param entity
     * @return
     */
    @Operation(summary = "新增事件定义", description = "新增事件定义")
    @PostMapping("/add")
    public ResponseData addEventDefinition(@RequestBody EventDefinitionEntity entity) {
        entity.setCreateBy(getUsername());
        entity.setCreateTime(new Date());
        if (entity.getEventClassifyId() == null) {
            throw new ResponseException(RespCodeEnum.EVENT_CLASSIFY_ID_IS_NULL);
        }
        eventDefinitionService.saveEventDefinition(entity);
        return success();
    }


    /**
     * 修改事件定义
     *
     * @param entity
     * @return
     */
    @Operation(summary = "修改事件定义", description = "修改事件定义")
    @PutMapping("/update")
    public ResponseData update(@RequestBody EventDefinitionEntity entity) {
        String username = getUsername();
        entity.setUpdateBy(username);
        entity.setUpdateTime(new Date());
        if (entity.getEventClassifyId() == null) {
            throw new ResponseException(RespCodeEnum.EVENT_CLASSIFY_ID_IS_NULL);
        }
        eventDefinitionService.updateEventDefinition(entity);
        return success(entity);
    }


    /**
     * 删除事件定义
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "")
    })
    @Operation(summary = "删除事件定义", description = "删除事件定义")
    @DeleteMapping("/del/{id}")
    public ResponseData del(@PathVariable(value = "id") Integer id) {
        return success(eventDefinitionService.removeById(id));
    }

}
