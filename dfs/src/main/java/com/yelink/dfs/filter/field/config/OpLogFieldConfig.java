package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.filter.model.OpLogQueryModel;
import com.yelink.filter.orm.config.FieldConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * 操作日志字段配置
 *
 * @author cwp
 */
@Slf4j
@Component
public class OpLogFieldConfig extends NoFieldConfig {

    @Override
    public boolean supports(Class<?> modelClass) {
        return OpLogQueryModel.class.equals(modelClass);
    }

    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs() {
        return new ArrayList<>(Arrays.asList(
                // 基础信息
//                createLocalFieldConfig("operateTime", "操作时间", "operateTime"),
                // 操作人信息
                createLocalFieldConfig("username", "操作人账号", "username"),
//                createLocalFieldConfig("nickname", "操作人姓名", "nickname"),
                // 操作信息
                createLocalFieldConfig("module", "功能模块", "module"),
                createLocalFieldConfig("opType", "操作类型", "opType"),
                createLocalFieldConfig("objectId", "操作对象ID", "objectId"),
                createLocalFieldConfig("objectType", "操作对象类型", "objectType"),
                createLocalFieldConfig("detail", "描述", "detail"),
                // 执行状态
                createLocalFieldConfig("statusName", "执行状态", "status")
                // 扩展字段
//                createLocalFieldConfig("logExtendOne", "扩展字段1", "logExtendOne"),
//                createLocalFieldConfig("logExtendTwo", "扩展字段2", "logExtendTwo"),
//                createLocalFieldConfig("logExtendThree", "扩展字段3", "logExtendThree"),
//                createLocalFieldConfig("logExtendFour", "扩展字段4", "logExtendFour"),
//                createLocalFieldConfig("logExtendFive", "扩展字段5", "logExtendFive")
        ));
    }
}

