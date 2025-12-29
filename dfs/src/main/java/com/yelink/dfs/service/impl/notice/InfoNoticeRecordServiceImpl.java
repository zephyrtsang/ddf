package com.yelink.dfs.service.impl.notice;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.entity.notice.InfoNoticeConfigEntity;
import com.yelink.dfs.entity.notice.InfoNoticeRecordEntity;
import com.yelink.dfs.mapper.notice.InfoNoticeRecordMapper;
import com.yelink.dfs.service.notice.InfoNoticeRecordService;
import com.yelink.dfscommon.constant.dfs.notice.NoticeTypeEnum;
import com.yelink.dfscommon.utils.ParserSensorDataUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Objects;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-10 21:05
 */
@Slf4j
@Service
@AllArgsConstructor
public class InfoNoticeRecordServiceImpl extends ServiceImpl<InfoNoticeRecordMapper, InfoNoticeRecordEntity> implements InfoNoticeRecordService {

    @Override
    public Boolean isSendMsg(InfoNoticeConfigEntity configEntity, String noticeDesc) {
        String str = NoticeTypeEnum.getNameByCode(configEntity.getNoticeType()) + Constant.COLON + noticeDesc;
        String aggregateCode = Constant.INFO_NOTICE + Constant.UNDERLINE + configEntity.getNoticeType() + ParserSensorDataUtil.ELFHash(str);
        InfoNoticeRecordEntity infoNoticeRecordEntity = this.lambdaQuery().eq(InfoNoticeRecordEntity::getAggregateCode, aggregateCode).one();
        // 如果消息通知记录为空，则通知
        if (Objects.isNull(infoNoticeRecordEntity)) {
            return true;
        }
        // 如果重发关闭，则不限制重复次数，允许一致发送
        if (!configEntity.getIsNoticeRepeat()) {
            return true;
        }
        // 如果记录不为空，且允许重发，则判断最大重发次数是否满足条件
        return infoNoticeRecordEntity.getNoticeTimes() < configEntity.getMaxRepeatNotice();
    }

    @Override
    public void insertOrUpdateInfoRecord(String noticeType, String noticeDesc) {
        String aggregateCode = Constant.INFO_NOTICE + Constant.UNDERLINE + noticeType + ParserSensorDataUtil.ELFHash(noticeDesc);
        InfoNoticeRecordEntity infoNoticeRecordEntity = this.lambdaQuery().eq(InfoNoticeRecordEntity::getAggregateCode, aggregateCode).one();
        if (Objects.isNull(infoNoticeRecordEntity)) {
            InfoNoticeRecordEntity recordEntity = InfoNoticeRecordEntity.builder()
                    .aggregateCode(aggregateCode)
                    .noticeDesc(noticeDesc)
                    .noticeTimes(1)
                    .createTime(new Date())
                    .updateTime(new Date())
                    .build();
            this.save(recordEntity);
            return;
        }
        // 存在则更新通知次数和更新时间
        this.lambdaUpdate().eq(InfoNoticeRecordEntity::getNoticeDesc, noticeDesc)
                .set(InfoNoticeRecordEntity::getUpdateTime, new Date())
                .set(InfoNoticeRecordEntity::getNoticeTimes, infoNoticeRecordEntity.getNoticeTimes() + 1)
                .update();
    }
}
