package com.yelink.dfs.service.impl.model;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.model.CompanyEntity;
import com.yelink.dfs.mapper.model.CompanyMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.model.CompanyService;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;

/**
 * Service
 * 公司信息业务
 *
 * @author shuang
 * @Date 2020-12-03 11:01
 */
@Service
@AllArgsConstructor
public class CompanyServiceImpl extends ServiceImpl<CompanyMapper, CompanyEntity> implements CompanyService {

    private UploadService uploadService;
    private MessagePushToKafkaService messagePushToKafkaService;

    @Override
    public CompanyEntity detail() {
        List<CompanyEntity> list = list();
        if (CollectionUtils.isEmpty(list)) {
            return new CompanyEntity();
        }
        return list.get(0);
    }

    @Override
    public void updateEntity(CompanyEntity companyEntity) {
        CompanyEntity entity = this.detail();
        // 标记地址
        uploadService.markUploadFile(entity.getLayoutUrl(), companyEntity.getLayoutUrl(), this);
        this.saveOrUpdate(companyEntity);
        //推送消息
        messagePushToKafkaService.pushNewMessage(companyEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.COMPANY_UPDATE_MESSAGE);
    }
}
