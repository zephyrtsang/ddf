package com.yelink.dfs.inner;

import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfscommon.api.dfs.InnerUploadInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author huangxiaocheng
 * @description: dict接口
 * @time 2021/7/9 12:01
 */
@Slf4j
@RequiredArgsConstructor
@RestController
public class InnerUploadController implements InnerUploadInterface {

    private final UploadService uploadService;
    private final FastDfsClientService fastDfsClientService;

    /**
     * 标记图片引用
     *
     * @param oldUrl
     * @param url
     * @param object
     */
    @Override
    public void markUploadFile(String oldUrl, String url, Object object) {
        uploadService.markUploadFile(oldUrl, url, object);
    }

    @Override
    public ResponseData getUrlByFileCode(String fileCode) {
        String url = fastDfsClientService.getUrlByFileCode(fileCode);
        return ResponseData.success((Object) url);
    }

    @Override
    public ResponseData saveOrUpdateFileUrl(String url, String fileCode) {
        UploadEntity old = uploadService.lambdaQuery()
                .eq(UploadEntity::getImageCode, fileCode)
                .one();
        if (old != null) {
            // 直接更新
            old.setUrl(url);
            uploadService.lambdaUpdate()
                    .eq(UploadEntity::getId, old.getId())
                    .eq(UploadEntity::getImageCode, fileCode)
                    .update(UploadEntity.builder().url(url).build());
        } else {
            UploadEntity build = UploadEntity.builder()
                    .imageCode(fileCode)
                    .url(url)
                    .build();
            uploadService.save(build);
        }
        return ResponseData.success();
    }


    @Override
    public ResponseData getFileStream(String url) {
        return ResponseData.success(fastDfsClientService.getFileStream(url));
    }

    /**
     * 通过文件路径获取文件
     *
     * @param file
     * @return
     */
    @Override
    public ResponseData getFileInputStream(String file) {
        return ResponseData.success(fastDfsClientService.getFileStream(file));
    }

    @Override
    public ResponseData uploadFilesByBytes(byte[] bytes, String username) {
        return ResponseData.success((Object) uploadService.uploadFilesByBytes(bytes, username));
    }

    @Override
    public ResponseData writeByBytes(String name, byte[] bytes){
            return ResponseData.success((Object) uploadService.writeByBytes(name, bytes));
    }

    @Override
    public ResponseData downloadFileOld(String url) {
        return ResponseData.success(fastDfsClientService.downloadFile(url));
    }

    @Override
    public ResponseData uploadFileByBytes(byte[] bytes, String username) {
        return ResponseData.success(fastDfsClientService.uploadFileByBytes(bytes, username));
    }

    /**
     * 删除文件
     *
     * @param fileUrl
     * @return
     */
    @Override
    public ResponseData removeFileByUrl(String fileUrl) {
        return ResponseData.success(uploadService.deleteFile(fileUrl));
    }

    /**
     * 批量开启文件引用，保证文件不被自动删除
     *
     * @param fileUrls
     * @return
     */
    @Override
    public ResponseData referencedFiles(List<String> fileUrls) {
        return ResponseData.success(uploadService.referencedFiles(fileUrls));
    }


    /**
     * 上传自定义模板
     *
     * @param file
     * @return
     */
    @Override
    public ResponseData uploadReferencedFile(MultipartFile file, String uploadFileCode, String operationUsername) {
        return ResponseData.success(uploadService.uploadReferencedFile(uploadFileCode, operationUsername, file));
    }

    /**
     * 上传并引用文件，不被定时任务删除
     *
     * @param file
     * @return
     */
    @Override
    public ResponseData uploadDefaultReferencedFile(MultipartFile file, String operationUsername) {
        return ResponseData.success(uploadService.uploadReferencedFile(file, operationUsername));
    }

    @Override
    public ResponseData downloadFile(String uploadFileCode) {
        return ResponseData.success(uploadService.download(uploadFileCode));
    }


}
