package com.yelink.dfs.entity.target.dto;

import com.yelink.dfs.entity.device.DeviceEntity;
import com.yelink.dfscommon.vo.ScreenTargetModelVo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author 设备参数监控dto
 * @Date 2021/6/1 11:47
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class DeviceTargetMonitorDTO {

    /**
     * 设备
     */
    private DeviceEntity deviceEntity;
    /**
     * 指标（参数）
     */
    private List<ScreenTargetModelVo> screenTargetModelVos;

}
