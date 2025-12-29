package com.yelink.dfs.service.common.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.common.ModelUploadFileEntity;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.mapper.order.ModelUploadFileMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ModelUploadFileService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Date;
import java.util.List;
import java.util.Objects;


/**
 * @author liangyurong
 * @date 2022-09-29
 */
@Service
public class ModelUploadFileServiceImpl extends ServiceImpl<ModelUploadFileMapper, ModelUploadFileEntity> implements ModelUploadFileService {
    @Resource
    private UploadService uploadService;
    @Resource
    private FastDfsClientService fastDfsClientService;

    @Override
    public List<ModelUploadFileEntity> listByType(Integer modelType) {
        List<ModelUploadFileEntity> result = this.lambdaQuery()
                .eq(ModelUploadFileEntity::getModelType, modelType)
                .orderByDesc(ModelUploadFileEntity::getUploadTime)
                .list();
        if (result.isEmpty()) {
            ModelUploadFileEntity item = new ModelUploadFileEntity();
            item.setId(Constant.DEFAULT_TEMPLATE_TEMPLATE_ID);
            item.setModelType(modelType);
            item.setFileName(Constant.DEFAULT_TEMPLATE_NAME);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ModelUploadFileEntity uploadReferencedFile(MultipartFile file, Integer code, String username) {
        EasyExcelUtil.isValidExcelFile(file);
        String originalFilename = file.getOriginalFilename();
        //存入fast-dfs服务器
        UploadEntity uploadEntity = uploadService.uploadReferencedFile(file, username);
        ModelUploadFileEntity modelUploadFileEntity = this.lambdaQuery().eq(ModelUploadFileEntity::getModelType, code)
                .eq(ModelUploadFileEntity::getFileName, originalFilename).one();
        //当存在相同的单据时只更新，不存在则新增
        if (modelUploadFileEntity == null) {
            modelUploadFileEntity = new ModelUploadFileEntity();
            modelUploadFileEntity.setModelType(code);
            modelUploadFileEntity.setFileName(originalFilename);
            modelUploadFileEntity.setFileAddress(uploadEntity.getUrl());
            modelUploadFileEntity.setUploadTime(new Date());
            modelUploadFileEntity.setUploadPerson(username);
            this.save(modelUploadFileEntity);
        } else {
            String oldFileUrl = modelUploadFileEntity.getFileAddress();
            modelUploadFileEntity.setFileAddress(uploadEntity.getUrl());
            modelUploadFileEntity.setUploadTime(new Date());
            modelUploadFileEntity.setUploadPerson(username);
            this.updateById(modelUploadFileEntity);
            // 标记为失效
            uploadService.markUnusedFile(oldFileUrl);
        }
        return modelUploadFileEntity;
    }

    @Override
    public ModelUploadFileEntity uploadFile(MultipartFile file, Integer code, String username) {
        EasyExcelUtil.isValidExcelFile(file);
        String originalFilename = file.getOriginalFilename();
        //存入fast-dfs服务器
        UploadEntity uploadEntity = uploadService.uploadReferencedFile(file, username);

        ModelUploadFileEntity modelUploadFileEntity = new ModelUploadFileEntity();
        modelUploadFileEntity.setModelType(code);
        modelUploadFileEntity.setFileName(originalFilename);
        modelUploadFileEntity.setFileAddress(uploadEntity.getUrl());
        modelUploadFileEntity.setUploadTime(new Date());
        modelUploadFileEntity.setUploadPerson(username);
        this.save(modelUploadFileEntity);

        return modelUploadFileEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeFileById(Integer id) {
        ModelUploadFileEntity byId = this.getById(id);
        if (Objects.isNull(byId)) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
        this.removeById(id);
        uploadService.deleteFile(byId.getFileAddress());
    }

    @Override
    public void fileDownload(Integer id, HttpServletResponse response) throws IOException {
        ModelUploadFileEntity byId = this.getById(id);
        if (Objects.isNull(byId)) {
            throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
        }
        byte[] bytes = fastDfsClientService.getFileStream(byId.getFileAddress());
        ExcelTemplateImportUtil.responseToClient(response, bytes, byId.getFileName());
    }
}
