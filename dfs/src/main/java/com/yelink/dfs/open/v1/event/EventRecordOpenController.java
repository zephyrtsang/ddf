package com.yelink.dfs.open.v1.event;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.event.dto.EventPageDTO;
import com.yelink.dfs.entity.event.dto.PadTempDTO;
import com.yelink.dfs.service.event.EventRecordService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author huangxiaocheng
 * @Date 2022/01/07 19:29
 */
@Tag(name = "任务中心/V1/事件记录接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v1/open/record/event")
public class EventRecordOpenController extends BaseController {

    private EventRecordService eventRecordService;


    @Operation(summary = "获取事件记录列表", description = "获取事件记录列表")
    @GetMapping("/list")
    public ResponseData listEvent(EventPageDTO dto) {
        return success(eventRecordService.listEvent(dto));
    }

    /**
     * 获取事件详情
     *
     * @param id
     * @return
     */
    @Parameters({
            @Parameter(name = "id", description = "")
    })
    @Operation(summary = "获取事件详情", description = "获取事件详情")
    @GetMapping("/detail/{id}")
    public ResponseData getDetail(@PathVariable(value = "id") Integer id) {
        return success(eventRecordService.showEventDetail(id));
    }



    /**
     * 在移动端上添加事件记录
     *
     * @param dto
     * @return
     */
    @Operation(summary = "在移动端上添加事件记录", description = "在移动端上添加事件记录")
    @PostMapping("/pad/add")
    public ResponseData addEventRecordAtPad(@RequestBody PadTempDTO dto) {
        String userName = dto.getUserName();
        dto.setUserName(StringUtils.isBlank(userName) ? getUsername() : userName);
        eventRecordService.addEventRecordAtPad(dto);
        return success();
    }
}
