package com.yelink.dfs.open.v1.locationMachine.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
// import com.yelink.dfscommon.annotation.LogTag;
import com.yelink.oplog.annotation.OpLogField;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.Date;

/**
 * @author zengzhengfu
 * @Date 2020-12-03 11:13
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
public class AppFacResultDTO {

    private static final long serialVersionUID = 1L;

    /**
     * 工位id
     */
    @Schema(description = "工位id")
    @TableId(value = "fid", type = IdType.AUTO)
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    @NotBlank(message = "工位名称不能为空")
    @TableField(value = "fname")
    private String fname;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    @TableField(value = "cid")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    @TableField(value = "aid")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    @TableField(value = "gid")
    private Integer gid;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    @TableField(value = "production_line_id")
    private Integer productionLineId;

    /**
     * 生产线分支id
     */
    @Schema(description = "生产线分支id")
    @TableField(value = "subline_id")
    private Integer sublineId;

    /**
     * 产线上顺序
     */
    @Schema(description = "产线上顺序")
    @TableField(value = "line_order")
    private Integer lineOrder;

    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码")
    @TableField(value = "type_one_code")
    private Integer typeOneCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称")
    @TableField(value = "type_one_name")
    private String typeOneName;

    /**
     * 类型2编码
     */
    @Schema(description = "类型2编码")
    @TableField(value = "type_two_code")
    private Integer typeTwoCode;

    /**
     * 类型2名称
     */
    @Schema(description = "类型2名称")
    @TableField(value = "type_two_name")
    private String typeTwoName;

    /**
     * 根据类型确定，生产工位状态 0-停机 1-运行中 2-暂停 3-故障
     */
    @Schema(description = "生产工位状态 0-停机 1-运行中 2-暂停 3-故障")
    @TableField(value = "state")
    private Integer state;

    /**
     * 工位编号
     */
    @Schema(description = "工位编号")
    @TableField(value = "fcode")
    private String fcode;

    /**
     * 工位地址
     */
    @Schema(description = "工位地址")
    // @LogTag(name = "位置")
    @OpLogField(name = "位置")
    @TableField(value = "place")
    private String place;

    /**
     * 工位图片
     */
    @Schema(description = "工位图片")
    @TableField(value = "img")
    private String img;

    /**
     * 管理人真实姓名
     */
    @Schema(description = "管理人真实姓名")
    @TableField(value = "mag_nickname")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号")
    @TableField(value = "mag_name")
    // @LogTag(name = "负责人", bean = "sysUserServiceImpl", method = "getNicknameByUsername")
    @OpLogField(name = "负责人")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    @TableField(value = "mag_phone")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    // @LogTag(name = "备注")
    @OpLogField(name = "备注")
    @TableField(value = "remark")
    private String remark;

    /**
     * 经纬度
     */
    @Schema(description = "经纬度")
    @TableField(value = "location")
    private Object location;

    /**
     * 工位类型id
     */
    @Schema(description = "工位类型id")
    @TableField(value = "model_id")
    private Integer modelId;

    /**
     * 工位顺序(model表)
     */
    @Schema(description = "工位顺序")
    @TableField(value = "seq")
    private Integer seq;

    /**
     * 是否有告警
     */
    @Schema(description = "是否有告警")
    @TableField(value = "alarm")
    private boolean alarm;

    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @TableField(value = "create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @TableField(value = "update_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @TableField(value = "create_by")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    @TableField(value = "update_by")
    private String updateBy;

    /**
     * 0-不参与产线计数
     * 1-采集器 * 1
     * 2-采集器 * 包装系数
     */
    @Schema(description = "0-不参与产线计数,1-采集器 * 1,2-采集器 * 包装系数")
    @TableField(value = "is_check")
    private Integer isCheck;

    /**
     * 是否作为主计数工位
     */
    @Schema(description = "是否作为主计数工位")
    @TableField(value = "is_main")
    private Boolean isMain;

    /**
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    @TableField(value = "is_defective")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    @TableField(value = "is_input")
    private Boolean isInput;

    /**
     * 是否支持同时采集多个工单
     *
     */
    @Schema(description = "是否支持同时采集多个工单")
    @TableField(value = "is_cal_concurrently")
    private Boolean isCalConcurrently;

    /**
     * 条码合格状态校验
     */
    @Schema(description = "条码合格状态校验")
    @TableField(value="code_state_check")
    private Boolean codeStateCheck;

    /**
     * 控制校验级别：1-强、2-弱
     */
    @Schema(description = "控制校验级别：1-强、2-弱")
    @TableField(value = "network_status")
    private Integer networkStatus;

    /**
     * 工序别名(产线下最新投产的工单，关联的工艺工序中的工序别名)
     */
    @Schema(description = "工序名称")
    private String procedureName;

    /**
     * 工序别名(产线下最新投产的工单，关联的工艺工序中的工序别名)
     */
    @Schema(description = "工序别名")
    private String procedureAlias;

    public Integer getLineId() {
        return this.productionLineId;
    }

}
