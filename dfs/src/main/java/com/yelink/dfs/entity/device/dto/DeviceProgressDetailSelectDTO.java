package com.yelink.dfs.entity.device.dto;

import com.yelink.dfscommon.common.sort.BaseSortPageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

/**
 * 单品的设备加工参数 查询入参
 * @author idea
 */
@Data
@ToString
@EqualsAndHashCode(callSuper = true)
public class DeviceProgressDetailSelectDTO extends BaseSortPageDTO {

  private String id;

}
