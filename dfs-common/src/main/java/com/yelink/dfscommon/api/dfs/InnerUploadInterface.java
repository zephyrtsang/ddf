package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * @author Chen
 * @description: 标记图片引用
 * @time 2022/03/10
 */
@FeignClient(value = "dfs", path = "/api")
public interface InnerUploadInterface {

    /**
     * 标记图片引用
     *
     * @param oldUrl
     * @param url
     * @param object
     */
    @Deprecated
    @RequestMapping("/inner/mark/upload")
    void markUploadFile(@RequestParam(value = "oldUrl", required = false) String oldUrl,
                        @RequestParam(value = "url", required = false) String url,
                        @RequestParam(value = "object", required = false) Object object);

    /**
     * 通过code获取上传的文件地址
     *
     * @param fileCode
     * @return
     */
    @Deprecated
    @RequestMapping("/inner/get/url")
    ResponseData getUrlByFileCode(@RequestParam(value = "fileCode") String fileCode);

    /**
     * 保存code对应文件的url
     *
     * @param url
     * @param fileCode
     * @return
     */
    @Deprecated
    @RequestMapping("/inner/save/url")
    ResponseData saveOrUpdateFileUrl(@RequestParam(value = "url") String url, @RequestParam(value = "fileCode") String fileCode);


    /**
     * 上传文件并引用文件，保证文件不被定时删除
     *
     * @param file
     * @param opUserName
     * @return
     */
    @PostMapping(value = "/inner/upload/referenced", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData uploadDefaultReferencedFile(MultipartFile file, @RequestParam(value = "opUserName", required = false) String opUserName);

    /**
     * 获取文件
     *
     * @param url
     * @return
     */
    @Deprecated
    @RequestMapping("/inner/file/stream")
    ResponseData getFileStream(@RequestParam(value = "url") String url);

    /**
     * 下载文件
     *
     * @return
     */
    @Deprecated
    @RequestMapping("/inner/file/download")
    ResponseData downloadFileOld(@RequestParam(value = "url") String url);

    /**
     * 上传文件:文件默认标记为生效
     *
     * @param username
     * @return
     */
    @Deprecated
    @RequestMapping("/inner/file/upload")
    ResponseData uploadFileByBytes(@RequestBody byte[] bytes, @RequestParam(value = "url") String username);


    /**
     * 删除文件
     * 
     * @param fileUrl
     * @return
     */
    @RequestMapping(value = "/inner/file/remove")
    ResponseData removeFileByUrl(@RequestParam(value = "fileUrl") String fileUrl);
    
    /**
     * 删除文件
     * 
     * @param fileUrls
     * @return
     */
    @RequestMapping(value = "/inner/file/reference/list")
    ResponseData referencedFiles(@RequestBody List<String> fileUrls);


    /**
     * 根据枚举下载文件
     * @param uploadFileCode
     * @return
     */
    @RequestMapping(value = "/inner/file/download/code")
    ResponseData downloadFile(@RequestParam(value = "uploadFileCode",required = false) String uploadFileCode);

    /**
     * 上传自定义模板，并引用
     * @param file
     * @param uploadFileCode
     * @param operationUsername
     * @return
     */
    @PostMapping(value = "/inner/upload/default/file",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    ResponseData uploadReferencedFile(MultipartFile file,
                                      @RequestParam(value = "fileCode",required = false) String uploadFileCode,
                                      @RequestParam(value = "userName",required = false)String operationUsername);

    /**
     * 通过地址获取文件
     * @param fileUrl
     * @return
     */
    @RequestMapping(value = "/inner/get/file/stream")
    ResponseData getFileInputStream(@RequestParam(value = "fileUrl",required = false) String fileUrl);

    /**
     * 上传文件:文件默认标记为生效
     *
     * @param username
     * @return
     */
    @RequestMapping("/inner/upload/file/by/bytes")
    ResponseData uploadFilesByBytes(@RequestBody byte[] bytes, @RequestParam(value = "url") String username);

    /**
     * 写文件
     * @param name 文件名
     * @param bytes 文件
     * @return 文件地址
     */
    @RequestMapping("/inner/write/file/by/bytes")
     ResponseData writeByBytes( @RequestParam String name,@RequestBody byte[] bytes);
}
