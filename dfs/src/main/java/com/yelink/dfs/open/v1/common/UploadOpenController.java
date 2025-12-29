package com.yelink.dfs.open.v1.common;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.open.v1.common.dto.AppendixInsertDTO;
import com.yelink.dfs.open.v1.common.dto.FileMarkDTO;
import com.yelink.dfs.open.v1.common.dto.RelatedAppendixDTO;
import com.yelink.dfs.open.v1.common.dto.SaveUploadDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.FdfsClientWrapper;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.pojo.Result;
import com.yelink.dfscommon.utils.JacksonUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Parameters;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;


/**
 * @description: 上传接口
 * @author: zengfu
 * @create: 2020-06-11 11:36
 **/
@Tag(name = "配置中心/V1/文件上传接口")
@Slf4j
@RestController()
@AllArgsConstructor
@RequestMapping("/v1/open/resource")
public class UploadOpenController extends BaseController {

    private FastDfsClientService fastDfsClientService;
    private AppendixService appendixService;
    private UploadService uploadService;
    private FdfsClientWrapper fdfsClientWrapper;

    /**
     * 上传文件
     *
     * @param file
     * @return
     * @throws Exception
     */
    @Parameters({
            @Parameter(name = "file", description = "上传文件"),
            @Parameter(name = "username", description = "用户账号"),
    })
    @Operation(summary = "上传文件", description = "上传文件接口，需要配合标记接口使用，未标记的文件链接会定时清理")
    @PostMapping("/add")
    public Result<UploadEntity> upload(MultipartFile file,
                                       @RequestParam(value = "fileCode", required = false) String uploadFileCode,
                                       @RequestParam(value = "username", required = false) String username) {
        if (StringUtils.isBlank(username)) {
            username = getUsername();
        }
        return Result.success(fastDfsClientService.uploadFile(file, username, uploadFileCode));
    }

    /**
     * 标记文件被引用
     *
     * @param dto
     * @return
     */
    @PostMapping("/mark/used")
    @Operation(summary = "标记文件被引用", description = "标记文件被引用，不会被定时清理")
    public Result markUsed(@RequestBody FileMarkDTO dto) {
        UploadEntity uploadEntity = uploadService.markUploadFile(dto.getUrl(), null);
        if (uploadEntity != null && uploadEntity.getIsUsed()) {
            return Result.success();
        }
        return Result.fail();
    }

    /**
     * 标记文件未被引用
     *
     * @param dto
     * @return
     */
    @PostMapping("/mark/unused")
    @Operation(summary = "标记文件未被引用", description = "标记文件未被引用，定时清理")
    public Result markUnUsed(@RequestBody FileMarkDTO dto) {
        UploadEntity uploadEntity = uploadService.markUnusedFile(dto.getUrl());
        if (uploadEntity != null && !uploadEntity.getIsUsed()) {
            return Result.success();
        }
        return Result.fail();
    }

    /**
     * 根据文件编码下载文件
     *
     * @param fileCode 文件编码
     * @return
     */
    @Parameters({
            @Parameter(name = "fileCode", description = "文件编码")
    })
    @Operation(summary = "根据文件编码下载文件", description = "根据文件编码下载文件")
    @GetMapping("/download")
    public Result downloadFile(@RequestParam(value = "fileCode") String fileCode) {
        return Result.success(uploadService.download(fileCode));
    }

    /**
     * 通过地址获取文件
     *
     * @param fileUrl 地址
     * @return
     */
    @Parameters({
            @Parameter(name = "fileUrl", description = "文件地址")
    })
    @Operation(summary = "通过地址获取文件", description = "通过地址获取文件")
    @GetMapping("/get")
    public Result getFileInputStreamByFileUrl(@RequestParam(value = "fileUrl") String fileUrl) {
        return Result.success(fastDfsClientService.getFileStream(fileUrl));
    }

    /**
     * 根据文件路径删除文件
     *
     * @param fileUrl
     * @return
     */
    @Parameters({
            @Parameter(name = "fileUrl", description = "文件路径")
    })
    @Operation(summary = "根据文件路径删除文件", description = "根据文件路径删除文件")
    @DeleteMapping("/delete")
    public Result delete(@RequestParam(value = "fileUrl") String fileUrl) {
        boolean result = fastDfsClientService.deleteFile(fileUrl);
        return result ? Result.success() : Result.fail();
    }

    /**
     * 保存附件信息
     *
     * @return
     */
    @Operation(summary = "保存附件信息")
    @PostMapping("/add/info")
    public Result<List<Integer>> addAppendix(@RequestBody List<AppendixInsertDTO> list) {
        List<AppendixEntity> appendixEntities = JacksonUtil.convertArray(list, AppendixEntity.class);
        appendixService.addAppendix(appendixEntities, getUsername());
        List<Integer> ids = appendixEntities.stream().map(AppendixEntity::getId).collect(Collectors.toList());
        return Result.success(ids);
    }

    /**
     * 删除关联的附件信息
     *
     * @return
     */
    @Operation(summary = "删除关联的附件信息")
    @DeleteMapping("/related/info/delete")
    public Result deleteAppendix(@RequestBody RelatedAppendixDTO appendixDTO) {
        appendixService.removeByRelateId(appendixDTO.getRelateId(), appendixDTO.getType());
        return Result.success();
    }

    /**
     * 批量删除关联的附件信息
     *
     * @return
     */
    @Operation(summary = "删除关联的附件信息")
    @DeleteMapping("/related/info/delete/batch")
    public Result deleteBatch(@RequestBody RelatedAppendixDTO appendixDTO) {
        appendixService.lambdaUpdate().in(AppendixEntity::getRelateId, appendixDTO.getRelateIds())
                .eq(AppendixEntity::getType, appendixDTO.getType())
                .remove();
        return Result.success();
    }

    /**
     * 获取关联的附件信息
     *
     * @return
     */
    @Operation(summary = "获取关联的附件信息")
    @PostMapping("/related/info/list")
    public Result getRelatedAppendix(@RequestBody RelatedAppendixDTO appendixDTO) {
        List<AppendixEntity> files = appendixService.getFilesById(appendixDTO.getType(), appendixDTO.getRelateId(),appendixDTO.getRelateIds());
        return Result.success(files);
    }

    /**
     * 文件上传得到路径
     *
     * @param file
     * @param fileExtName 文件扩展名   比如xlsx
     * @return
     * @throws IOException
     */
    @Operation(summary = "文件上传得到路径")
    @PostMapping("/upload/file")
    public Result uploadFile(@RequestPart MultipartFile file, @RequestParam String fileExtName) throws IOException {
        String storePath = fdfsClientWrapper.uploadFile(file.getInputStream(), fileExtName);
        return Result.success(storePath, String.class);
    }

    @PostMapping("/download")
    public void download(String filePath, HttpServletResponse res) throws IOException {
        byte[] bytes = fdfsClientWrapper.download(filePath);
        res.setCharacterEncoding("utf-8");
        // 设置强制下载不打开
        try (ServletOutputStream stream = res.getOutputStream()){
            stream.write(bytes);
            stream.flush();
        }
    }

    @PostMapping("/remove")
    public void remove(String filePath) {
        fdfsClientWrapper.delete(filePath);
    }

    @Operation(summary = "保存上传记录")
    @PostMapping("/save/upload")
    public Result saveUpload(@RequestBody SaveUploadDTO saveUploadDTO) {
        return Result.success(uploadService.saveUpload(saveUploadDTO));
    }

    @Operation(summary = "根据url逻辑删除数据")
    @PostMapping("/logical/delete/by/url")
    public Result logicalDeleteByUrl(@RequestParam(value = "url") String url) {
        uploadService.logicalDeleteByUrl(url);
        return Result.success();
    }

}
