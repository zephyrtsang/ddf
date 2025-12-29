package com.yelink.dfs.service.barcode;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.open.v1.barcode.dto.LabelTypeByAppDTO;
import com.yelink.dfs.open.v2.label.dto.LabelPrintSelectDTO;
import com.yelink.dfs.open.v2.label.dto.LabelQueryDTO;
import com.yelink.dfs.open.v2.label.vo.LabelPrintDTO;
import com.yelink.dfscommon.dto.dfs.RuleInfoDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoAddDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelModuleConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.LabelTypeInfoRelateConfigEntity;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;
import io.swagger.v3.oas.annotations.Operation;

import java.util.List;


/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface LabelService extends IService<LabelEntity> {

    /**
     * 获取列表
     *
     * @param current
     * @param size
     * @return
     */
    Page<LabelEntity> getList(Integer current, Integer size, String codeType, String ruleName);

    /**
     * 添加标签规则模板
     *
     * @param
     * @return
     */
    void addTemplate(LabelEntity entity);

    /**
     * 物料拓展字段组成信息
     *
     * @return
     */
    List<RuleInfoDTO> getMaterialConfigField();

    /**
     * 根据编码规则类型查询所有对应的组成信息
     *
     * @return
     */
    List<RuleInfoDTO> getLabelCodeInfoList(String codeType);

    /**
     * 新增标签打印类型
     *
     * @param
     * @return
     */
    void addLabelType(LabelTypeConfigEntity entity);

    /**
     * 更新标签打印类型
     *
     * @param
     * @return
     */
    void updateLabelType(LabelTypeConfigEntity entity);

    /**
     * 删除标签打印类型
     *
     * @param
     * @return
     */
    void removeLabelType(String typeCode);

    /**
     * 新增标签组成信息
     *
     * @param
     * @return
     */
    void addLabelInfo(LabelInfoConfigEntity entity);

    /**
     * 更新标签打印的组成信息
     *
     * @param
     * @return
     */
    void updateLabelInfo(LabelInfoConfigEntity entity);

    /**
     * 删除标签打印的组成信息
     *
     * @param
     * @return
     */
    void removeLabelInfo(String infoCode);

    /**
     * 绑定标签类型和组成信息的关系
     *
     * @param
     * @return
     */
    void bindLabelTypeInfo(List<LabelTypeInfoRelateConfigEntity> list);

    /**
     * 通过调用第三方api获取标签打印内容
     *
     * @param printDTO 系统转义后的打印内容
     * @return 调用第三方接口后的打印内容
     */
    PrintDTO getPrintDtoByOpenApi(PrintDTO printDTO);

    /**
     * 新增标签组成信息并绑定标签类型和组成信息的关系
     *
     * @param
     * @return
     */
    void addAndBindLabelInfo(LabelInfoAddDTO dto);

    /**
     * 新增标签打印APP的标签类型
     *
     * @param appDTO
     * @return
     */
    @Operation(summary = "新增标签打印APP的标签类型", description = "所属父类型编码可以为以下类型" +
            "singleItemPrint： 单品打印\n" +
            "batchPrint：批次打印\n" +
            "orderPrintType: 单据标签打印\n" +
            "barCodePrintType：其他类型")
    void addAppLabelType(LabelTypeByAppDTO appDTO);

    /**
     * 根据编码规则类型查询所有对应的组成信息树
     *
     * @param codeType
     * @return
     */
    List<LabelModuleConfigEntity> getLabelCodeInfoTree(String codeType);

    /**
     * 查询标签模板列表
     *
     * @param dto
     * @return
     */
    Page<LabelEntity> getList(LabelQueryDTO dto);

    /**
     * 转换成打印机识别的标签模板
     *
     * @param dto
     * @return
     */
    LabelPrintDTO convertPrinterTemplate(LabelPrintSelectDTO dto);
}
