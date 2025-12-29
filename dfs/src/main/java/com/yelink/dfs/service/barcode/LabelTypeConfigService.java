package com.yelink.dfs.service.barcode;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.barcode.dto.RuleTypeDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeInsertDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeSelectDTO;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeUpdateDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface LabelTypeConfigService extends IService<LabelTypeConfigEntity> {

    /**
     * 获取调用对外接口路径
     *
     * @param typeCode
     * @return
     */
    String getOutUrlByTypeCode(String typeCode);

    /**
     * 更新标签类型
     *
     * @param list 更新对象
     * @return
     */
    void updatePrintAppType(List<DictEntity> list);

    /**
     * 获取单品打印类型
     *
     * @param
     * @return
     */
    List<RuleTypeDTO> getSingleItemType();

    /**
     * 获取批次打印类型
     *
     * @param
     * @return
     */
    List<RuleTypeDTO> getBarCodeType();

    /**
     * 获取单据打印类型
     *
     * @param
     * @return
     */
    List<RuleTypeDTO> getOrderType();

    /**
     * 获取其他打印类型
     *
     * @param
     * @return
     */
    List<RuleTypeDTO> getOtherType();

    /**
     * 查询标签打印小程序的标签类型列表
     * @param
     * @return
     */
    List<DictEntity> getPrintAppType();

    /**
     * 查询标签类型列表
     */
    Page<LabelTypeConfigEntity> list(LabelTypeSelectDTO selectDTO);

    /**
     * 编辑标签类型
     *
     * @param
     * @return
     */
    void updateLabelType(LabelTypeUpdateDTO updateDTO);

    /**
     * 新增标签类型
     *
     * @param
     * @return
     */
    void addLabelType(LabelTypeInsertDTO insertDTO);

    /**
     * 查询标签类型详情
     *
     * @return
     */
    LabelTypeConfigEntity detail(String typeCode);
}
