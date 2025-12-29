package com.yelink.dfs.open.v2.model.vo;

import com.baomidou.mybatisplus.annotation.TableField;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.ToString;

import java.util.Date;
import java.util.List;



/**
 * @author idea
 */
@Data
@ToString
public class FacilitiesVO {


    @Schema(description = "工位id")
    private Integer fid;

    /**
     * 工位名称
     */
    @Schema(description = "工位名称")
    private String fname;

    /**
     * 单位id
     */
    @Schema(description = "单位id")
    private Integer cid;

    /**
     * 厂区id
     */
    @Schema(description = "厂区id")
    private Integer aid;

    /**
     * 车间id
     */
    @Schema(description = "车间id")
    private Integer gid;

    /**
     * 生产线id
     */
    @Schema(description = "生产线id")
    private Integer productionLineId;

    /**
     * 生产线分支id
     */
    @Schema(description = "生产线分支id")
    private Integer sublineId;


    /**
     * 类型1编码
     */
    @Schema(description = "类型1编码")
    private Integer typeOneCode;

    /**
     * 类型1名称
     */
    @Schema(description = "类型1名称")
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
    private String typeTwoName;

    /**
     * 根据类型确定，生产工位状态 0-停机 1-运行中 2-暂停 3-故障
     */
    @Schema(description = "生产工位状态 0-停机 1-运行中 2-暂停 3-故障")
    private Integer state;


    /**
     * 工位编号
     */
    @Schema(description = "工位编号")
    private String fcode;


    /**
     * 工位地址
     */
    @Schema(description = "工位地址")
    private String place;

    /**
     * 工位图片
     */
    @Schema(description = "工位图片")
    private String img;

    /**
     * 管理人昵称
     */
    @Schema(description = "管理人昵称")
    private String magNickname;

    /**
     * 管理人账号
     */
    @Schema(description = "管理人账号")
    private String magName;

    /**
     * 管理人手机号码
     */
    @Schema(description = "管理人手机号码")
    private String magPhone;

    /**
     * 备注信息
     */
    @Schema(description = "备注信息")
    private String remark;

    /**
     * 经纬度
     */
    @Schema(description = "经纬度")
    private Object location;

    /**
     * 工位类型id
     */
    @Schema(description = "工位类型id")
    private Integer modelId;

    /**
     * 工位顺序(model表)
     */
    @Schema(description = "工位顺序")
    private Integer seq;


    /**
     * 创建时间
     */
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;

    /**
     * 更新时间
     */
    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /**
     * 创建人
     */
    @Schema(description = "创建人")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private String createBy;

    /**
     * 更新人
     */
    @Schema(description = "更新人")
    private String updateBy;

    /**
     * 0-不参与产线计数
     * 1-采集器 * 1
     * 2-采集器 * 包装系数
     */
    @Schema(description = "0-不参与产线计数,1-采集器 * 1,2-采集器 * 包装系数")
    private Integer isCheck;

    /**
     * 是否作为主计数工位
     */
    @Schema(description = "是否作为主计数工位")
    private Boolean isMain;

    /**
     * 是否作为不合格检测设备
     */
    @Schema(description = "是否作为不合格检测设备")
    private Boolean isDefective;

    /**
     * 是否计算产线投入量
     */
    @Schema(description = "是否计算产线投入量")
    private Boolean isInput;

    /**
     * 是否支持同时采集多个工单
     *
     */
    @Schema(description = "是否支持同时采集多个工单")
    private Boolean isCalConcurrently;


    /**
     * 条码合格状态校验
     */
    @Schema(description = "条码合格状态校验")
    private Boolean codeStateCheck;


    /**
     * 厂区名称
     */
    @Schema(description = "厂区名称")
    private String aname;
    /**
     * 车间名称
     */
    @Schema(description = "车间名称")
    private String gname;
    /**
     * 产线编码
     */
    @Schema(description = "产线编码")
    private String productLineCode;
    /**
     * 产线名称
     */
    @Schema(description = "产线名称")
    private String linename;

    /**
     * 模型code
     */
    @Schema(description = "模型code")
    private String modelCode;

    /**
     * 工位类型名称
     */
    @Schema(description = "工位类型名称")
    private String modelName;

    /**
     * 控制校验级别：1-强、2-弱
     */
    @Schema(description = "控制校验级别：1-强、2-弱")
    private Integer networkStatus;

    /**
     * 控制校验级别名称
     */
    @Schema(description = "控制校验级别：1-强、2-弱")
    private String networkStatusName;


    /**
     * 质检工位选择的质检方案
     */
    @Schema(description = "质检工位选择的质检方案")
    private Integer defectSchemeId;


    /**
     * 维修工位选择的维修方案
     */
    @Schema(description = "维修工位选择的维修方案")
    private Integer maintainSchemeId;

    /**
     * 工位员工
     */
    @Schema(description = "工位员工")
    private List<FacilitiesUserVO> facUser;

}
