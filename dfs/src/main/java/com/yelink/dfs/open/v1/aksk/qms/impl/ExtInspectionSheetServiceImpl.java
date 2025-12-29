package com.yelink.dfs.open.v1.aksk.qms.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.TypeReference;
import com.yelink.dfs.entity.common.ExtApiConfig;
import com.yelink.dfs.entity.common.ExtRequestReq;
import com.yelink.dfs.open.v1.aksk.qms.ExtInspectionSheetInterface;
import com.yelink.dfs.service.open.OpenApiConfigService;
import com.yelink.dfs.utils.ExtApiUtil;
import com.yelink.dfscommon.constant.qms.QmsOpenApiEnum;
import com.yelink.dfscommon.dto.qms.InspectionSheetSelectDTO;
import com.yelink.dfscommon.entity.qms.InspectionSheetEntity;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * 对外调用qms的 送检单 接口
 *
 * @author zhuangwq
 */
@Slf4j
@Service
@AllArgsConstructor
public class ExtInspectionSheetServiceImpl implements ExtInspectionSheetInterface {

    private OpenApiConfigService openApiConfigService;

    @Override
    public PageResult<InspectionSheetEntity> getList(InspectionSheetSelectDTO inspectionSheetSelectDTO) {
        ExtApiConfig extApiConfig = openApiConfigService.lambdaQuery()
                .eq(ExtApiConfig::getModel,QmsOpenApiEnum.INSPECTION_SHEET_LIST_BY_CONDITION.getModelCode())
                .eq(ExtApiConfig::getInterfaceCode, QmsOpenApiEnum.INSPECTION_SHEET_LIST_BY_CONDITION.getInterfaceCode())
                .one();
        ExtRequestReq req = ExtRequestReq.builder().extApiConfig(extApiConfig).body(inspectionSheetSelectDTO).build();
        JSONObject res = ExtApiUtil.call(req);
        return res != null ? ExtApiUtil.generateResult(JSONArray.parseObject(res.toJSONString(), new  TypeReference<Result<PageResult< InspectionSheetEntity >>>() {
        })) : null;
    }

}
