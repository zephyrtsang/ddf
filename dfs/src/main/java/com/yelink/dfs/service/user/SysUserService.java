package com.yelink.dfs.service.user;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.yelink.dfs.entity.alarm.dto.UserVo;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.dto.ResetPasswordDTO;
import com.yelink.dfs.entity.user.dto.SysUserPrintSelectDTO;
import com.yelink.dfs.entity.user.dto.UserSelectDTO;
import com.yelink.dfs.open.v1.user.dto.SysUserDetailDTO;
import com.yelink.dfs.open.v1.user.dto.UserSelectOpenDTO;
import com.yelink.dfs.open.v1.user.vo.UserBindProductBasicUnitVO;
import com.yelink.dfs.open.v2.user.dto.UserQueryDTO;
import com.yelink.dfscommon.entity.dfs.barcode.PrintDTO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * @description:
 * @author: shuang
 * @time: 2020/4/15
 */
public interface SysUserService extends IService<SysUserEntity> {


    /**
     * 添加用户，并赋予用户角色信息
     *
     * @param sysUserEntity
     * @param roleIds
     * @param token
     */
    void add(SysUserEntity sysUserEntity, String roleIds, String handelName, String token);

    /**
     * 更新用户基本信息
     *
     * @param sysUserEntity
     */
    void update(SysUserEntity sysUserEntity, String token);

    /**
     * 更新实体类
     *
     * @param
     * @return
     */
    void updateEntity(SysUserEntity sysUserEntity);

    /**
     * 通过用户id禁用用户可用状态
     *
     * @param disOrEnable
     * @param id
     * @param updateBy
     */
    SysUserEntity updateDisableById(String disOrEnable, String id, String updateBy);

    /**
     * 根据用户id查询用户详细信息
     *
     * @param id
     * @return
     */
    SysUserEntity selectById(Integer id);

    /**
     * 根据 用户名查询用户信息以及角色信息
     *
     * @param username
     * @return
     */
    SysUserEntity selectRoleByUsername(String username);

    /**
     * 修改密码
     *
     * @param username
     * @param oldPassword
     * @param newPassword
     */
    SysUserEntity updatePassword(String username, String oldPassword, String newPassword);


    List<SysUserEntity> selectList();

    /**
     * 通过用户账号集合查询列表
     *
     * @param usernames
     * @return
     */
    List<SysUserEntity> selectByUsernames(String[] usernames);


    /**
     * 通过用户名查询用户名称
     *
     * @param username
     * @return
     */
    String getNicknameByUsername(String username);

    /**
     * 通过用户名查询用户名称
     *
     * @param usernames 用户名,不传查全部
     * @return Map<String, String>, key:用户名,value:用户昵称
     */
    Map<String, String> getUserNameNickMap(Collection<String> usernames);
    /**
     * 通过用户名查询用户对象
     *
     * @param usernames 用户名,不传查全部
     * @return Map<String, String>, key:用户名,value:用户昵称
     */
    Map<String, SysUserEntity> getUserMap(Collection<String> usernames);

    /**
     * 通过用户名查询用户名称
     *
     * @param usernames 用户名, 返空
     * @return Map<String, String>, key:用户名,value:用户昵称
     */
    Map<String, String> getUserNameNickMap2(Collection<String> usernames);

    /**
     * 通过多个用户名查询用户名称
     *
     * @param usernames
     * @return
     */
    String getNicknamesByUsernames(List<String> usernames);

    /**
     * 通过昵称查用户名
     *
     * @param nickname 昵称
     * @return 用户名
     */
    SysUserEntity getOneByNickname(String nickname);

    /**
     * 通过角色查询此角色绑定的用户列表
     *
     * @param roleCode
     * @param current
     * @param size
     * @return
     */
    Page<SysUserEntity> selectUserListByRoleCode(String roleCode, int current, int size);

    /**
     * 获取该用户的部门名称
     *
     * @param
     * @return
     */
    void getDepartmentName(SysUserEntity sysUserEntity);

    /**
     * 根据用户名进行查询当前用户信息厂区信息
     *
     * @param username
     * @return
     */
    SysUserEntity selectUserArea(String username);

    /**
     * 获取用户列表 模糊查询
     *
     * @param nickname
     * @param current
     * @param size
     * @return
     */
    Page<SysUserEntity> selectAllUser(String nickname, Integer current, Integer size);

    /**
     * 通过用户id列表查询用户
     *
     * @param ids
     * @return
     */
    List<SysUserEntity> selectListByIdList(List<Integer> ids);

    /**
     * 通过userName列表查询用户
     *
     * @param userNames
     * @return
     */
    List<SysUserEntity> getListByUserNames(Collection<String> userNames);

    /**
     * 通过userName列表查询用户
     *
     * @param nickNames
     * @return
     */
    List<SysUserEntity> getListByNickNames(List<String> nickNames);

    /**
     * 查询用户列表及其角色
     *
     * @return
     */
    List<UserVo> getListWithRole();


    /**
     * 根据用户名获取用户信息
     *
     * @param userName
     * @return
     */
    SysUserEntity selectByUsername(String userName);

    /**
     * 管理员重置用户密码
     *
     * @param thisUser         当前用户
     * @param resetPasswordDTO 密码重置DTO
     */
    void adminResetPassword(String thisUser, ResetPasswordDTO resetPasswordDTO);

    /**
     * 分页查询单位内所有未禁用用户基本信息以及角色信息
     *
     * @param userName
     * @param nickName
     * @param roleName
     * @param key
     * @param sort
     * @param page
     * @param mobile
     * @param email
     * @param jobNumber
     * @param post
     * @param departmentName
     * @param usernames
     * @param userIds
     * @return
     */
    Page<SysUserEntity> selectPageNotIncludeYelinkOncall(String userName, String nickName, String roleName, String key, String sort, Page<SysUserEntity> page, String mobile,
                                                         String email, String jobNumber, String post, String departmentName, List<String> usernames, String userState, List<String> roleNames, List<Integer> userIds);

    /**
     * 分页获取用户列表
     *
     * @param dto
     * @return
     */
    Page<SysUserEntity> getList(UserSelectOpenDTO dto);

    /**
     * 根据条件查详情
     *
     * @param dto
     * @return
     */
    SysUserEntity detailByConditions(SysUserDetailDTO dto);

    /**
     * 模糊查询用户列表
     *
     * @param nickname 昵称
     * @return 用户列表
     */
    List<SysUserEntity> listKeyword(String nickname);

    /**
     * 用户打印
     *
     * @param selectDTO 查询条件
     * @return
     */
    PrintDTO print(SysUserPrintSelectDTO selectDTO);

    /**
     * 查询临时用户
     *
     * @param userName
     * @return
     */
    SysUserEntity selectTempUser(String userName);

    /**
     * 获取用户信息
     *
     * @param
     * @return
     */
    SysUserEntity getUserById(Integer userId);

    Page<SysUserEntity> selectList(UserSelectDTO selectDTO);

    /**
     * 通过用户名查询用户签名
     *
     * @param username
     * @return
     */
    String getSignatureUrlByUsername(String username);

    /**
     * 通过用户名查询用户签名
     *
     * @param usernames 用户名,不传查全部
     * @return Map<String, String>, key:用户名,value:用户签名
     */
    Map<String, String> getSignatureUrlMap(List<String> usernames);

    SysUserEntity getUserByUsername(String inspector);

    /**
     * 新增-更新用户
     *
     * @param entity
     * @param handelName
     */
    void upsert(SysUserEntity entity, String handelName);

    /**
     * 获取用户角色关联的的生产基本单元列表
     *
     * @param username 用户名
     * @return
     */
    List<UserBindProductBasicUnitVO> getRoleBindProductBasicUnitList(String username);

    /**
     * 删除用户
     * tips: 该操作为软删除
     *
     * @param username 用户名
     * @return
     */
    void deleteUser(String username);

    /**
     * 查询用户列表
     * @param dto
     * @return
     */
    Page<SysUserEntity> getList2(UserQueryDTO dto);

    /**
     * 根据姓名查询所有匹配的用户名列表（支持重复姓名）
     *
     * @param nickname 姓名
     * @return 用户名列表
     */
    List<String> getUsernamesByNickname(String nickname);
}
