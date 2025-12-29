package com.yelink.dfscommon.entity.dfs;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @description: 文件实体类
 * @author: zengfu
 * @create: 2020-06-13 10:41
 **/
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
@Builder
public class UploadEntity {

    /**
     * id
     */
    private String id;

    /**
     * 图片地址
     */
    private String url;

    /**
     * 是否被引用
     */
    private Boolean isUsed;

    /**
     * 备注
     */
    private String remark;

    /**
     * 创建人
     */
    private String createBy;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 获取改数据的key，便于前端自定义
     */
    private String imageCode;
}
