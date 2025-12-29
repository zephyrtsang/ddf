package com.yelink.dfs.service.impl.common.config;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.common.config.AppletsFuncConfigEntity;
import com.yelink.dfs.service.common.config.AppletsLicenseConfigService;
import com.yelink.dfs.service.common.config.BusinessConfigValueService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.config.ConfigConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * @description: 小程序配置实现
 * @author: shuang
 * @time: 2022/9/23
 */
@Service
@AllArgsConstructor
@Slf4j
public class AppletsLicenseConfigServiceImpl implements AppletsLicenseConfigService {

    private final BusinessConfigValueService businessConfigValueService;

    @Override
    public List<AppletsFuncConfigEntity> listBy() {
        //查询所有小程序license配置
        List<AppletsFuncConfigEntity> list = new ArrayList<>();
        String value = businessConfigValueService.getValue(ConfigConstant.APPLETS_FUNC_CONFIG_CONTENT);
        if (StringUtils.isBlank(value)) {
            return list;
        }
        list = JSONObject.parseArray(value, AppletsFuncConfigEntity.class);
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        for (AppletsFuncConfigEntity entity : list) {
            if (entity == null || entity.getId() == null) {
                throw new ResponseException("小程序license脚本配置错误");
            }
            if (entity.getEnable() == null) {
                entity.setEnable(true);
            }
        }
        return list;
    }
}
