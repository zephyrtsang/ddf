package com.yelink.dfs.controller.target;

import com.yelink.dfs.entity.target.TargetThresholdEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.yelink.dfscommon.pojo.ResponseData.success;

/**
 * @author idea
 */
@RestController
@RequestMapping("/v1/open/extra-interface")
public class TargetExtraInterfaceController {


    @PostMapping("/target-url-test")
    public ResponseData postTrue(@RequestBody TargetThresholdEntity threshold) {
        return success(threshold.getRemark());
    }


}
