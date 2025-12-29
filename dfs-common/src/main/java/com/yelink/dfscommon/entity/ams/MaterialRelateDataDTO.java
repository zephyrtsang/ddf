package com.yelink.dfscommon.entity.ams;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author zhuang
 * @description 物料关联的数据对象
 * @Date 2021/4/23
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class MaterialRelateDataDTO {
    private Integer state;
    private String stateName;
    private String number;
    private String type;
    private String materialCode;
}
