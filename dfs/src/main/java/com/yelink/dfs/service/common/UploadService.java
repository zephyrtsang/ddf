package com.yelink.dfs.service.common;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.open.v1.common.dto.SaveUploadDTO;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

/**
 * 上传记录表
 *
 * @author zengzhengfu
 * @Date 2021-11-16 15:47
 */
public interface UploadService extends IService<UploadEntity> {


    /**
     * 标记上传文件用处
     *
     * @param url
     * @param object
     * @return
     */
    UploadEntity markUploadFile(String url, Object object);

    /**
     * url引用标记为否
     *
     * @param url
     * @return
     */
    UploadEntity markUnusedFile(String url);

    /**
     * 标记上传文件用处
     *
     * @param oldUrl
     * @param url
     * @param object(mybatis-plus entity)
     */
    void markUploadFile(String oldUrl, String url, Object object);

    /**
     * 清理上传文件
     */
    void clearUploadResource();


    /**
     * 上传指定code标识赞未引用的文件，如果不调用引用方法，超过一定时间会自动删除
     * 重复上传同一个uploadFileCodeEnum只会保存最后一份
     *
     * @param uploadFileCodeEnum
     * @param file
     * @return
     */
    UploadEntity uploadUnreferencedFile(UploadFileCodeEnum uploadFileCodeEnum, MultipartFile file);


    /**
     * 上传指定code标识赞并引用
     * 重复上传同一个uploadFileCodeEnum只会保存最后一份
     *
     * @param uploadFileCode
     * @param operationUsername
     * @param file
     * @return
     */
    UploadEntity uploadReferencedFile(String uploadFileCode, String operationUsername, MultipartFile file);


    /**
     * 上传指定code标识赞未引用的文件，如果不调用引用方法，超过一定时间会自动删除
     *
     * @param file
     * @return
     */
    UploadEntity uploadUnreferencedFile(MultipartFile file);


    /**
     * 引用上传过的文件，保证文件不被自动删除
     *
     * @param uploadFileCodeEnum
     * @return
     */
    boolean referencedFile(UploadFileCodeEnum uploadFileCodeEnum);


    /**
     * 引用上传过的文件，保证文件不被自动删除
     *
     * @param fileUrl
     * @return
     */
    boolean referencedFile(String fileUrl);

    /**
     * 批量开启文件引用，保证文件不被自动删除
     *
     * @param fileUrls
     * @return
     */
    boolean referencedFiles(List<String> fileUrls);


    /**
     * 删除文件
     * 删除引用标记，内部任务会在一定时间之后进行统一删除
     *
     * @param uploadFileCodeEnum
     * @return
     */
    boolean deleteFile(UploadFileCodeEnum uploadFileCodeEnum);


    /**
     * 删除文件
     * 删除引用标记，内部任务会在一定时间之后进行统一删除
     *
     * @param fileUrl
     * @return
     */
    boolean deleteFile(String fileUrl);
    /**
     * 删除文件
     * 删除引用标记，内部任务会在一定时间之后进行统一删除
     *
     * @param fileUrls
     * @return
     */
    boolean deleteFile(List<String> fileUrls);


    /**
     * 清理未被引用，但是上传超过半小时的文件
     */
    void clearUnreferencedResource();

    /**
     * 上传文件并引用文件，保证文件不被定时删除
     *
     * @param file
     * @param opUserName
     * @return
     */
    UploadEntity uploadReferencedFile(MultipartFile file, String opUserName);


    /**
     * 下载枚举类型唯一文件
     *
     * @param uploadFileCode
     * @return
     */
    byte[] download(String uploadFileCode);


    String uploadFilesByBytes(byte[] bytes, String username);

    String writeByBytes(String name, byte[] bytes);

    UploadEntity saveUpload(SaveUploadDTO dto);

    void logicalDeleteByUrl(String url);
}
