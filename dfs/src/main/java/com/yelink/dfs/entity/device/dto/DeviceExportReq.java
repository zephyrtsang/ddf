package com.yelink.dfs.entity.device.dto;

import com.yelink.dfs.open.v2.model.dto.DeviceQueryDTO;
import lombok.Data;

/**
 * @author xuxinyu
 * @date 2025/10/22 9:21
 */
@Data
public class DeviceExportReq extends DeviceQueryDTO {

    /**
     * 导出模板的id
     */
    private Integer templateId;
}
