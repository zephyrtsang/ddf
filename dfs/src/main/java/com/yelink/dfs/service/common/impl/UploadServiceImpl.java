package com.yelink.dfs.service.common.impl;

import com.asyncexcel.springboot.context.service.MockMultipartFile;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.mapper.common.UploadMapper;
import com.yelink.dfs.open.v1.common.dto.SaveUploadDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.FdfsClientWrapper;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.ParamException;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.utils.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;

/**
 * 上传实现类
 *
 * @author zengzhengfu
 * @Date 2021-011-16 17:23
 */
@Service
@RequiredArgsConstructor
public class UploadServiceImpl extends ServiceImpl<UploadMapper, UploadEntity> implements UploadService {


    private final FastDfsClientService fastDfsClientService;
    private final SysUserService sysUserService;
    private static final String UNIT_K = "k";
    private final FdfsClientWrapper fdfsClientWrapper;

    @Override
    public UploadEntity markUploadFile(String url, Object object) {
        //新文件的url引用标记为true
        if (StringUtils.isBlank(url)) {
            return null;
        }
        String tableName = null;
        String tableId = null;
        if (object != null) {
            tableName = ColumnUtil.getTableName(object);
            tableId = ColumnUtil.getTableId(object);
        }
        this.lambdaUpdate().eq(UploadEntity::getUrl, url).set(UploadEntity::getIsUsed, true)
                .set(UploadEntity::getRemark, getRemark(tableName, tableId)).update();

        return this.lambdaQuery().eq(UploadEntity::getUrl, url).one();

    }

    /**
     * url引用标记为否
     *
     * @param url
     */
    @Override
    public UploadEntity markUnusedFile(String url) {
        if (StringUtils.isBlank(url)) {
            return null;
        }
        //url引用标记为否
        this.lambdaUpdate().eq(UploadEntity::getUrl, url).set(UploadEntity::getIsUsed, false).update();

        return this.lambdaQuery().eq(UploadEntity::getUrl, url).one();
    }

    /**
     * @param oldUrl
     * @param url
     * @param object(带有 mybatis-plus @TableName @TableId entity)
     */
    @Override
    public void markUploadFile(String oldUrl, String url, Object object) {
        //原有的url引用标记为false
        if (StringUtils.isNotBlank(oldUrl)) {
            markUnusedFile(oldUrl);
        }
        //新文件的url引用标记为true
        markUploadFile(url, object);
    }

    @Override
    public void clearUploadResource() {
        List<UploadEntity> list = this.lambdaQuery().eq(UploadEntity::getIsUsed, false).list();

        if (CollectionUtils.isEmpty(list)) {
            return;
        }

        for (UploadEntity uploadEntity : list) {
            boolean result = fastDfsClientService.deleteFile(uploadEntity.getUrl());
            if (result) {
                this.lambdaUpdate()
                        .eq(UploadEntity::getId, uploadEntity.getId())
                        .set(UploadEntity::getIsDelete, true)
                        .set(UploadEntity::getDeleteTime, new Date()).update();
            }
        }

    }

    private String getRemark(String tableName, String tableId) {
        if (StringUtils.isNotBlank(tableName) || StringUtils.isNotBlank(tableId)) {
            return "tableName：" + tableName + "，tableId：" + tableId;
        }
        return null;
    }

    @Override
    public UploadEntity uploadUnreferencedFile(UploadFileCodeEnum uploadFileCodeEnum, MultipartFile file) {
        try {
            //重复上传同一个uploadFileCodeEnum只会保存最后一份
            Long count = this.lambdaQuery().eq(UploadEntity::getImageCode, uploadFileCodeEnum.getCode()).count();
            if (count > 0) {
                this.deleteFile(uploadFileCodeEnum);
            }
            String originalFilename = file.getOriginalFilename();
            long size = file.getSize();
            //上传文件
            String storePath = fdfsClientWrapper.upload(file);
            //保存上传记录
            UploadEntity uploadEntity = UploadEntity.builder()
                    .isUsed(false)
                    .url(storePath)
                    .imageCode(uploadFileCodeEnum.getCode())
                    .fileName(originalFilename)
                    .fileType(file.getContentType())
                    .size(size + UNIT_K)
                    .build();
            this.save(uploadEntity);
            return uploadEntity;
        } catch (IOException e) {
            log.error("", e);
            throw new ParamException(RespCodeEnum.OPERATION_FAIL);
        }
    }

    @Override
    public UploadEntity uploadReferencedFile(String uploadFileCode, String operationUsername, MultipartFile file) {
        try {
            //重复上传同一个uploadFileCodeEnum只会保存最后一份UploadFileCodeEnum uploadFileCodeEnum,
            Long count = this.lambdaQuery().eq(UploadEntity::getImageCode, uploadFileCode).count();
            if (count > 0) {
                this.deleteFile(UploadFileCodeEnum.getUploadFileCodeEnumByCode(uploadFileCode));
            }
            String originalFilename = file.getOriginalFilename();
            long size = file.getSize();
            //上传文件
            String storePath = fdfsClientWrapper.upload(file);
            //保存上传记录
            UploadEntity uploadEntity = UploadEntity.builder()
                    .isUsed(true)
                    .url(storePath)
                    .imageCode(uploadFileCode)
                    .fileName(originalFilename)
                    .fileType(file.getContentType())
                    .size(size + UNIT_K)
                    .build();
            this.save(uploadEntity);
            return uploadEntity;
        } catch (IOException e) {
            log.error("", e);
            throw new ParamException(RespCodeEnum.OPERATION_FAIL);
        }
    }

    @Override
    public UploadEntity uploadUnreferencedFile(MultipartFile file) {
        try {
            String originalFilename = file.getOriginalFilename();
            long size = file.getSize();
            //上传文件
            String storePath = fdfsClientWrapper.upload(file);
            //保存上传记录
            UploadEntity uploadEntity = UploadEntity.builder()
                    .isUsed(false)
                    .url(storePath)
                    .fileName(originalFilename)
                    .fileType(file.getContentType())
                    .size(size + UNIT_K)
                    .build();
            this.save(uploadEntity);
            return uploadEntity;
        } catch (IOException e) {
            log.error("", e);
            throw new ParamException(RespCodeEnum.OPERATION_FAIL);
        }
    }


    @Override
    public boolean referencedFile(UploadFileCodeEnum uploadFileCodeEnum) {
        return this.lambdaUpdate()
                .set(UploadEntity::getIsUsed, true)
                .eq(UploadEntity::getImageCode, uploadFileCodeEnum.getCode())
                .update();
    }

    @Override
    public boolean referencedFile(String fileUrl) {
        return this.lambdaUpdate()
                .set(UploadEntity::getIsUsed, true)
                .eq(UploadEntity::getUrl, fileUrl)
                .update();
    }

    /**
     * 批量开启文件引用，保证文件不被自动删除
     *
     * @param fileUrls
     */
    @Override
    public boolean referencedFiles(List<String> fileUrls) {
        return this.lambdaUpdate()
                .set(UploadEntity::getIsUsed, true)
                .in(UploadEntity::getUrl, fileUrls)
                .update();
    }

    @Override
    public boolean deleteFile(UploadFileCodeEnum uploadFileCodeEnum) {
        return this.lambdaUpdate()
                .set(UploadEntity::getImageCode, null)
                .set(UploadEntity::getIsUsed, false)
                .eq(UploadEntity::getImageCode, uploadFileCodeEnum.getCode())
                .update();
    }

    @Override
    public boolean deleteFile(String fileUrl) {
        return this.lambdaUpdate()
                .set(UploadEntity::getImageCode, null)
                .set(UploadEntity::getIsUsed, false)
                .eq(UploadEntity::getUrl, fileUrl)
                .update();
    }

    @Override
    public boolean deleteFile(List<String> fileUrls) {
        return this.lambdaUpdate()
                .set(UploadEntity::getImageCode, null)
                .set(UploadEntity::getIsUsed, false)
                .in(UploadEntity::getUrl, fileUrls)
                .update();
    }

    @Override
    public void clearUnreferencedResource() {
        List<UploadEntity> list = this.lambdaQuery()
                .select(UploadEntity::getUrl, UploadEntity::getId)
                .eq(UploadEntity::getIsUsed, false).list();
        for (UploadEntity uploadEntity : list) {
            fdfsClientWrapper.delete(uploadEntity.getUrl());
            this.removeById(uploadEntity.getId());
        }
    }

    @Override
    public UploadEntity uploadReferencedFile(MultipartFile file, String opUserName) {
        try {
            String originalFilename = file.getOriginalFilename();
            long size = file.getSize();
            //上传文件
            String storePath = fdfsClientWrapper.upload(file);
            //保存上传记录
            UploadEntity uploadEntity = UploadEntity.builder()
                    .isUsed(true)
                    .url(storePath)
                    .createTime(new Date())
                    .createBy(opUserName)
                    .fileName(originalFilename)
                    .fileType(file.getContentType())
                    .size(size + UNIT_K)
                    .createBy(opUserName)
                    .createTime(new Date())
                    .build();
            this.save(uploadEntity);
            uploadEntity.setCreateUserName(sysUserService.getNicknameByUsername(uploadEntity.getCreateBy()));
            return uploadEntity;
        } catch (IOException e) {
            log.error("", e);
            throw new ParamException(RespCodeEnum.OPERATION_FAIL);
        }
    }


    @Override
    public byte[] download(String uploadFileCode) {
        try {
            if (uploadFileCode == null) {
                return null;
            }
            UploadEntity uploadEntity = this.lambdaQuery().eq(UploadEntity::getImageCode, uploadFileCode).one();
            if (uploadEntity == null) {
                return null;
            }
            String filePath = uploadEntity.getUrl();
            return fdfsClientWrapper.download(filePath);
        } catch (Exception e) {
            log.error("下载文件失败", e);
        }
        return null;
    }


    @Override
    public String uploadFilesByBytes(byte[] bytes, String username) {
        String storePath;
        try {
            storePath = fdfsClientWrapper.upload(bytes, "txt");
        } catch (Exception e) {
            throw new ResponseException(RespCodeEnum.FILE_SERVICE_NOT_READING);
        }
        UploadEntity uploadEntity = UploadEntity.builder()
                .createBy(username)
                .createTime(new Date())
                .url(storePath)
                .isUsed(true)
                .build();
        this.save(uploadEntity);
        return storePath;
    }

    @Override
    public String writeByBytes(String name, byte[] bytes) {
        InputStream data = new ByteArrayInputStream(bytes);
        String fileExtName = name.substring(name.indexOf(".") + 1);
        MockMultipartFile mockMultipartFile;
        try {
            mockMultipartFile = new MockMultipartFile(name, data);
            return fdfsClientWrapper.uploadFile(mockMultipartFile.getInputStream(), fileExtName);
        } catch (IOException e) {
            log.error("", e);
            throw new ResponseException("文件上传失败");
        }
    }

    @Override
    public UploadEntity saveUpload(SaveUploadDTO dto){
        //保存上传记录
        UploadEntity uploadEntity = UploadEntity.builder()
                .isUsed(false)
                .url(dto.getUrl())
                .fileName(dto.getFileName())
                .createBy(dto.getCreateBy())
                .createTime(new Date())
                .remark(dto.getRemark())
                .build();
        this.save(uploadEntity);
        return uploadEntity;
    }

    @Override
    public void logicalDeleteByUrl(String url) {
        if (StringUtils.isBlank(url)) {
            return;
        }
        this.lambdaUpdate()
                .eq(UploadEntity::getUrl, url)
                .set(UploadEntity::getIsDelete, true)
                .set(UploadEntity::getDeleteTime, new Date()).update();
    }

}
