package com.yelink.dfs.open.v2.defect;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.filter.search.impl.RecordWorkOrderUnqualifiedSearchHandler;
import com.yelink.dfs.filter.search.impl.RecordWorkOrderUnqualifiedSumSearchHandler;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedBatchDeleteDTO;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedBatchInsertDTO;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedQueryDTO;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedSumInsertDTO;
import com.yelink.dfs.open.v2.defect.dto.RecordWorkOrderUnqualifiedSumQueryDTO;
import com.yelink.dfs.open.v2.defect.vo.RecordWorkOrderUnqualifiedVO;
import com.yelink.dfs.service.defect.DefectDefineService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedService;
import com.yelink.dfs.service.order.RecordWorkOrderUnqualifiedSumService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSimpleVO;
import com.yelink.dfscommon.vo.dfs.RecordWorkOrderUnqualifiedSumV2VO;
import com.yelink.filter.domain.WebPageResult;
import com.yelink.oplog.annotation.OpLog;
import com.yelink.oplog.constant.OperationType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author idea
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "工作中心/V2/质检记录接口")
@RequestMapping("/v2/open/unqualified_record")
public class RecordWorkOrderUnqualifiedOpenV2Controller extends BaseController {

    private RecordWorkOrderUnqualifiedService recordWorkOrderUnqualifiedService;
    private RecordWorkOrderUnqualifiedSearchHandler recordWorkOrderUnqualifiedSearchHandler;
    private RecordWorkOrderUnqualifiedSumSearchHandler recordWorkOrderUnqualifiedSumSearchHandler;
    private RecordWorkOrderUnqualifiedSumService recordWorkOrderUnqualifiedSumService;

    @Operation(summary = "查询质检不良项记录列表（旧）", hidden = true)
    @PostMapping("/list")
    public Result<PageResult<RecordWorkOrderUnqualifiedVO>> page(@RequestBody RecordWorkOrderUnqualifiedQueryDTO dto) {
        Page<RecordWorkOrderUnqualifiedVO> result = recordWorkOrderUnqualifiedService.pageV2(dto);
        return Result.success(result);
    }

    @Operation(summary = "查询质检不良项记录列表")
    @PostMapping("/list/search")
    public com.yelink.filter.domain.Result<WebPageResult<RecordWorkOrderUnqualifiedSimpleVO>> list(@RequestBody RecordWorkOrderUnqualifiedQueryDTO dto) {
        WebPageResult<RecordWorkOrderUnqualifiedSimpleVO> result = recordWorkOrderUnqualifiedSearchHandler.webSearchRead(dto);
        return com.yelink.filter.domain.Result.success(result);
    }

    @Operation(summary = "查询质检总览记录列表")
    @PostMapping("/sum/list")
    public com.yelink.filter.domain.Result<WebPageResult<RecordWorkOrderUnqualifiedSumV2VO>> sumList(@RequestBody RecordWorkOrderUnqualifiedSumQueryDTO dto) {
        WebPageResult<RecordWorkOrderUnqualifiedSumV2VO> result = recordWorkOrderUnqualifiedSumSearchHandler.webSearchRead(dto);
        return com.yelink.filter.domain.Result.success(result);
    }

    /**
     * 删除质检记录
     */
    @Operation(summary = "删除质检记录", description = """
            返回状态码说明：
            DFS.DEFECT_RECORD.0001：质检记录不存在
            DFS.DEFECT_RECORD.0002：已处理数据不能删除
            """)
    @Parameter(name = "id", required = true, description = "质检记录id")
    @DeleteMapping("/delete/{id}")
    @OpLog(module = "质检记录",
            opType = OperationType.DELETE,
            objectType = "质检记录",
            detail = "删除了记录号为#{serialNumber}的质检记录",
            serviceClass = RecordWorkOrderUnqualifiedSumService.class,
            idField = "#id"
    )
    public Result delete(@PathVariable Integer id) {
        recordWorkOrderUnqualifiedSumService.deleteRecord(id);
        return Result.success();
    }

    /**
     * 批量删除质检记录
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "批量删除质检记录", description = """
            返回状态码说明：
            DFS.DEFECT_RECORD.0001：质检记录不存在
            DFS.DEFECT_RECORD.0002：已处理数据不能删除
            """)
    @DeleteMapping("/batch/delete")
    public Result batchDelete(@RequestBody @Valid RecordWorkOrderUnqualifiedBatchDeleteDTO dto) {
        for (Integer id : dto.getIds()) {
            recordWorkOrderUnqualifiedSumService.deleteRecord(id);
        }
        return Result.success();
    }

    /**
     * 添加质检记录
     *
     * @return
     */
    @Operation(summary = "添加质检记录", description = """
            返回状态码说明：
            DFS.WORK_ORDER.0006：工单不存在
            DFS.PRODUCTION_LINE.0002：制造单元不存在
            DFS.DEVICE.0002：设备不存在
            DFS.TEAM.0002：班组不存在
            """)
    @PostMapping("/add")
    public Result add(@RequestBody @Valid RecordWorkOrderUnqualifiedSumInsertDTO dto) {
        if (dto.getCreateDate() == null) {
            dto.setCreateDate(new Date());
        }
        if (StringUtils.isBlank(dto.getCreateBy())) {
            dto.setCreateBy(getUsername());
        }
        recordWorkOrderUnqualifiedSumService.add(dto);
        return Result.success();
    }

    /**
     * 批量添加质检记录
     *
     * @return
     */
    @Transactional(rollbackFor = Exception.class)
    @Operation(summary = "批量添加质检记录", description = """
            返回状态码说明：
            DFS.WORK_ORDER.0006：工单不存在
            DFS.PRODUCTION_LINE.0002：制造单元不存在
            DFS.DEVICE.0002：设备不存在
            DFS.TEAM.0002：班组不存在
            """)
    @PostMapping("/batch/add")
    public Result batchAdd(@RequestBody @Valid RecordWorkOrderUnqualifiedBatchInsertDTO batchInsertDTO) {
        Date date = new Date();
        String username = getUsername();
        for (RecordWorkOrderUnqualifiedSumInsertDTO dto : batchInsertDTO.getUnqualifiedSums()) {
            if (dto.getCreateDate() == null) {
                dto.setCreateDate(date);
            }
            if (StringUtils.isBlank(dto.getCreateBy())) {
                dto.setCreateBy(username);
            }
            recordWorkOrderUnqualifiedSumService.add(dto);
        }
        return Result.success();
    }

}
