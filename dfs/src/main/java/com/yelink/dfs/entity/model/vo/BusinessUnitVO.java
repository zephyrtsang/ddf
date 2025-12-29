package com.yelink.dfs.entity.model.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.constant.model.BusinessUnitStateEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;
import java.util.Optional;

/**
 * @author idea
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class BusinessUnitVO {


    /**
     * id
     */
    private Integer id;

    /**
     * 编码
     */
    private String code;

    /**
     * 名称
     */
    private String name;


    /**
     * 状态
     */
    private BusinessUnitStateEnum state;
    public String getStateName() {
        return Optional.ofNullable(state).map(BusinessUnitStateEnum::getName).orElse(null);
    }

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    private String createBy;
    private String createByName;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;
    private String updateByName;

}
