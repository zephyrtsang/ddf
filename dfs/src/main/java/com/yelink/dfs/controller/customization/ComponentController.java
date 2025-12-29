package com.yelink.dfs.controller.customization;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.customization.CustomComponentConfigEntity;
import com.yelink.dfs.service.customization.CustomComponentConfigService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 定制化组件接口
 *
 * @author huangxiaocheng
 */
@Slf4j
@RestController
@AllArgsConstructor
@RequestMapping("/customization")
public class ComponentController extends BaseController {

    private CustomComponentConfigService customComponentConfigService;

    /**
     * 获取组件名字
     *
     * @param locationMarkerName 位置标识，必传
     * @param fid
     * @return
     */
    @GetMapping("/component/name/get")
    public ResponseData getComponent(@RequestParam(value = "locationMarkerName") String locationMarkerName,
                                     @RequestParam(value = "fid", required = false) Integer fid) {
        return success(customComponentConfigService.getComponent(locationMarkerName, fid));
    }

    /**
     * 根据位置标识获取组件列表
     *
     * @param locationMarkerName 位置标识，必传
     * @return
     */
    @GetMapping("/component/name/list")
    public ResponseData listComponent(@RequestParam(value = "locationMarkerName") String locationMarkerName) {
        LambdaQueryWrapper<CustomComponentConfigEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(CustomComponentConfigEntity::getLocationMarkerName,locationMarkerName);
        return success(customComponentConfigService.list(lambdaQueryWrapper));
    }
}
