package com.yelink.dfs.service.impl.user;

import cn.hutool.core.util.RandomUtil;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.alibaba.fastjson.JSONObject;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.user.EmployeeEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.user.DepartmentEntity;
import com.yelink.dfs.entity.user.SysRoleEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.dto.DepartmentImportDTO;
import com.yelink.dfs.entity.user.dto.UserImportDTO;
import com.yelink.dfscommon.constant.dfs.EnabledEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.user.DepartmentService;
import com.yelink.dfs.service.user.SysRoleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.user.UserInfoService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.EasyExcelDataDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.PathUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.FileUtils;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * @description: 用户、角色、权限逻辑实现类
 * @author: shuang
 * @time: 2022/10/21
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserInfoServiceImpl implements UserInfoService {

    private final SysUserService sysUserService;
    protected final RedisTemplate<String, Object> redisTemplate;
    private final SysRoleService roleService;
    private final DepartmentService departmentService;
    private final ImportDataRecordService importDataRecordService;
    private final ImportProgressService importProgressService;

    @Async
    @Override
    public void importUserData(InputStream inputStream, String fileName, String importUserName, Integer compId, String token, String importProgressKey) {
//        String importProgressKey = RedisKeyPrefix.USER_IMPORT_PROGRESS + importUserName;
        String lockKey = RedisKeyPrefix.USER_IMPORT_LOCK + importUserName;
        //初始化锁 + 进度
        importProgressService.initLockProgress(lockKey, importProgressKey);
        File templateFile = null;
        try {
            // 将上传的文件保存到临时文件,方便后面多次读取
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileOutputStream fileOutputStream = new FileOutputStream(templateFile);
            IOUtils.copy(inputStream, fileOutputStream);
            fileOutputStream.close();
            inputStream.close();
            // 列表sheet的顺序不能更改,工艺模板没有工序用料sheet,导入是按顺序的
            int sheetNo = 1;

            List<UserImportDTO> userImportDTOS = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), UserImportDTO.class, sheetNo++, 2);
            List<DepartmentImportDTO> departmentImportDTOS = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), DepartmentImportDTO.class, sheetNo++, 2);
            // 校验部门数据,并保存部门数据
            importProgressService.updateProgress(importProgressKey, "正在校验部门数据..", 0.2, false, null);
            List<DepartmentEntity> departmentEntities = departmentVerifyFormat(departmentImportDTOS, importUserName, userImportDTOS);
            // 校验用户数据并保存
            importProgressService.updateProgress(importProgressKey, "正在校验用户数据..", 0.4, false, null);
            List<SysUserEntity> sysUserEntities = userVerifyFormat(userImportDTOS, compId, importUserName, token);
            // 保存用户数据
            importProgressService.updateProgress(importProgressKey, "正在保存数据..", 0.6, false, null);
            //验证结果上传文件服务器
            List<EasyExcelDataDTO> excelDatas = new ArrayList<>();
            excelDatas.add(EasyExcelDataDTO.builder().excelDataList(userImportDTOS).headerClass(UserImportDTO.class).sheetName("用户数据列表").build());
            excelDatas.add(EasyExcelDataDTO.builder().excelDataList(departmentImportDTOS).headerClass(DepartmentImportDTO.class).sheetName("组织机构列表").build());
            String importUrl = importProgressService.verifyResultToExcelUploadTo(excelDatas, importUserName);

            //4、保存导入记录
            int totalCount = departmentImportDTOS.size() + userImportDTOS.size();
            int successCount = departmentEntities.size() + sysUserEntities.size();
            int failCount = totalCount - successCount;
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.USER_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.USER_IMPORT.getTypeName())
                    .createBy(importUserName)
                    .createTime(new Date())
                    .failNumber(failCount)
                    .successNumber(successCount)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(importUserName).build());
            importProgressService.updateProgress(importProgressKey, "成功" + successCount + "条，" + "失败" + failCount + "条。", 1.0, true, importUrl);
        } catch (Exception e) {
            log.error("excel导入数据错误", e);
            Object importObj = redisTemplate.opsForValue().get(importProgressKey);
            ImportProgressDTO build;
            if (importObj != null) {
                build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
            } else {
                build = ImportProgressDTO.builder().progress(0.0).build();
            }
            build.setExecutionStatus(true);
            if (e instanceof ResponseException) {
                build.setExecutionDescription(e.getMessage());
            } else if (e instanceof ExcelDataConvertException) {
                build.setExecutionDescription("请检查年龄、入职日期列是否合法");
            } else {
                build.setExecutionDescription("数据处理发生错误，请确认导入数据内容的正确性");
            }
            redisTemplate.opsForValue().set(importProgressKey, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        } finally {
            // 释放锁
            redisTemplate.delete(lockKey);
            IOUtils.closeQuietly(inputStream);
            FileUtils.deleteQuietly(templateFile);
        }
    }



    /**
     * 保存用户数据
     *
     * @param sysUserEntities
     * @param importUserName
     * @param compId
     * @param token
     */
    private void saveUserData(List<SysUserEntity> sysUserEntities, String importUserName, Integer compId, String token) {
        int rowTotal = sysUserEntities.size();
        if (rowTotal > 0) {
            for (int i = 0; i < rowTotal; i++) {
                SysUserEntity sysUserEntity = sysUserEntities.get(i);
                sysUserEntity.setCompId(compId);

                // 检查用户是否已存在
                SysUserEntity existingUser = null;

                // 通过用户名查找
                if (StringUtils.isNotBlank(sysUserEntity.getUsername())) {
                    existingUser = sysUserService.selectByUsername(sysUserEntity.getUsername());
                }

                // 如果通过用户名没找到，通过用户姓名查找
                if (existingUser == null && StringUtils.isNotBlank(sysUserEntity.getNickname())) {
                    existingUser = sysUserService.getOneByNickname(sysUserEntity.getNickname());
                }

                if (existingUser != null) {
                    // 更新用户
                    sysUserEntity.setId(existingUser.getId());
                    sysUserEntity.setCreateBy(existingUser.getCreateBy());
                    sysUserEntity.setCreateTime(existingUser.getCreateTime());
                    sysUserEntity.setUpdateBy(importUserName);
                    sysUserEntity.setUpdateTime(new Date());
                    sysUserService.upsert(sysUserEntity, importUserName);
                } else {
                    // 新增用户
                    sysUserEntity.setCreateBy(importUserName);
                    sysUserService.add(sysUserEntity, sysUserEntity.getRoleIds(), importUserName, token);
                }
            }
        }
    }


    /**
     * 校验并格式化导入的用户信息
     *
     * @param userImportDTOS
     * @return
     */
    private List<SysUserEntity> userVerifyFormat(List<UserImportDTO> userImportDTOS, Integer compId, String importUserName, String token) {
        List<SysUserEntity> canImports = new ArrayList<>();
        boolean dfsUserCheckPass;
        StringBuilder verifyInfo;
        for (UserImportDTO userImportDTO : userImportDTOS) {
            dfsUserCheckPass = true;
            verifyInfo = new StringBuilder();
            boolean isUpdate = false; // 标记是否为更新操作
            SysUserEntity existingUser = null; // 存储已存在的用户

            if (StringUtils.isBlank(userImportDTO.getUsername())) {
                verifyInfo.append("用户名不能为空；");
                dfsUserCheckPass = false;
            } else if (!userImportDTO.getUsername().matches("^[\\w.-]+$")) {
                verifyInfo.append("用户名只能包含字母,数字,下划线_,短划线-,点.;");
                dfsUserCheckPass = false;
            } else {
                // 用户名唯一性检查
                if (!canImports.isEmpty() && canImports.stream().anyMatch(sysUserEntity -> sysUserEntity.getUsername().equals(userImportDTO.getUsername()))) {
                    verifyInfo.append("用户名在导入数据中重复;");
                    dfsUserCheckPass = false;
                } else {
                    // 检查用户名是否已存在，如果存在则标记为更新操作
                    existingUser = sysUserService.lambdaQuery().eq(SysUserEntity::getIsDelete, false)
                            .eq(SysUserEntity::getUsername, userImportDTO.getUsername()).one();
                    if (existingUser != null) {
                        isUpdate = true;
                    }
                }
            }

            if (StringUtils.isBlank(userImportDTO.getNickname())) {
                verifyInfo.append("用户姓名不能为空;");
                dfsUserCheckPass = false;
            } else if (!userImportDTO.getNickname().matches(Constant.NAME_REX)) {
                verifyInfo.append("用户姓名只能包含汉字、英文字母、空格、英文点号、中划线、下划线、左右括号、井号、星号和斜杠、长度最大为120，不分顺序；");
                dfsUserCheckPass = false;
            } else {
                // 用户姓名检查
                if (!canImports.isEmpty() && canImports.stream().anyMatch(sysUserEntity -> sysUserEntity.getNickname().equals(userImportDTO.getNickname()))) {
                    verifyInfo.append("用户姓名在导入数据中重复;");
                    dfsUserCheckPass = false;
                } else {
                    // 如果还没有找到已存在的用户，通过用户姓名查找
                    if (existingUser == null) {
                        existingUser = sysUserService.lambdaQuery().eq(SysUserEntity::getIsDelete, false)
                                .eq(SysUserEntity::getNickname, userImportDTO.getNickname())
                                .eq(SysUserEntity::getEnabled, Constant.ENABLE)
                                .one();
                        if (existingUser != null) {
                            isUpdate = true;
                        }
                    } else {
                        // 如果通过用户名已经找到了用户，检查用户姓名是否匹配
                        // 如果用户姓名不匹配，检查是否有其他用户使用了这个姓名
                        if (!existingUser.getNickname().equals(userImportDTO.getNickname())) {
                            SysUserEntity nicknameUser = sysUserService.lambdaQuery()
                                    .eq(SysUserEntity::getIsDelete, false)
                                    .eq(SysUserEntity::getNickname, userImportDTO.getNickname())
                                    .eq(SysUserEntity::getEnabled, Constant.ENABLE)
                                    .one();
                            if (nicknameUser != null && !nicknameUser.getId().equals(existingUser.getId())) {
                                verifyInfo.append("用户姓名已被其他用户使用，不可重复;");
                                dfsUserCheckPass = false;
                            }
                        }
                    }
                }
            }
            if (userImportDTO.getAge() != null && userImportDTO.getAge() < 0) {
                verifyInfo.append("年龄不能小于0;");
                dfsUserCheckPass = false;
            }
            if (StringUtils.isNotBlank(userImportDTO.getSexName())) {
                EmployeeEnum employeeEnum = EmployeeEnum.getByName(userImportDTO.getSexName());
                if (employeeEnum == null) {
                    verifyInfo.append("性别必须为男或女;");
                    dfsUserCheckPass = false;
                } else {
                    userImportDTO.setSex(employeeEnum.getCode());
                }
            }
            String roleNames = userImportDTO.getRoleNames();
            if (StringUtils.isBlank(roleNames)) {
                verifyInfo.append("用户角色不能为空;");
                dfsUserCheckPass = false;
            } else {
                String[] roleNameArray = roleNames.split(",");
                List<Integer> roleIds = new ArrayList<>();
                for (String roleName : roleNameArray) {
                    SysRoleEntity sysRoleEntity = roleService.lambdaQuery().eq(SysRoleEntity::getName, roleName).one();
                    if (sysRoleEntity == null) {
                        verifyInfo.append("用户角色部分或全部不存在;");
                        dfsUserCheckPass = false;
                        break;
                    }
                    roleIds.add(sysRoleEntity.getId());
                }
                userImportDTO.setRoleIds(roleIds);
            }
            // dfs3.12版本手机号可以为空
            if (StringUtils.isNotBlank(userImportDTO.getPhone())) {
                if (userImportDTO.getPhone().length() != 11) {
                    verifyInfo.append("手机号号码是11位的;");
                    dfsUserCheckPass = false;
                }
            }
            if (StringUtils.isNotBlank(userImportDTO.getWorkNumber()) && !userImportDTO.getWorkNumber().matches("^[\\w.-]+$")) {
                verifyInfo.append("工号只能包含字母,数字,下划线_,短划线-,点.;");
                dfsUserCheckPass = false;
            } else if (StringUtils.isNotBlank(userImportDTO.getWorkNumber())) {
                // 检查工号是否已存在
                SysUserEntity byJobNumber = sysUserService.lambdaQuery().eq(SysUserEntity::getJobNumber, userImportDTO.getWorkNumber())
                        .eq(SysUserEntity::getIsDelete, false).one();

                // 如果工号已存在，且不是当前正在更新的用户
                if (byJobNumber != null && (existingUser == null || !byJobNumber.getId().equals(existingUser.getId()))) {
                    verifyInfo.append("工号不能重复;");
                    dfsUserCheckPass = false;
                }
            }
            // dfs3.12版本部门名称可以为空
            if (StringUtils.isNotBlank(userImportDTO.getDepartmentName())) {
                //必须是系统已存在的部门名称，注意部门是有多级的，用“/”隔开区分
                String[] departmentNames = userImportDTO.getDepartmentName().split(Constant.BACKSLASH);
                // 同级下的部门名称必须是在系统中已存在的部门名称
                int pid = 0;
                StringBuilder departmentId = new StringBuilder();
                for (String departmentName : departmentNames) {
                    DepartmentEntity topDepartmentEntity = departmentService.lambdaQuery()
                            .eq(DepartmentEntity::getDepartmentName, departmentName)
                            .eq(DepartmentEntity::getPid, pid)
                            .one();
                    if (topDepartmentEntity == null) {
                        verifyInfo.append("部门名称必须是在系统中已存在的部门名称;");
                        dfsUserCheckPass = false;
                        break;
                    }
                    pid = topDepartmentEntity.getDepartmentId();
                    departmentId.append(topDepartmentEntity.getDepartmentId()).append(",");
                }
                if (dfsUserCheckPass) {
                    departmentId.deleteCharAt(departmentId.length() - 1);
                    userImportDTO.setDepartmentId(departmentId.toString());
                }
            }
            // 判断结果并处理数据
            if (dfsUserCheckPass) {
                SysUserEntity sysUserEntity = importDTOTransForSysUser(userImportDTO);
                boolean jingzhiUserCheckPass = true;
                try {
                    // 保存到dfs，并同步到精制平台
                    sysUserEntity.setCompId(compId);
                    // 如果是更新操作，使用upsert方法
                    if (isUpdate) {
                        // 保留原有ID，确保更新而不是新增
                        sysUserEntity.setId(existingUser.getId());
                        // 保留原有的创建信息
                        sysUserEntity.setCreateBy(existingUser.getCreateBy());
                        sysUserEntity.setCreateTime(existingUser.getCreateTime());
                        // 设置更新信息
                        sysUserEntity.setUpdateBy(importUserName);
                        sysUserEntity.setUpdateTime(new Date());
                        // 更新
                        SysUserEntity one = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, sysUserEntity.getUsername()).one();
                        FieldUtil.copyValueTo(one, sysUserEntity);
                        sysUserService.update(sysUserEntity, token);
                    } else {
                        // 新增用户
                        sysUserEntity.setCreateBy(importUserName);
                        sysUserEntity.setCreateTime(Objects.nonNull(userImportDTO.getCreateTime()) ? userImportDTO.getCreateTime() : new Date());
                        sysUserService.add(sysUserEntity, sysUserEntity.getRoleIds(), importUserName, token);
                    }
                } catch (Exception e) {
                    userImportDTO.setImportResult(e.getMessage());
                    setDepartmentResponseNameNullIfUserImportFail(userImportDTO.getUsername());
                    jingzhiUserCheckPass = false;
                }
                if (jingzhiUserCheckPass) {
                    // 成功则数据校验通过
                    canImports.add(sysUserEntity);
                    userImportDTO.setImportResult("数据校验通过");
                }
            } else {
                userImportDTO.setImportResult(verifyInfo.toString());
                setDepartmentResponseNameNullIfUserImportFail(userImportDTO.getUsername());
            }
        }
        return canImports;
    }

    /**
     * 如果用户导入失败，需要清空关联部门关联的负责人信息
     */
    private void setDepartmentResponseNameNullIfUserImportFail(String username) {
        // 如果用户导入失败，需要清空关联部门关联的负责人信息
        if (StringUtils.isNotBlank(username)) {
            departmentService.lambdaUpdate()
                    .eq(DepartmentEntity::getResponsibleName, username)
                    .set(DepartmentEntity::getResponsibleName, null)
                    .update();
        }
    }

    /**
     * 校验并格式化导入的用户信息
     *
     * @param departmentImportDTOS
     * @return
     */
    private List<DepartmentEntity> departmentVerifyFormat(List<DepartmentImportDTO> departmentImportDTOS, String importUserName, List<UserImportDTO> userImportDTOS) {
        List<DepartmentEntity> canImports = new ArrayList<>();
        Date date = new Date();
        boolean temp;
        StringBuilder verifyInfo;
        List<String> importUserNickNames = userImportDTOS.stream().map(UserImportDTO::getNickname).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        Map<String, String> importUserMap = userImportDTOS.stream()
                .collect(Collectors.toMap(
                        UserImportDTO::getNickname, UserImportDTO::getUsername,
                        (existing, replacement) -> existing  // 重复时保留已存在的值（第一个）
                ));
        for (DepartmentImportDTO departmentImportDTO : departmentImportDTOS) {
            temp = true;
            verifyInfo = new StringBuilder();

            // 部门编码不能重复
            if (StringUtils.isNotBlank(departmentImportDTO.getDepartmentCode())) {
                if (!canImports.isEmpty() && canImports.stream().anyMatch(departmentEntity -> departmentEntity.getDepartmentCode().equals(departmentImportDTO.getDepartmentCode()))) {
                    verifyInfo.append("部门编码已在excel列表中存在，不可重复;");
                    temp = false;
                } else {
                    Long count = departmentService.lambdaQuery().eq(DepartmentEntity::getDepartmentCode, departmentImportDTO.getDepartmentCode()).count();
                    if (count > 0) {
                        verifyInfo.append("系统中已存在部门编码，不可重复;");
                        temp = false;
                    }
                }
            }
            // 负责人需要在系统中存在或在导入数据中存在
            if (StringUtils.isNotBlank(departmentImportDTO.getResponsibleNickName())) {
                // 首先在系统中查找负责人（通过用户姓名）
                SysUserEntity userEntity = sysUserService.lambdaQuery()
                        .eq(SysUserEntity::getNickname, departmentImportDTO.getResponsibleNickName())
                        .eq(SysUserEntity::getIsDelete, false)
                        .one();

                if (Objects.isNull(userEntity)) {
                    // 如果系统中没有找到，检查是否在导入的用户数据中存在
                    if (!importUserNickNames.contains(departmentImportDTO.getResponsibleNickName())) {
                        verifyInfo.append("可能的原因：1、需填写用户姓名，不是用户名。2、负责人在系统或者用户导入的数据中不存在，注意用户和部门同时导入时，先导入部门，再导入用户，请确保导入部门时用户已存在;");
                        temp = false;
                    } else {
                        // 在导入数据中找到了，使用导入数据中的用户名
                        departmentImportDTO.setResponsibleUserName(importUserMap.get(departmentImportDTO.getResponsibleNickName()));
                    }
                } else {
                    // 在系统中找到了，使用系统中的用户名
                    departmentImportDTO.setResponsibleUserName(userEntity.getUsername());
                }
            }
            // 部门名称不能为空且同层级下的部门名称不能重复
            if (StringUtils.isBlank(departmentImportDTO.getDepartmentName())) {
                verifyInfo.append("部门名称不能为空;");
                temp = false;
            } else if (!departmentImportDTO.getDepartmentName().matches(Constant.NAME_REX)) {
                verifyInfo.append("部门名称只能包含汉字、英文字母、空格、英文点号、中划线、下划线、左右括号、井号、星号和斜杠、长度最大为120，不分顺序；");
                temp = false;
            } else {
                // 同层级下的部门名称不能重复
                if (!canImports.isEmpty() && canImports.stream().anyMatch(departmentEntity -> departmentEntity.getDepartmentName().equals(departmentImportDTO.getDepartmentName()))) {
                    verifyInfo.append("excel列表中同层级下的部门名称已存在，不可重复;");
                    temp = false;
                }
            }
            //判断结果并处理数据
            if (temp) {
                // 保存部门信息
                saveDepartmentInfo(importUserName, departmentImportDTO, date);
                // 此list仅用作数据记录，不保存到数据库中
                canImports.add(DepartmentEntity.builder()
                        .departmentCode(departmentImportDTO.getDepartmentCode())
                        .departmentName(departmentImportDTO.getDepartmentName())
                        .responsibleName(departmentImportDTO.getResponsibleNickName())
                        .build());
                departmentImportDTO.setImportResult("数据校验通过");
            } else {
                departmentImportDTO.setImportResult(verifyInfo.toString());
            }
        }
        return canImports;
    }

    /**
     * 保存部门信息
     */
    private void saveDepartmentInfo(String importUserName, DepartmentImportDTO departmentImportDTO, Date date) {
        // 注意部门是有多级的，用“/”隔开区分
        String[] departmentNames = departmentImportDTO.getDepartmentName().split(Constant.BACKSLASH);
        int pid = 0;
        for (int i = 0; i < departmentNames.length; i++) {
            String departmentName = departmentNames[i];
            // 查询是否存在父级部门
            DepartmentEntity departmentEntity = departmentService.lambdaQuery()
                    .eq(DepartmentEntity::getDepartmentName, departmentName)
                    .eq(DepartmentEntity::getPid, pid)
                    .one();

            if (Objects.nonNull(departmentEntity)) {
                // 如果是最后一级部门且有负责人信息，需要更新负责人
                if (i == departmentNames.length - 1 && StringUtils.isNotBlank(departmentImportDTO.getResponsibleUserName())) {
                    // 检查负责人是否需要更新
                    if (!Objects.equals(departmentEntity.getResponsibleName(), departmentImportDTO.getResponsibleUserName())) {
                        departmentEntity.setResponsibleName(departmentImportDTO.getResponsibleUserName());
                        departmentEntity.setUpdateTime(date);
                        departmentEntity.setUpdateBy(importUserName);
                        departmentService.updateById(departmentEntity);
                    }
                }
                pid = departmentEntity.getDepartmentId();
            } else {
                // 新增部门
                DepartmentEntity insertDepartment = DepartmentEntity.builder()
                        .departmentCode(i == departmentNames.length - 1 ? departmentImportDTO.getDepartmentCode() : null)
                        // 获取 / 最后的部门名称
                        .departmentName(departmentName)
                        .pid(pid)
                        .responsibleName(i == departmentNames.length - 1 ? departmentImportDTO.getResponsibleUserName() : null)
                        .createTime(Objects.nonNull(departmentImportDTO.getCreateTime()) ? departmentImportDTO.getCreateTime() : new Date())
                        .updateTime(date)
                        .createBy(importUserName)
                        .build();
                if (StringUtils.isBlank(insertDepartment.getDepartmentCode())) {
                    insertDepartment.setDepartmentCode(RandomUtil.randomString(10));
                }
                departmentService.save(insertDepartment);
                pid = insertDepartment.getDepartmentId();
            }
        }
    }

    /**
     * 导入对象与系统对象转换
     *
     * @param userImportDTO
     * @return
     */
    private SysUserEntity importDTOTransForSysUser(UserImportDTO userImportDTO) {
        String password;
        if (StringUtils.isNotBlank(userImportDTO.getPassword())) {
            password = userImportDTO.getPassword();
        } else if (StringUtils.isNotBlank(userImportDTO.getPhone())) {
            password = userImportDTO.getPhone().substring(userImportDTO.getPhone().length() - 6);
        } else {
            password = "123456";
        }
        return SysUserEntity.builder()
                .username(userImportDTO.getUsername())
                .password(password)
                .mobile(userImportDTO.getPhone())
                .email(userImportDTO.getEmail())
                .nickname(userImportDTO.getNickname())
                .jobNumber(userImportDTO.getWorkNumber())
                .enabled(EnabledEnum.ENABLE.getCode())
                .accountNonExpired(EnabledEnum.ENABLE.getCode())
                .credentialsNonExpired(EnabledEnum.ENABLE.getCode())
                .accountNonLocked(EnabledEnum.ENABLE.getCode())
                .roleIds(userImportDTO.getRoleIds().stream().map(String::valueOf).collect(Collectors.joining(",")))
                .roleId(userImportDTO.getRoleIds().stream().map(String::valueOf).collect(Collectors.joining(",")))
                .createTime(new Date())
                .age(userImportDTO.getAge())
                .sex(userImportDTO.getSex())
                .wechat(userImportDTO.getWechat())
                .departmentId(userImportDTO.getDepartmentId())
                .entryDate(userImportDTO.getEntryDate())
                .post(userImportDTO.getPost())
                .departmentName(userImportDTO.getDepartmentName())
                .build();
    }


}
