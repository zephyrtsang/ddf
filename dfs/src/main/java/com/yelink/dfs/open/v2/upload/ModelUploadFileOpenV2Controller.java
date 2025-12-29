package com.yelink.dfs.open.v2.upload;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;


/**
 * @Description: 上传模块文件记录接口接口V2
 * @Author: lx
 * @Date: 2025/11/24
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/v2/open/model/upload/file")
@Tag(name = "报表管理/V2/上传模块文件记录接口")
public class ModelUploadFileOpenV2Controller extends BaseController {

    private final ModelUploadFileService modelUploadFileService;

    /**
     * 上传单据模板
     */
    @Operation(summary = "上传单据模板", description = "上传单据模板")
    @PostMapping("/upload/file")
    public ResponseData uploadFile(MultipartFile file, @RequestParam Integer code, @RequestParam String username) {
        return ResponseData.success(modelUploadFileService.uploadFile(file, code, username));
    }

    /**
     * 删除上传的单据模板
     */
    @Operation(summary = "删除上传的单据模板", description = "删除上传的单据模板")
    @DeleteMapping("/delete")
    public ResponseData deleteTemplate(@RequestParam Integer id) {
        modelUploadFileService.removeFileById(id);
        return ResponseData.success();
    }

}
