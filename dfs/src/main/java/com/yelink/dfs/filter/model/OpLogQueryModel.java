package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.*;
import com.yelink.filter.orm.metadata.FieldType;

import java.util.Date;

/**
 * 操作日志查询模型
 * 对应表：dfs_oper_log
 *
 * @author cwp
 */
@OrmTable(name = "dfs_oper_log", alias = "oplog", modelName = QueryConstants.ModelNames.OP_LOG)
@NameSearch(
        searchFields = {"username", "module", "detail"},
        displayNameTemplate = "[{username}] {module} - {op_type}",
        enableCache = false
)
public class OpLogQueryModel {

    // ========== 基础信息字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Long id;

    @OrmField(type = FieldType.INTEGER, column = "log_id", string = "日志ID", searchable = true, sortable = true)
    private Long logId;

    @OrmField(type = FieldType.CHAR, column = "bus_unit_code", string = "业务单元编码", searchable = true, sortable = true)
    private String busUnitCode;

    @OrmField(type = FieldType.DATETIME, column = "operate_time", string = "操作时间", searchable = true, sortable = true)
    @SearchViewField
    private Date operateTime;

    // ========== 操作人信息 ==========

    @OrmField(type = FieldType.ONE2ONE, column = "username", string = "操作人账号", searchable = true, sortable = false)
    @One2One(joinCondition = "username=user_name")
    private UserQueryModel username;

    @OrmField(type = FieldType.ONE2ONE, string = "操作人", searchable = true, sortable = false)
    @One2One(joinCondition = "username=user_name")
    private UserQueryModel nickname;

    // ========== 操作信息 ==========

    @OrmField(type = FieldType.CHAR, column = "module", string = "功能模块", searchable = true, sortable = true)
    @SearchViewField
    private String module;

    @Selection(options = {
//            @Selection.Option(value = "登录", label = "登录"),
            @Selection.Option(value = "新增", label = "新增"),
            @Selection.Option(value = "更新", label = "更新"),
            @Selection.Option(value = "删除", label = "删除"),
//            @Selection.Option(value = "导入", label = "导入"),
//            @Selection.Option(value = "导出", label = "导出"),
            @Selection.Option(value = "回退", label = "回退"),
            @Selection.Option(value = "打印", label = "打印"),
//            @Selection.Option(value = "拆分", label = "拆分")
    })
    @OrmField(type = FieldType.SELECTION, column = "op_type", string = "操作类型", searchable = true, sortable = true)
    @SearchViewField
    private String opType;

    @OrmField(type = FieldType.CHAR, column = "object_id", string = "操作对象ID", searchable = true, sortable = true)
    private String objectId;

    @OrmField(type = FieldType.CHAR, column = "object_type", string = "操作对象类型", searchable = true, sortable = true)
    @SearchViewField
    private String objectType;

    @OrmField(type = FieldType.TEXT, column = "detail", string = "描述", searchable = true, sortable = false)
    @SearchViewField
    private String detail;

    // ========== 变更信息 ==========

    @OrmField(type = FieldType.TEXT, column = "old_values", string = "变更前数据", searchable = false, sortable = false)
    private String oldValues;

    @OrmField(type = FieldType.TEXT, column = "new_values", string = "变更后数据", searchable = false, sortable = false)
    private String newValues;

    @OrmField(type = FieldType.TEXT, column = "change_detail", string = "变更详情", searchable = true, sortable = false)
    private String changeDetail;

    // ========== 请求信息 ==========

    @OrmField(type = FieldType.CHAR, column = "batch_id", string = "批次ID", searchable = true, sortable = true)
    private String batchId;

    @OrmField(type = FieldType.CHAR, column = "request_id", string = "请求ID", searchable = true, sortable = true)
    private String requestId;

    @OrmField(type = FieldType.CHAR, column = "ip", string = "客户端IP", searchable = true, sortable = true)
    @SearchViewField
    private String ip;

    @OrmField(type = FieldType.TEXT, column = "user_agent", string = "User-Agent", searchable = true, sortable = false)
    private String userAgent;

    @OrmField(type = FieldType.CHAR, column = "api_endpoint", string = "API端点", searchable = true, sortable = true)
    private String apiEndpoint;

    // ========== 执行状态 ==========

    @Selection(options = {
            @Selection.Option(value = "1", label = "成功"),
            @Selection.Option(value = "0", label = "失败")
    })
    @OrmField(type = FieldType.SELECTION, column = "status", string = "执行状态", searchable = true, sortable = true)
    @SearchViewField
    private Integer status;

    @OrmField(type = FieldType.TEXT, column = "error_msg", string = "错误信息", searchable = true, sortable = false)
    private String errorMsg;

    @OrmField(type = FieldType.INTEGER, column = "cost_time", string = "执行耗时(ms)", searchable = true, sortable = true)
    private Integer costTime;

    @OrmField(type = FieldType.CHAR, column = "method_signature", string = "方法签名", searchable = true, sortable = true)
    private String methodSignature;

    // ========== 设备信息 ==========

    @Selection(options = {
            @Selection.Option(value = "PC", label = "PC"),
            @Selection.Option(value = "Mobile", label = "移动端"),
            @Selection.Option(value = "Tablet", label = "平板")
    })
    @OrmField(type = FieldType.SELECTION, column = "device", string = "设备类型", searchable = true, sortable = true)
    private String device;

    @OrmField(type = FieldType.CHAR, column = "os", string = "操作系统", searchable = true, sortable = true)
    private String os;

    @OrmField(type = FieldType.CHAR, column = "browser", string = "浏览器", searchable = true, sortable = true)
    private String browser;

    // ========== 扩展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "log_extend_one", string = "扩展字段1", searchable = true, sortable = true)
    private String logExtendOne;

    @OrmField(type = FieldType.CHAR, column = "log_extend_two", string = "扩展字段2", searchable = true, sortable = true)
    private String logExtendTwo;

    @OrmField(type = FieldType.CHAR, column = "log_extend_three", string = "扩展字段3", searchable = true, sortable = true)
    private String logExtendThree;

    @OrmField(type = FieldType.CHAR, column = "log_extend_four", string = "扩展字段4", searchable = true, sortable = true)
    private String logExtendFour;

    @OrmField(type = FieldType.CHAR, column = "log_extend_five", string = "扩展字段5", searchable = true, sortable = true)
    private String logExtendFive;

    // ========== 系统字段 ==========

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;
}

