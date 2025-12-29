package com.yelink.dfs.forwardController;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfscommon.api.qms.InspectionSchemeInterface;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @description: qms接口转发
 * @author: yejiarun
 * @time: 2020/12/10
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/forward/qms")
public class QmsController extends BaseController {

    private InspectionSchemeInterface inspectionSchemeInterface;

    /**
     * 获取保质期单位列表
     *
     * @return
     */
    @GetMapping("/unit/list")
    public ResponseData getComparatorList() {
        return success();
//        ResponseData responseData = inspectionSchemeInterface.getComparatorList();
//        if (responseData == null) {
//            return success();
//        }
//        return responseData;
    }


    /**
     * 获取所有生效的检验方案
     *
     * @return
     */
    @GetMapping("/released/list")
    public ResponseData getReleasedSchemeList() {
        return success();
//        ResponseData responseData = inspectionSchemeInterface.getReleasedSchemeList();
//        if (responseData == null) {
//            return success();
//        }
//        return responseData;
    }

    /**
     * 获取所有生效和创建状态的检验方案
     *
     * @return
     */
    @GetMapping("/released/and/create/list")
    public ResponseData getReleasedAndCreateSchemeList() {
        return success();
//        ResponseData responseData = inspectionSchemeInterface.getReleasedAndCreateSchemeList(null);
//        if (responseData == null) {
//            return success();
//        }
//        return responseData;
    }

}
