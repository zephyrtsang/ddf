package com.yelink.dfs.controller.target;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.constant.target.ModelStatConfigItemSchemeEnum;
import com.yelink.dfs.constant.target.ModelStatConfigSchemeEnum;
import com.yelink.dfs.entity.target.dto.ModelStatConfigEditDTO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigPreviewVO;
import com.yelink.dfs.entity.target.vo.ModelStatConfigVO;
import com.yelink.dfs.service.target.ModelStatConfigService;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.pojo.ResponseData;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author shiqidi
 */
@RestController
@RequestMapping("/model-stat-config")
public class ModelStatConfigController extends BaseController {

    @Resource
    private ModelStatConfigService modelStatConfigService;

    @GetMapping("/scheme/list")
    public ResponseData typeList() {
        return ResponseData.success(CommonType.covertToList(ModelStatConfigSchemeEnum.class));
    }

    @GetMapping("/item-scheme/list")
    public ResponseData itemTypeList() {
        return ResponseData.success(CommonType.covertToList(ModelStatConfigItemSchemeEnum.class));
    }
    @PostMapping("/edit")
    public ResponseData edit(@RequestBody @Validated ModelStatConfigEditDTO dto) {
        modelStatConfigService.edit(dto);
        return success();
    }

    @GetMapping("/detail")
    public ResponseData detail(@RequestParam Integer modelId) {
        ModelStatConfigVO result = modelStatConfigService.detail(modelId);
        return success(result);
    }
    @GetMapping("/preview")
    public ResponseData preview() {
        ModelStatConfigPreviewVO result = modelStatConfigService.preview();
        return success(result);
    }
}
