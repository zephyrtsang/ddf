package com.yelink.dfs.entity.product.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author yangyang
 * @Description 附件文件对象
 * @Date 2021/12/5 16:05
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class CraftFileNewDTO {
    /**
     * 名称
     */
    private String name;
    /**
     * 文件名称
     */
    private String fileName;
    /**
     * 文件路径
     */
    private String filePath;
    /**
     * 文件类型
     */
    private String type;

    /**
     * 文件类型名称
     */
    private String typeName;
    
    /**
     * 备注
     */
    private String remark;
}
