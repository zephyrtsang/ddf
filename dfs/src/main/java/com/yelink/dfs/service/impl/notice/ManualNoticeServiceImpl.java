package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.service.notice.InfoNoticeRecordService;
import com.yelink.dfs.service.notice.InfoNoticeConfigService;
import com.yelink.dfs.service.notice.InfoNoticeContactService;
import com.yelink.dfs.service.notice.ManualNoticeService;
import com.yelink.dfscommon.constant.Constant;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.inner.common.AppsService;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.stream.Collectors;


/**
 * Service
 *
 * @author xiong
 * @Date 2021-08-18 16:12
 */
@Slf4j
@Service
@AllArgsConstructor
public class ManualNoticeServiceImpl implements ManualNoticeService {

    private InfoNoticeConfigService infoNoticeConfigService;
    private InfoNoticeContactService contactService;
    private AppsService appsService;
    private InfoNoticeRecordService infoNoticeRecordService;

    @Override
    public void callMaterial(String lineName, String stationName) {
        LambdaQueryWrapper<InfoNoticeConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(InfoNoticeConfigEntity::getNoticeType, NoticeTypeEnum.TAKE_MATERIAL_NOTICE.getCode());
        List<InfoNoticeConfigEntity> list = infoNoticeConfigService.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            List<Integer> ids = list.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
            List<String> userNames = contactService.getListByConfigIds(ids);
            if (CollectionUtils.isEmpty(userNames)) {
                return;
            }
            String mes;
            if (StringUtils.isNotBlank(stationName)) {
                 mes = lineName + "产线，" + stationName + "工位缺料，请前往查看，及时补料";
            } else {
                 mes = lineName + "产线缺料，请前往查看，及时补料";
            }
            appsService.sentMessageToJZ(userNames, mes);
        }
    }

    @Override
    public void callBynoticeType(String noticeType, String message) {
        LambdaQueryWrapper<InfoNoticeConfigEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(InfoNoticeConfigEntity::getNoticeType, noticeType);
        List<InfoNoticeConfigEntity> list = infoNoticeConfigService.list(queryWrapper);
        if (!CollectionUtils.isEmpty(list)) {
            List<Integer> ids = list.stream().map(InfoNoticeConfigEntity::getId).collect(Collectors.toList());
            List<String> userNames = contactService.getListByConfigIds(ids);
            if (CollectionUtils.isEmpty(userNames)) {
                return;
            }
            // 新增or更新消息通知记录
            infoNoticeRecordService.insertOrUpdateInfoRecord(noticeType, message);
            appsService.sentMessageToJZ(userNames, message);
        }
    }
}
