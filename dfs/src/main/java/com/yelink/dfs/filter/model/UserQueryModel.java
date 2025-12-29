package com.yelink.dfs.filter.model;

import com.yelink.dfs.constant.domain.QueryConstants;
import com.yelink.filter.orm.annotations.FieldConfigMapping;
import com.yelink.filter.orm.annotations.Many2Many;
import com.yelink.filter.orm.annotations.NameSearch;
import com.yelink.filter.orm.annotations.OrmField;
import com.yelink.filter.orm.annotations.OrmTable;
import com.yelink.filter.orm.annotations.SearchViewField;
import com.yelink.filter.orm.annotations.Selection;
import com.yelink.filter.orm.metadata.FieldType;

/**
 * 用户查询模型，定义可筛选的字段
 * 对应数据库视图：sys_users
 *
 * @author cwp
 * @date 2025/8/20 11:03
 */
@OrmTable(name = "sys_users", alias = "user", modelName = QueryConstants.ModelNames.USER)
@FieldConfigMapping(fullPathCode = "user.list")
@NameSearch(
        searchFields = {"user_name", "nick_name"},
        recName = "user_name",
        displayNameTemplate = "[{user_name}] {nick_name}",
        enableCache = true,
        cacheExpiry = 600
)
public class UserQueryModel {

    // ========== 用户基础信息 ==========

    @OrmField(type = FieldType.INTEGER, column = "id", string = "用户主键", searchable = false, sortable = true, primaryKey = true)
    private Integer id;

    @OrmField(type = FieldType.CHAR, column = "user_name", string = "用户", searchable = true, sortable = true)
    @SearchViewField
    private String userName;

    @OrmField(type = FieldType.CHAR, column = "nick_name", string = "姓名", searchable = true, sortable = true)
    @SearchViewField
    private String nickName;

    @Selection(options = {
            @Selection.Option(value = "1", label = "女"),
            @Selection.Option(value = "2", label = "男")
    })
    @OrmField(type = FieldType.SELECTION, column = "sex", string = "性别", searchable = true, sortable = true)
    private Integer sex;

    // 角色字段
    @OrmField(type = FieldType.MANY2MANY, string = "角色", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "sys_user_role",
            middleTableAlias = "userRole",
            leftJoinCondition = "id=user_id",
            rightJoinCondition = "role_id=id")
    private RoleQueryModel role;

    @OrmField(type = FieldType.CHAR, column = "mobile", string = "手机号", searchable = true, sortable = true)
    @SearchViewField
    private String mobile;

    @OrmField(type = FieldType.CHAR, column = "job_number", string = "工号", searchable = true, sortable = true)
    @SearchViewField
    private String jobNumber;

    @OrmField(type = FieldType.MANY2MANY, string = "部门", searchable = true, sortable = false)
    @SearchViewField
    @Many2Many(middleTable = "sys_department_user",
            middleTableAlias = "departmentUser",
            leftJoinCondition = "id=user_id",
            rightJoinCondition = "department_id=department_id")
    private DepartmentQueryModel department;

    @Selection(options = {
            @Selection.Option(value = "enable", label = "已启用"),
            @Selection.Option(value = "disable", label = "已禁用")
    })
    @OrmField(type = FieldType.SELECTION, column = "enabled", string = "账号状态", searchable = true, sortable = true)
    private String enabled;

    @OrmField(type = FieldType.CHAR, column = "email", string = "邮箱", searchable = true, sortable = true)
    private String email;
//
//    @OrmField(type = FieldType.CHAR, column = "id_card", string = "身份证", searchable = true, sortable = true)
//    private String idCard;
//
//
//
//    @OrmField(type = FieldType.INTEGER, column = "comp_id", string = "公司id", searchable = true, sortable = true)
//    private Integer compId;
//
//    @OrmField(type = FieldType.CHAR, column = "bind_range", string = "用户绑定范围,比如网格员该字段初始为 公司id. 区域id  绑定网格后为  公司id. 区域id. 网格id", searchable = true, sortable = false)
//    private String bindRange;
//
//    @OrmField(type = FieldType.CHAR, column = "unit_name", string = "所属上级单位名称：单位、区域、网格、场所", searchable = true, sortable = true)
//    @SearchViewField
//    private String unitName;
//
//
//    @OrmField(type = FieldType.INTEGER, column = "age", string = "年龄", searchable = true, sortable = true)
//    private Integer age;
//
//    @Selection(options = {
//        @Selection.Option(value = "1", label = "初级"),
//        @Selection.Option(value = "2", label = "中级"),
//        @Selection.Option(value = "3", label = "高级")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "skill_level", string = "技能等级", searchable = true, sortable = true)
//    private Integer skillLevel;
//
//    @OrmField(type = FieldType.CHAR, column = "wechat", string = "微信号", searchable = true, sortable = true)
//    private String wechat;
//
//    @OrmField(type = FieldType.CHAR, column = "post", string = "职务", searchable = true, sortable = true)
//    private String post;
//
//    @OrmField(type = FieldType.DATE, column = "entry_date", string = "入职日期", searchable = true, sortable = true)
//    private Date entryDate;
//
    // ========== 账号状态信息 ==========
//
//    @Selection(options = {
//        @Selection.Option(value = "true", label = "未过期"),
//        @Selection.Option(value = "false", label = "已过期")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "account_non_expired", string = "账号是否过期", searchable = true, sortable = true)
//    private Boolean accountNonExpired;
//
//    @Selection(options = {
//        @Selection.Option(value = "true", label = "未过期"),
//        @Selection.Option(value = "false", label = "已过期")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "credentials_non_expired", string = "密码是否过期", searchable = true, sortable = true)
//    private Boolean credentialsNonExpired;
//
//    @Selection(options = {
//        @Selection.Option(value = "true", label = "未锁定"),
//        @Selection.Option(value = "false", label = "已锁定")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "account_non_locked", string = "账号是否锁定", searchable = true, sortable = true)
//    private Boolean accountNonLocked;
//
    // ========== 扩展信息 ==========
//
//    @OrmField(type = FieldType.CHAR, column = "function_code", string = "职能编号", searchable = true, sortable = true)
//    private String functionCode;
//
//    @OrmField(type = FieldType.CHAR, column = "im_user_name", string = "IM用户名", searchable = true, sortable = true)
//    private String imUserName;
//
//    @Selection(options = {
//        @Selection.Option(value = "true", label = "是"),
//        @Selection.Option(value = "false", label = "否")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "creat_by_jz", string = "是否精制创建", searchable = true, sortable = true)
//    private Boolean creatByJz;
//
//    @Selection(options = {
//        @Selection.Option(value = "true", label = "已删除"),
//        @Selection.Option(value = "false", label = "未删除")
//    })
//    @OrmField(type = FieldType.SELECTION, column = "is_delete", string = "是否软删除", searchable = true, sortable = true)
//    private Boolean isDelete;

}
