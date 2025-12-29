package com.yelink.dfs.entity.oplog;

import com.baomidou.mybatisplus.annotation.TableField;
import com.yelink.dfscommon.common.sort.BaseLimitCountPageDTO;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 操作日志查询DTO
 * 
 * @author yelink
 * @version 2.0.0
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "操作日志查询条件")
public class OpLogQueryDTO extends BaseLimitCountPageDTO {

    /**
     * id
     */
    @Schema(description = "id")
    private Integer id;

    /**
     * id
     */
    @Schema(description = "id")
    private List<Integer> ids;
//
//    /**
//     * 日志ID
//     */
//    @Schema(description = "日志ID（精确查询）")
//    private Long logId;
//
//    /**
//     * 日志ID
//     */
//    @Schema(description = "日志ID")
//    private List<Long> logIds;

    /**
     * 业务单元编码
     */
    @Schema(description = "业务单元编码")
    private String busUnitCode;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户名（模糊查询）")
    private String username;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户名")
    private List<String> usernames;

    /**
     * 操作用户名
     */
    @Schema(description = "操作用户姓名")
    private List<String> nicknames;

    /**
     * 业务模块
     */
    @Schema(description = "业务模块（如：工单管理、用户管理）")
    private String module;

    /**
     * 操作类型
     */
    @Schema(description = "操作类型（如：ADD、UPDATE、DELETE）")
    private String opType;

    /**
     * User-Agent
     */
    @Schema(description = "User-Agent")
    private String userAgent;

    /**
     * 操作对象ID
     */
    @Schema(description = "操作对象ID（精确查询）")
    private String objectId;

    /**
     * 操作对象类型
     */
    @Schema(description = "操作对象类型（如：生产工单、用户）")
    private String objectType;

    /**
     * 操作详情（模糊查询）
     */
    @Schema(description = "操作详情（模糊查询）")
    private String detail;

    /**
     * 批次ID
     */
    @Schema(description = "批次ID（批量操作查询）")
    private String batchId;

    /**
     * 请求ID
     */
    @Schema(description = "请求ID（链路追踪）")
    private String requestId;

    /**
     * 客户端IP
     */
    @Schema(description = "客户端IP（精确查询）")
    private String ip;

    /**
     * API端点
     */
    @Schema(description = "API端点（模糊查询）")
    private String apiEndpoint;

    /**
     * 执行状态
     */
    @Schema(description = "执行状态（1:成功 0:失败）")
    private Integer status;

    /**
     * 方法签名
     */
    @Schema(description = "方法签名（模糊查询）")
    private String methodSignature;

    /**
     * 设备类型
     */
    @Schema(description = "设备类型（PC/Mobile/Tablet）")
    private String device;

    /**
     * 操作系统
     */
    @Schema(description = "操作系统（Windows/Mac/Linux/iOS/Android）")
    private String os;

    /**
     * 浏览器
     */
    @Schema(description = "浏览器（Chrome/Firefox/Safari等）")
    private String browser;

    /**
     * 开始时间
     */
    @Schema(description = "操作时间--开始（格式：yyyy-MM-dd HH:mm:ss）")
    private String startTime;

    /**
     * 结束时间
     */
    @Schema(description = "操作时间--结束（格式：yyyy-MM-dd HH:mm:ss）")
    private String endTime;

    /**
     * 扩展字段1
     */
    @Schema(description = "扩展字段1")
    private String logExtendOne;

    /**
     * 扩展字段2
     */
    @Schema(description = "扩展字段2")
    private String logExtendTwo;

    /**
     * 扩展字段3
     */
    @Schema(description = "扩展字段3")
    private String logExtendThree;

    /**
     * 扩展字段4
     */
    @Schema(description = "扩展字段4")
    private String logExtendFour;

    /**
     * 扩展字段5
     */
    @Schema(description = "扩展字段5")
    private String logExtendFive;

    private String templateSheetName;
    private Integer templateId;

}

