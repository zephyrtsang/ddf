package com.yelink.dfs.entity.oplog;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;
import org.springframework.format.annotation.DateTimeFormat;

import java.io.Serializable;
import java.util.Date;

/**
 * 操作日志实体
 * 
 * @author yelink
 * @version 2.0.0
 */
@Data
@Builder
@ToString
@AllArgsConstructor
@NoArgsConstructor
@TableName("dfs_oper_log")
public class OpLogEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 自增主键
     */
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 全局唯一日志ID（Snowflake生成）
     */
    @TableField("log_id")
    private Long logId;

    /**
     * 业务单元编码
     */
    @TableField("bus_unit_code")
    private String busUnitCode;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @TableField("operate_time")
    private Date operateTime;

    /**
     * 操作用户名
     */
    @TableField("username")
    private String username;

    /**
     * 操作用户名姓名
     */
    @TableField(exist = false)
    private String nickname;

    /**
     * 业务模块
     */
    @TableField("module")
    private String module;

    /**
     * 操作类型
     */
    @TableField("op_type")
    private String opType;

    /**
     * 操作对象ID
     */
    @TableField("object_id")
    private String objectId;

    /**
     * 操作对象类型
     */
    @TableField("object_type")
    private String objectType;

    /**
     * 操作详情
     */
    @TableField("detail")
    private String detail;

    /**
     * 变更前数据
     */
    @TableField("old_values")
    private String oldValues;

    /**
     * 变更后数据
     */
    @TableField("new_values")
    private String newValues;

    /**
     * 变更详情
     */
    @TableField("change_detail")
    private String changeDetail;

    /**
     * 批次ID
     */
    @TableField("batch_id")
    private String batchId;

    /**
     * 请求ID
     */
    @TableField("request_id")
    private String requestId;

    /**
     * 客户端IP
     */
    @TableField("ip")
    private String ip;

    /**
     * User-Agent
     */
    @TableField("user_agent")
    private String userAgent;

    /**
     * API端点
     */
    @TableField("api_endpoint")
    private String apiEndpoint;

    /**
     * 执行状态
     */
    @TableField("status")
    private Integer status;

    @TableField(exist = false)
    private String statusName;

    public String getStatusName() {
        return status == 1 ? "成功" : "失败";
    }

    /**
     * 错误信息
     */
    @TableField("error_msg")
    private String errorMsg;

    /**
     * 执行耗时
     */
    @TableField("cost_time")
    private Integer costTime;

    /**
     * 方法签名
     */
    @TableField("method_signature")
    private String methodSignature;

    /**
     * 请求参数
     */
    @TableField("request_params")
    private String requestParams;

    /**
     * 响应结果
     */
    @TableField("response_result")
    private String responseResult;

    /**
     * 扩展字段1
     */
    @TableField("log_extend_one")
    private String logExtendOne;

    /**
     * 扩展字段2
     */
    @TableField("log_extend_two")
    private String logExtendTwo;

    /**
     * 扩展字段3
     */
    @TableField("log_extend_three")
    private String logExtendThree;

    /**
     * 扩展字段4
     */
    @TableField("log_extend_four")
    private String logExtendFour;

    /**
     * 扩展字段5
     */
    @TableField("log_extend_five")
    private String logExtendFive;

    /**
     * 设备信息
     */
    @TableField("device")
    private String device;

    /**
     * 操作系统
     */
    @TableField("os")
    private String os;

    /**
     * 浏览器
     */
    @TableField("browser")
    private String browser;

    /**
     * 创建时间
     */
    @TableField("create_time")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private Date createTime;
}

