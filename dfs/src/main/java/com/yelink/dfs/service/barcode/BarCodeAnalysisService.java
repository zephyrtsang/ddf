package com.yelink.dfs.service.barcode;

import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.entity.barcode.BarCodeEntity;
import com.yelink.dfs.entity.order.WorkOrderEntity;
import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.dto.dfs.PrintInfoDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;

import java.util.List;
import java.util.Map;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-08-04 17:44
 */
public interface BarCodeAnalysisService {

    JSONObject getPurchaseInfo(String barCode);

    WorkOrderEntity getWorkOrderInfo(String barCode);

    /**
     * 获取打印时占位符的值
     * sliceDigits 按 - 字符截取位数，例如 批次号：123456 ， sliceDigits：2-4，截取后字符串为：234
     * @param selectDTO 查询条件
     */
    String getPlaceholderValue(CodeInfoSelectDTO selectDTO);

    /**
     * 如果存在取值公式，则先进行四则运算，把运算后的值赋值替换到目标标签那
     * 例如字段名为： 总重:${test)，取值公式为${test) = $(planQuantity)+${number)，计算后${test) = 20，赋值给字段为 总重:20
     */
    String replacePlaceholder(PrintDTO.ParamDto.Content content, CodeInfoSelectDTO selectDTO);

    /**
     * 查询标签单据打印信息
     * @param relateType
     * @param relateNumbers
     * @return
     */
    Map<String, PrintInfoDTO> getPrintInfoMap(String relateType, List<String> relateNumbers);

    /**
     * 查询标签单据打印信息
     */
    Map<String, PrintInfoDTO> getPrintBarCodeInfoMap(String relateType, List<BarCodeEntity> barCodeList);
}
