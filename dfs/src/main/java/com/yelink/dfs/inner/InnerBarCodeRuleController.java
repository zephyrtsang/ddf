package com.yelink.dfs.inner;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.service.barcode.BarCodeAnalysisService;
import com.yelink.dfs.service.barcode.LabelInfoConfigService;
import com.yelink.dfs.service.barcode.LabelService;
import com.yelink.dfscommon.api.dfs.BarCodeRuleInterface;
import com.yelink.dfscommon.dto.dfs.CodeInfoSelectDTO;
import com.yelink.dfscommon.entity.dfs.barcode.LabelInfoConfigEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author xiong
 * @description smt
 * @Date 2021/07/28
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerBarCodeRuleController extends BaseController implements BarCodeRuleInterface {

    private LabelService labelService;
    private BarCodeAnalysisService barCodeAnalysisService;
    private LabelInfoConfigService labelInfoConfigService;

    @Override
    public ResponseData getById(Integer ruleId) {
        return ResponseData.success(labelService.getById(ruleId));
    }

    @Override
    public ResponseData getPlaceholderValue(CodeInfoSelectDTO selectDTO) {
        LabelInfoConfigEntity labelInfoConfigEntity = labelInfoConfigService.lambdaQuery().eq(LabelInfoConfigEntity::getPlaceholder, selectDTO.getPlaceholder()).one();
        selectDTO.setLabelInfoConfigEntity(labelInfoConfigEntity);
        String placeholderValue = barCodeAnalysisService.getPlaceholderValue(selectDTO);
        return ResponseData.success(placeholderValue);
    }
}
