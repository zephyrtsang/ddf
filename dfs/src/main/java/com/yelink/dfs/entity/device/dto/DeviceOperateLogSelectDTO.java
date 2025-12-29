package com.yelink.dfs.entity.device.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * 设备操作日志入参
 * @author shiqidi
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class DeviceOperateLogSelectDTO extends BaseSortPageDTO {

    /**
     * 设备id
     */
    private Integer deviceId;

    /**
     * 程序名称
     */
    private String appName;

    /**
     * 页面名称
     */
    private String pageName;

    /**
     * 操作对象
     */
    private String operateTarget;

    /**
     * 操作内容
     */
    private String operateContent;

    /**
     * 创建人
     */
    private String createBy;

    private Date startTime;

    private Date endTime;
}
