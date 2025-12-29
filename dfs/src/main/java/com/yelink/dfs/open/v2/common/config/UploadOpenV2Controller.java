package com.yelink.dfs.open.v2.common.config;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.open.v2.common.config.vo.UploadVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author idea
 */
@Tag(name = "配置中心/V2/文件上传接口")
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/resource")
public class UploadOpenV2Controller extends BaseController {

    private FastDfsClientService fastDfsClientService;

    @Parameters({
            @Parameter(name = "file", description = "上传文件", required = true),
            @Parameter(name = "fileCode", description = "获取改数据的key，便于前端自定义"),
    })
    @Operation(summary = "上传文件", description = "上传文件接口，需要配合标记接口使用，未标记的文件链接会定时清理")
    @PostMapping("/add")
    public Result<UploadVO> upload(MultipartFile file, @RequestParam(value = "fileCode", required = false) String uploadFileCode) {
        UploadEntity uploadFile = fastDfsClientService.uploadFile(file, getUsername(), uploadFileCode);
        return Result.success(JacksonUtil.convertObject(uploadFile, UploadVO.class));
    }

}
