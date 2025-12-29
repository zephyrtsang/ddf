package com.yelink.dfs.entity.target.dto;

import com.yelink.dfscommon.constant.Constants;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author xiong
 * @Date 2021/6/1 11:47
 */
@Data
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class TargetImportDTO {

    /**
     * 导入指标唯一编码
     */
    private String uniqueCode;

    /**
     * 指标名
     */
    private String targetName;

    /**
     * 指标中文名
     */
    private String targetCnname;

    /**
     * 指标类型名称：IOT，自动，手动
     */
    private String typeName;

    public String getUniqueCode() {
        return targetName + Constants.CROSSBAR + typeName;
    }
}
