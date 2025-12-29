package com.yelink.dfs.entity.screen.dto;
import com.yelink.dfs.entity.screen.ComponentEntity;
import com.yelink.dfs.entity.screen.ScreenComponentEntity;
import com.yelink.dfs.entity.screen.ScreenDeviceTagEntity;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @author yijx
 * @description: 大屏组件的返回字段
 * @time 2021/10/23
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ScreenComponentDTO {
    /**
     * 大屏对象
     */
    private ScreenComponentEntity screenComponentEntity;
    /**
     * 组件集合
     */
    List<ComponentEntity> list;
    /**
     * 关联设备集合
     */
    List<String> macs;

    /**
     * tag集合
     */
    List<ScreenDeviceTagEntity> deviceTagEntities;


}
