package com.yelink.dfs.service.common.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.entity.product.BomEntity;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.stock.DeliveryApplicationEntity;
import com.yelink.dfs.mapper.common.AppendixMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.AppendixService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.impl.product.MaterialServiceImpl;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.dto.dfs.NoticeConfigBuilder;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import com.yelink.inner.service.KafkaWebSocketPublisher;
import com.yelink.notice.constant.TopicEnum;
import com.yelink.notice.entity.MessageContent;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * @Description:附件serviceImpl
 * @Author: SQ
 * @Date: 2022/3/28 11:13
 * @Version:1.0
 */
@Service
@RequiredArgsConstructor
public class AppendixServiceImpl extends ServiceImpl<AppendixMapper, AppendixEntity> implements AppendixService {

    private final FastDfsClientService fastDfsClientService;
    private final SysUserService sysUserService;
    private final UploadService uploadService;
    private final KafkaWebSocketPublisher kafkaWebSocketPublisher;
    private final InfoNoticeConfigService infoNoticeConfigService;

    @Override
    public AppendixEntity get(String fileName, Integer id, String type) {
        QueryWrapper<AppendixEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppendixEntity::getFileName, fileName)
                .eq(AppendixEntity::getRelateId, id)
                .eq(AppendixEntity::getType, type);
        return this.getOne(queryWrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFile(Integer id) {
        // 查询附件的地址
        AppendixEntity appendixEntity = this.getById(id);
        // 删除fastdfs数据
        if (StringUtils.isNotBlank(appendixEntity.getFilePath())) {
            fastDfsClientService.deleteFile(appendixEntity.getFilePath());
        }
        this.removeById(id);
    }


    @Override
    public Page<AppendixEntity> getFiles(String id, String type, Integer currentPage, Integer pageSize, boolean isUsed, Boolean isAsc) {
        Page<AppendixEntity> page = new Page<>();
        LambdaQueryWrapper<AppendixEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppendixEntity::getIsUsed, isUsed).eq(AppendixEntity::getRelateId, id);
        wrapper.eq(AppendixEntity::getType, type);
        if (isAsc == null || !isAsc) {
            wrapper.orderByDesc(AppendixEntity::getId);
        }
        if (currentPage == null || pageSize == null) {
            List<AppendixEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(currentPage, pageSize), wrapper);
        }
        List<AppendixEntity> records = page.getRecords();
        records.forEach(appendixEntity -> {
            appendixEntity.setCreateUserName(sysUserService.getNicknameByUsername(appendixEntity.getCreateUser()));
        });
        return page;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMaterialBatch(MaterialEntity materialEntity) {
        List<AppendixEntity> appendixEntities = materialEntity.getAppendixEntities();
        List<AppendixEntity> addList = appendixEntities.stream().filter(appendixEntity -> appendixEntity.getId() == null).toList();
        List<Integer> appendixNeedIds = appendixEntities.stream().map(AppendixEntity::getId).filter(Objects::nonNull).toList();
        List<AppendixEntity> deleteList = this.lambdaQuery()
                .eq(AppendixEntity::getRelateId, materialEntity.getId())
                .eq(AppendixEntity::getType, AppendixTypeEnum.MATERIAL_APPENDIX.getCode())
                .notIn(!CollectionUtils.isEmpty(appendixNeedIds), AppendixEntity::getId, appendixNeedIds)
                .list();
        boolean removeFlag = this.removeByRelateId(String.valueOf(materialEntity.getId()), AppendixTypeEnum.MATERIAL_APPENDIX.getCode());
        boolean uploadFlag = !CollectionUtils.isEmpty(appendixEntities);
        if (uploadFlag) {
            this.addAppendix(appendixEntities, AppendixTypeEnum.MATERIAL_APPENDIX, String.valueOf(materialEntity.getId()), materialEntity.getName(), materialEntity.getUpdateBy());
        }

        if (!CollectionUtils.isEmpty(addList)) {
            sendAddMsg(materialEntity, addList);
        }

        if (!CollectionUtils.isEmpty(deleteList)) {
            sendDeleteMsg(materialEntity, deleteList);
        }

        // 最终有变动，则推送消息
        if (removeFlag || uploadFlag) {
            kafkaWebSocketPublisher.sendMessage(TopicEnum.MATERIAL_APPENDIX_TOPIC.getTopic(), MessageContent.builder()
                    .time(new Date())
                    .message(String.format("物料附件更新: materialCode:%s 请知悉", materialEntity.getCode()))
                    .build());
        }
    }

    /**
     * 发送物料附件上传通知
     *
     * @param materialEntity
     */
    @Async
    public void sendAddMsg(MaterialEntity materialEntity, List<AppendixEntity> list) {
        list.forEach(appendixEntity -> {
            NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                    .materialCode(materialEntity.getCode())
                    .materialName(materialEntity.getName())
                    .fileName(appendixEntity.getFileName())
                    .editorName(appendixEntity.getEditorName())
                    .uploadUserName(appendixEntity.getCreateUserName())
                    .uploadTime(appendixEntity.getCreateTime() == null ? DateUtil.format(new Date(), DateUtil.DATETIME_FORMAT) : DateUtil.dateTimeStr(appendixEntity.getCreateTime()))
                    .sendUsername(materialEntity.getUpdateBy())
                    .redisKey(NoticeTypeEnum.MATERIAL_APPENDIX_ADD_NOTICE.getCode() + "_" + appendixEntity.getId())
                    .noticeType(NoticeTypeEnum.MATERIAL_APPENDIX_ADD_NOTICE.getCode())
                    .build();
            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
        });
    }

    /**
     * 发送物料附件删除通知
     *
     * @param materialEntity
     */
    @Async
    public void sendDeleteMsg(MaterialEntity materialEntity, List<AppendixEntity> list) {
        list.forEach(appendixEntity -> {
            String deleteUserName = sysUserService.getNicknameByUsername(materialEntity.getUpdateBy());
            NoticeConfigBuilder noticeConfigBuilder = NoticeConfigBuilder.builder()
                    .materialCode(materialEntity.getCode())
                    .materialName(materialEntity.getName())
                    .fileName(appendixEntity.getFileName())
                    .editorName(appendixEntity.getEditorName())
                    .deleteUserName(deleteUserName)
                    .sendUsername(materialEntity.getUpdateBy())
                    .redisKey(NoticeTypeEnum.MATERIAL_APPENDIX_DELETE_NOTICE.getCode() + "_" + appendixEntity.getId())
                    .noticeType(NoticeTypeEnum.MATERIAL_APPENDIX_DELETE_NOTICE.getCode())
                    .build();
            infoNoticeConfigService.sendInfoNotice(noticeConfigBuilder);
        });
    }

    @Override
    public List<AppendixEntity> listByRelateId(String relateId, String type) {
        List<AppendixEntity> list = this.lambdaQuery()
                .eq(AppendixEntity::getRelateId, relateId)
                .eq(AppendixEntity::getType, type)
                .list();
        Map<String, String> userNameNickMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(list)) {
            Set<String> usernames = list.stream().map(AppendixEntity::getCreateUser).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
            usernames.addAll(list.stream().map(AppendixEntity::getEditor).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
            userNameNickMap = sysUserService.getUserNameNickMap(usernames);
        }
        for (AppendixEntity appendix : list) {
            appendix.setCreateUserName(userNameNickMap.get(appendix.getCreateUser()));
            appendix.setEditorName(userNameNickMap.get(appendix.getEditor()));
        }
        return list;
    }

    @Override
    public boolean removeByRelateId(String relateId, String type) {
        QueryWrapper<AppendixEntity> queryWrapper = new QueryWrapper<>();
        queryWrapper.lambda().eq(AppendixEntity::getRelateId, relateId);
        queryWrapper.lambda().eq(AppendixEntity::getType, type);

        List<AppendixEntity> list = this.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            // 删除引用, 标记为弃用
            List<String> urls = list.stream().map(AppendixEntity::getFilePath).collect(Collectors.toList());
            uploadService.deleteFile(urls);
        }
        return this.remove(queryWrapper);
    }

    @Override
    public List<AppendixEntity> getFiles(String code, List<String> ids) {
        LambdaQueryWrapper<AppendixEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AppendixEntity::getIsUsed, true).orderByDesc(AppendixEntity::getCreateTime)
                .in(AppendixEntity::getType, code).in(AppendixEntity::getRelateId, ids);
        return this.list(wrapper);
    }

    @Override
    public List<AppendixEntity> getFilesById(String code, String id, List<String> relateIds) {
        List<AppendixEntity> list = this.lambdaQuery()
                .eq(AppendixEntity::getIsUsed, true)
                .eq(AppendixEntity::getType, code)
                .eq(StringUtils.isNotBlank(id), AppendixEntity::getRelateId, id)
                .in(!CollectionUtils.isEmpty(relateIds), AppendixEntity::getRelateId, relateIds)
                .orderByDesc(AppendixEntity::getCreateTime)
                .list();
        for (AppendixEntity appendixEntity : list) {
            appendixEntity.setCreateUserName(sysUserService.getNicknameByUsername(appendixEntity.getCreateUser()));
        }
        return list;
    }


    @Override
    public List<AppendixEntity> getFileByTypeAndName(String type, String name, List<Integer> relateIds) {
        LambdaQueryWrapper<AppendixEntity> wrapper = new LambdaQueryWrapper<>();
        WrapperUtil.like(wrapper, AppendixEntity::getFileName, name);
        WrapperUtil.eq(wrapper, AppendixEntity::getType, type);
        wrapper.in(AppendixEntity::getRelateId, relateIds);
        return this.list(wrapper);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFileById(Integer id) {
        // 查询附件的地址
        AppendixEntity appendixEntity = this.getById(id);
        // 删除fastdfs数据
        if (StringUtils.isNotBlank(appendixEntity.getFilePath())) {
            uploadService.deleteFile(appendixEntity.getFilePath());
        }
        this.removeById(id);
    }

    @Override
    public void updateAppendix(BomEntity bomEntity) {
        this.removeByRelateId(String.valueOf(bomEntity.getId()), AppendixTypeEnum.BOM_APPENDIX.getCode());
        if (!CollectionUtils.isEmpty(bomEntity.getAppendixEntities())) {
            this.addAppendix(bomEntity.getAppendixEntities(), AppendixTypeEnum.BOM_APPENDIX, String.valueOf(bomEntity.getId()), bomEntity.getBomNum(), null);
        }
    }

    @Override
    public void addAppendix(List<AppendixEntity> list, AppendixTypeEnum type, String relateId, String relateName, String username) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date nowDate = new Date();
        list.forEach(appendixEntity -> {
            appendixEntity.setId(null);
            appendixEntity.setType(type.getCode());
            appendixEntity.setRelateId(relateId);
            appendixEntity.setRelateName(relateName);
            appendixEntity.setIsUsed(true);
            if (StringUtils.isEmpty(appendixEntity.getCreateUser())) {
                appendixEntity.setCreateUser(username);
            }
            if (Objects.isNull(appendixEntity.getCreateTime())) {
                appendixEntity.setCreateTime(nowDate);
            }
            //标记上传文件用处
            uploadService.markUploadFile(appendixEntity.getFilePath(), appendixEntity);
        });
        this.saveBatch(list);
    }

    @Override
    public void addAppendix(List<AppendixEntity> list, String username) {
        Date nowDate = new Date();
        for (AppendixEntity appendixEntity : list) {
            appendixEntity.setId(null);
            appendixEntity.setCreateTime(nowDate);
            appendixEntity.setUpdateTime(nowDate);
            appendixEntity.setCreateUser(username);
            appendixEntity.setUpdateUser(username);
            appendixEntity.setIsUsed(true);
            //标记上传文件用处
            uploadService.markUploadFile(appendixEntity.getFilePath(), appendixEntity);
        }
        this.saveBatch(list);
    }


}
