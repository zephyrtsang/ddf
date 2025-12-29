package com.yelink.dfs.service.node;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.node.NodeReportFiledEntity;
import com.yelink.dfs.entity.node.dto.FieldValueDTO;
import com.yelink.dfscommon.constant.CommonEnum;

import java.util.List;


/**
 * Service
 *
 * @author xiong
 * @Date 2022-04-25 15:49
 */
public interface NodeReportFiledService extends IService<NodeReportFiledEntity> {

    /**
     * 通过上报子类型获取字段列表
     *
     * @param reportSubType
     * @return
     */
    List<FieldValueDTO> getListByType(String reportSubType);

    /**
     * 获取上报子类型列表
     *
     * @return
     */
    List<CommonEnum> getSubReportTypeList();

    /**
     * 通过类型获取名称
     *
     * @param reportSubType
     * @return
     */
    String getTypeNameByType(String reportSubType);

    /**
     * 合成日期字段
     *
     * @param list
     * @return
     */
    List<FieldValueDTO> makeUpDateField(List<FieldValueDTO> list);

    /**
     * 
     * @param fieldList
     * @return
     */
    List<FieldValueDTO> makeUpHourField(List<FieldValueDTO> fieldList);
}
