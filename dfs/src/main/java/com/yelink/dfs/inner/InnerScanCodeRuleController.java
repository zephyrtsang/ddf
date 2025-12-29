package com.yelink.dfs.inner;

import com.yelink.dfs.service.code.ScanCodeRuleService;
import com.yelink.dfscommon.api.dfs.ScanCodeRuleInterface;
import com.yelink.dfscommon.dto.ScanCodeRuleGetDTO;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;

/**
 * 节点实现接口
 *
 * @author yejiarun
 * @Date 2022/05/07 12:01
 */
@Slf4j
@AllArgsConstructor
@RestController
public class InnerScanCodeRuleController implements ScanCodeRuleInterface {

    private ScanCodeRuleService scanCodeRuleService;


    /**
     * 获取解码逻辑
     *
     * @return
     */
    @Override
    public ResponseData getRule(ScanCodeRuleGetDTO scanCodeRuleGetDTO) {
        return ResponseData.success(scanCodeRuleService.getByCode(scanCodeRuleGetDTO));
    }

}
