package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.device.DevicesStateEnum;
import com.yelink.dfs.constant.device.DevicesUseStateEnum;
import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.DynamicSelection;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.Many2One;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.One2One;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;
import com.yelink.filter.orm.metadata.SelectionOption;

import java.util.Date;
import java.util.List;

/**
 * 角色查询模型，定义可筛选的字段
 * 对应数据库视图：sys_roles
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "dfs_device", alias = "device", modelName = QueryConstants.ModelNames.DEVICE)
@FieldConfigMapping(fullPathCode = "device.list")
@NameSearch(
        searchFields = {"device_name"},
        recName = "device_name",
        displayNameTemplate = "[{device_code}] {device_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class DeviceQueryModel {

    // ========== 主表字段 ==========
    @OrmField(type = FieldType.INTEGER, column = "device_id", string = "主键", searchable = false, sortable = true, primaryKey = true)
    private Integer deviceId;
    
    @OrmField(type = FieldType.CHAR, column = "device_code", string = "设备编号", searchable = true, sortable = true)
    @SearchViewField
    private String deviceCode;

    @OrmField(type = FieldType.CHAR, column = "device_name", string = "设施名称", searchable = true, sortable = true)
    @SearchViewField
    private String deviceName;

    @Selection(enumClass = DevicesStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "state", string = "状态", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "state", moduleCode = "baseField")
    private Integer state;

    @Selection(enumClass = DevicesUseStateEnum.class)
    @OrmField(type = FieldType.SELECTION, column = "use_state", string = "使用状态", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "useStateName", moduleCode = "baseField")
    private Integer useState;


    @OrmField(type = FieldType.DATETIME, column = "state_update_time", string = "状态更新时间", searchable = true, sortable = true)
    private Date stateUpdateTime;

    @OrmField(type = FieldType.INTEGER, column = "type_code", string = "设备分类编码", searchable = true, sortable = true)
    private Integer typeCode;

    @OrmField(type = FieldType.CHAR, column = "type_name", string = "设备分类名称", searchable = true, sortable = true)
    @SearchViewField
    @FieldConfigMapping(fieldCode = "typeName", moduleCode = "baseField")
    private String typeName;

    @OrmField(type = FieldType.CHAR, column = "sort", string = "设备类型", searchable = true, sortable = true)
    private String sort;

    @DynamicSelection(
            provider = "modelProvider",
            parameters = {
                    "type=device"
            },
            enableCache = true,
            cacheExpiry = 600,
            cacheKeyPrefix = "deviceModel"
    )
    @OrmField(type = FieldType.DYNAMIC_SELECTION, column = "model_id", string = "设备模型", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "modelName")
    private List<SelectionOption> modelId;

    // ========== 组织架构相关字段 ==========

    @OrmField(type = FieldType.INTEGER, column = "cid", string = "公司ID", searchable = true, sortable = true)
    private Integer cid;

    @OrmField(type = FieldType.INTEGER, column = "aid", string = "厂区ID", searchable = true, sortable = true)
    private Integer aid;

    @OrmField(type = FieldType.INTEGER, column = "gid", string = "车间ID", searchable = true, sortable = true)
    private Integer gid;

    @OrmField(type = FieldType.INTEGER, column = "fid", string = "工位ID", searchable = true, sortable = true)
    private Integer fid;

    @OrmField(type = FieldType.INTEGER, column = "production_line_id", string = "生产线ID", searchable = true, sortable = true)
    private Integer productionLineId;

    // ========== 位置和图片相关字段 ==========

    @OrmField(type = FieldType.CHAR, column = "place", string = "设备地址", searchable = true, sortable = true)
    private String place;

    @OrmField(type = FieldType.CHAR, column = "img", string = "设备图片", searchable = true, sortable = false)
    private String img;

    @OrmField(type = FieldType.CHAR, column = "model_img", string = "模型图片", searchable = true, sortable = false)
    private String modelImg;

    @OrmField(type = FieldType.CHAR, column = "simulation_img", string = "仿真图", searchable = true, sortable = false)
    private String simulationImg;

    // ========== 管理人员相关字段 ==========

//    @OrmField(type = FieldType.CHAR, column = "mag_employee_id", string = "负责人员工ID", searchable = true, sortable = true)
//    private String magEmployeeId;


//    @OrmField(type = FieldType.CHAR, column = "mag_nickname", string = "管理人真实姓名", searchable = true, sortable = true)
//    private String magNickname;
//
//    @OrmField(type = FieldType.CHAR, column = "mag_name", string = "管理人账号", searchable = true, sortable = true)
//    private String magName;

//    @OrmField(type = FieldType.ONE2ONE, column = "mag_name", string = "管理人", searchable = true, sortable = false)
//    @One2One(joinCondition = "mag_name=user_name")
//    private UserQueryModel magName;

    @OrmField(type = FieldType.ONE2ONE, column = "mag_name", string = "设备负责人", searchable = true, sortable = false)
    @Many2One(joinCondition = "mag_name=user_name")
    @FieldConfigMapping(fieldCode = "magNickname", moduleCode = "baseField")
    private UserQueryModel magName;

    @OrmField(type = FieldType.ONE2ONE, column = "maintainer", string = "设备维护人", searchable = true, sortable = false)
    @Many2One(joinCondition = "maintainer=user_name")
    @FieldConfigMapping(fieldCode = "maintainerName", moduleCode = "baseField")
    private UserQueryModel maintainer;

    @OrmField(type = FieldType.CHAR, column = "mag_phone", string = "管理人手机号码", searchable = true, sortable = true)
    private String magPhone;


    // ========== 扩展字段 ==========

    @OrmField(type = FieldType.CHAR, column = "device_extend_one", string = "扩展字段1", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendOne")
    private String deviceExtendOne;

    @OrmField(type = FieldType.CHAR, column = "device_extend_two", string = "扩展字段2", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendTwo")
    private String deviceExtendTwo;

    @OrmField(type = FieldType.CHAR, column = "device_extend_three", string = "扩展字段3", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendThree")
    private String deviceExtendThree;

    @OrmField(type = FieldType.CHAR, column = "device_extend_four", string = "扩展字段4", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendFour")
    private String deviceExtendFour;

    @OrmField(type = FieldType.CHAR, column = "device_extend_five", string = "扩展字段5", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendFive")
    private String deviceExtendFive;

    @OrmField(type = FieldType.CHAR, column = "device_extend_six", string = "扩展字段6", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendSix")
    private String deviceExtendSix;

    @OrmField(type = FieldType.CHAR, column = "device_extend_seven", string = "扩展字段7", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendSeven")
    private String deviceExtendSeven;

    @OrmField(type = FieldType.CHAR, column = "device_extend_eight", string = "扩展字段8", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendEight")
    private String deviceExtendEight;

    @OrmField(type = FieldType.CHAR, column = "device_extend_nine", string = "扩展字段9", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendNine")
    private String deviceExtendNine;

    @OrmField(type = FieldType.CHAR, column = "device_extend_ten", string = "扩展字段10", searchable = true, sortable = true)
    @FieldConfigMapping(fieldCode = "deviceExtendTen")
    private String deviceExtendTen;

    // ========== 基础字段 ==========

    @OrmField(type = FieldType.CHAR, column = "remark", string = "备注信息", searchable = true, sortable = true)
    private String remark;

    @OrmField(type = FieldType.CHAR, column = "brand_model", string = "品牌型号", searchable = true, sortable = true)
    private String brandModel;

    @OrmField(type = FieldType.CHAR, column = "supplier", string = "供应商", searchable = true, sortable = true)
    private String supplier;

    @OrmField(type = FieldType.DATETIME, column = "create_time", string = "创建时间", searchable = true, sortable = true)
    private Date createTime;

    @OrmField(type = FieldType.DATETIME, column = "update_time", string = "更新时间", searchable = true, sortable = true)
    private Date updateTime;

    @OrmField(type = FieldType.ONE2ONE, column = "create_by", string = "创建人", searchable = true, sortable = false)
    @Many2One(joinCondition = "create_by=user_name")
    @FieldConfigMapping(fieldCode = "createByName")
    private UserQueryModel createBy;

    @OrmField(type = FieldType.ONE2ONE, column = "update_by", string = "修改人", searchable = true, sortable = false)
    @Many2One(joinCondition = "update_by=user_name")
    @FieldConfigMapping(fieldCode = "updateByName")
    private UserQueryModel updateBy;

    // ========== 关联查询模型 ==========

    @OrmField(type = FieldType.ONE2ONE, string = "制造单元", searchable = true, sortable = false)
    @Many2One(joinCondition = "production_line_id=production_line_id")
    private LineQueryModel line;

}
