package com.yelink.dfs.open.v1.common;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;

/**
 * @author xiong
 * 导入数据记录
 * @Date 2022/3/16 20:42
 */
@Slf4j
@RestController
@AllArgsConstructor
@Tag(name = "配置中心/V1/导入数据记录接口")
@RequestMapping("/v1/open/import/data/records")
public class ImportDataRecordOpenController extends BaseController {

    private ImportDataRecordService importDataRecordService;

    /**
     * 添加导入数据记录
     *
     * @return
     */
    @Operation(summary = "添加导入数据记录", description = "添加导入数据记录")
    @PostMapping("/add")
    public Result add(@RequestBody ImportDataRecordEntity entity) {
        entity.setCreateTime(new Date());
        entity.setUpdateTime(new Date());
        importDataRecordService.save(entity);
        return Result.success(entity.getId());
    }

}
