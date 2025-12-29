package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.notice.NoticeContactTypeEnum;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.notice.InfoNoticeContactEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeContactMapper;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.notice.InfoNoticeContactService;
import com.yelink.dfs.service.user.SysRoleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Service
public class InfoNoticeContactServiceImpl extends ServiceImpl<InfoNoticeContactMapper, InfoNoticeContactEntity> implements InfoNoticeContactService {

    @Lazy
    @Resource
    private InfoNoticeConfigService infoNoticeConfigService;
    @Resource
    private SysRoleService sysRoleService;

    /**
     * 删除联系人
     *
     * @param configId
     */
    @Override
    public void removeByConfigId(Integer configId) {
        if (configId == null) {
            return;
        }
        LambdaQueryWrapper<InfoNoticeContactEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(InfoNoticeContactEntity::getConfigId, configId);
        this.remove(wrapper);
    }

    @Override
    public void addContacts(Integer configId, List<InfoNoticeContactEntity> receiveContacts) {
        if (configId == null || CollectionUtils.isEmpty(receiveContacts)) {
            return;
        }
        for (InfoNoticeContactEntity contact : receiveContacts) {
            contact.setConfigId(configId);
            contact.setType(NoticeContactTypeEnum.RECEIVE.getCode());
        }
        this.saveBatch(receiveContacts);
    }

    @Override
    public void addSendContacts(Integer configId, List<InfoNoticeContactEntity> sendContacts) {
        if (configId == null || CollectionUtils.isEmpty(sendContacts)) {
            return;
        }
        for (InfoNoticeContactEntity contact : sendContacts) {
            contact.setConfigId(configId);
            contact.setType(NoticeContactTypeEnum.SEND.getCode());
        }
        this.saveBatch(sendContacts);
    }

    @Override
    public List<InfoNoticeContactEntity> getReceiveContacts(List<Integer> configIds) {
        List<InfoNoticeContactEntity> list = this.lambdaQuery().in(InfoNoticeContactEntity::getConfigId, configIds)
                .eq(InfoNoticeContactEntity::getType, NoticeContactTypeEnum.RECEIVE.getCode()).list();
        List<InfoNoticeConfigEntity> configEntities = infoNoticeConfigService.listByIds(configIds);
        for (InfoNoticeConfigEntity configEntity : configEntities) {
            if (StringUtils.isBlank(configEntity.getContactRoles())) {
                continue;
            }
            List<Integer> roleIds = Arrays.stream(configEntity.getContactRoles().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            List<SysUserEntity> memberList = sysRoleService.getMemberList(roleIds);
            for (SysUserEntity sysUserEntity : memberList) {
                InfoNoticeContactEntity build = InfoNoticeContactEntity.builder()
                        .userName(sysUserEntity.getUsername())
                        .userId(sysUserEntity.getId())
                        .nickName(sysUserEntity.getNickname())
                        .configId(configEntity.getId())
                        .type(NoticeContactTypeEnum.RECEIVE.getCode())
                        .build();
                list.add(build);
            }
        }
        return list;
    }

    @Override
    public List<String> getListByConfigIds(List<Integer> configIds) {
        if (CollectionUtils.isEmpty(configIds)) {
            return new ArrayList<>();
        }
        return this.getReceiveContacts(configIds).stream().map(InfoNoticeContactEntity::getUserName).distinct().collect(Collectors.toList());
    }

    @Override
    public List<InfoNoticeContactEntity> getSendContacts(List<Integer> configIds) {
        List<InfoNoticeContactEntity> list = this.lambdaQuery().in(InfoNoticeContactEntity::getConfigId, configIds)
                .eq(InfoNoticeContactEntity::getType, NoticeContactTypeEnum.SEND.getCode()).list();
        List<InfoNoticeConfigEntity> configEntities = infoNoticeConfigService.listByIds(configIds);
        for (InfoNoticeConfigEntity configEntity : configEntities) {
            if (StringUtils.isBlank(configEntity.getSendContactRoles())) {
                continue;
            }
            List<Integer> roleIds = Arrays.stream(configEntity.getSendContactRoles().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            List<SysUserEntity> memberList = sysRoleService.getMemberList(roleIds);
            for (SysUserEntity sysUserEntity : memberList) {
                InfoNoticeContactEntity build = InfoNoticeContactEntity.builder()
                        .userName(sysUserEntity.getUsername())
                        .userId(sysUserEntity.getId())
                        .nickName(sysUserEntity.getNickname())
                        .configId(configEntity.getId())
                        .type(NoticeContactTypeEnum.SEND.getCode())
                        .build();
                list.add(build);
            }
        }
        return list;
    }
}
