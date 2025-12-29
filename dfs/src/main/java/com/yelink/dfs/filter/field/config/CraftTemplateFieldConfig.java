package com.yelink.dfs.filter.field.config;

import com.yelink.dfs.filter.model.CraftTemplateQueryModel;
import com.yelink.filter.orm.config.FieldConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * @author zhenghengqiu
 * @Date 2025/9/6 16:02
 */
@Slf4j
@Component
public class CraftTemplateFieldConfig extends NoFieldConfig {

    @Override
    public boolean supports(Class<?> modelClass) {
        return CraftTemplateQueryModel.class.equals(modelClass);
    }

    @Override
    public List<FieldConfigService.FormFieldConfigDTO> getFieldConfigs() {
        ArrayList<FieldConfigService.FormFieldConfigDTO> fieldConfigs = new ArrayList<>(Arrays.asList(
                createLocalFieldConfig("name", "工艺名称", "name"),
                createLocalFieldConfig("originCode", "工艺编号", "originCode"),
                createLocalFieldConfig("craftVersion", "版本", "craftVersion"),
                createLocalFieldConfig("craftDesc", "工艺描述", "craftDesc"),
                createLocalFieldConfig("stateName", "状态", "state"),
                createLocalFieldConfig("productionStateName", "生产状态", "productionState"),
                createLocalFieldConfig("typeName", "工艺类型", "type"),
                createLocalFieldConfig("editorName", "编制人", "editor"),
                createLocalFieldConfig("createByName", "创建人", "createBy"),
                createLocalFieldConfig("createTime", "创建时间", "createTime"),
                createLocalFieldConfig("updateTime", "更新时间", "updateTime"),
                createLocalFieldConfig("haveProcessParameter", "工艺参数", "haveProcessParameter")
        ));
        return fieldConfigs;
    }

}
