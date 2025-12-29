package com.yelink.dfs.open.v1.shift.dto;

import cn.hutool.json.JSONUtil;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.yelink.dfs.entity.shift.ShiftEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

/**
 * @author shiqidi
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ShiftVO {


    @Schema(description = "主键")
    private Integer id;


    @Schema(description = "班次类型")
    private String shiftType;


    @Schema(description = "上班时间")
    private String workTime;


    @Schema(description = "休息时间")
    private String breakTime;


    @Schema(description = "上班时长")
    private Double workDuration;


    @Schema(description = "休息时长")
    private Double breakDuration;


    @Schema(description = "上班时间集合")
    private List<InnerTimeZoneDTO> workTimeList;


    @Schema(description = "休息时间集合")
    private List<InnerTimeZoneDTO> breakTimeList;


    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;


    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;


    @Schema(description = "创建人")
    private String createBy;


    @Schema(description = "更新人")
    private String updateBy;



    @Data
    private static class InnerTimeZoneDTO {

        @Schema(description = "开始时间")
        private String startDate;


        @Schema(description = "结束时间")
        private String endDate;
    }

    public static ShiftVO convertToDto(ShiftEntity entity) {
        return JSONUtil.toBean(JSONUtil.toJsonStr(entity), ShiftVO.class);
    }

}
