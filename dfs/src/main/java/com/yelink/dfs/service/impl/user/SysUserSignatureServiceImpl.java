package com.yelink.dfs.service.impl.user;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.AppendixTypeEnum;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.entity.common.UploadEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.entity.user.SysUserSignatureEntity;
import com.yelink.dfs.entity.user.dto.UserSignatureImportDTO;
import com.yelink.dfs.mapper.common.AppendixMapper;
import com.yelink.dfs.mapper.user.SysUserMapper;
import com.yelink.dfs.mapper.user.SysUserSignatureMapper;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.service.user.SysUserSignatureService;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.entity.AppendixEntity;
import com.yelink.dfscommon.entity.common.FileModel;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zhenghengqiu
 * @Date 2022-05-31 15:59
 */
@Slf4j
@Service
@AllArgsConstructor
public class SysUserSignatureServiceImpl extends ServiceImpl<SysUserSignatureMapper, SysUserSignatureEntity> implements SysUserSignatureService {

    private RedisTemplate redisTemplate;
    private SysUserMapper sysUserMapper;
    private FastDfsClientService fastDfsClientService;
    private AppendixMapper appendixMapper;
    private UploadService uploadService;
    private ImportDataRecordService importDataRecordService;
    private SysUserService userService;

    @Override
    public List<SysUserSignatureEntity> list(Boolean isSignature) {
        LambdaQueryWrapper<SysUserSignatureEntity> qw = new LambdaQueryWrapper<>();
        if (Boolean.TRUE.equals(isSignature)) {
            // 已签名
            qw.isNotNull(SysUserSignatureEntity::getSignatureUrl);
        } else {
            // 待签名
            qw.isNull(SysUserSignatureEntity::getSignatureUrl);
        }
        qw.orderByDesc(SysUserSignatureEntity::getId);
        List<SysUserSignatureEntity> list = this.list(qw);
        if (CollectionUtils.isEmpty(list)) {
            return list;
        }
        List<String> usernames = list.stream().map(SysUserSignatureEntity::getUserName).collect(Collectors.toList());
        Map<String, String> nicknameMap = userService.getUserNameNickMap(usernames);
        list.forEach(o -> o.setNickname(nicknameMap.get(o.getUserName())));
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void importExcel(List<FileModel> excelList, FileModel excelFile, String username) throws IOException {
        // 加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.USER_SIGNATURE_FILE_LOCK, new Date(), 1, TimeUnit.HOURS);
        if (lockStatus == null || !lockStatus) {
            log.info("获取redis同步锁失败");
            throw new ResponseException(RespCodeEnum.IMPORT_OPREATION_NOT_RE);
        }
        //重置进度
        ImportProgressDTO build = ImportProgressDTO.builder().progress(Double.valueOf(Constant.ZERO_VALUE)).build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.USER_SIGNATURE_FILE_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);

        Workbook workbook = null;
        MultipartFile file = excelFile.getFile();
        String filename = file.getOriginalFilename();
        InputStream inputStream = file.getInputStream();
        //读取表格中的数据
        int successNumber = 0;
        try {
            workbook = WorkbookFactory.create(inputStream);
            Sheet sheet = workbook.getSheetAt(0);
            int total = sheet.getPhysicalNumberOfRows() - 1;
            StringBuilder messageBuilder = new StringBuilder();
            for (int i = 1; i <= total; i++) {
                // 读取用户签名上传的excel表格 并校验数据查询对应的附件信息
                UserSignatureImportDTO dto = getUserSignatureList(excelList, sheet.getRow(i));
                //校验导入数据、写入校验结果
                boolean canImport = verifyFileData(excelList, dto, i, messageBuilder);
                //6、保存导入数据
                if (canImport) {
                    successNumber++;
                    saveList(dto, username);
                }
                //保存日志文件
                String url = null;
                if (i >= total) {
                    url = importDataRecordService.writeLogData(messageBuilder.toString(), username, filename,
                            ImportTypeEnum.USER_SIGNATURE_IMPORT.getType(), successNumber, total - successNumber);
                }
                Double processPercent = MathUtil.divideDouble(i, total, 2);
                build = ImportProgressDTO.builder()
                        .progress(processPercent)
                        .executionDescription(processPercent.compareTo(1.0) == 0 ? String.format("导入完成：成功%s条；失败%s条", successNumber, total - successNumber) : String.format("正在处理中，已完成%s条；", i))
                        .executionStatus(processPercent.compareTo(1.0) == 0)
                        .importUrl(url)
                        .build();
                redisTemplate.opsForValue().set(RedisKeyPrefix.USER_SIGNATURE_FILE_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            }
        } catch (Exception e) {
            log.error("用户签名导入excel失败", e);
            Object importObj = redisTemplate.opsForValue().get(RedisKeyPrefix.USER_SIGNATURE_FILE_IMPORT_PROGRESS);
            if (importObj != null) {
                build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
            } else {
                build = ImportProgressDTO.builder().progress(0.0).build();
            }
            build.setExecutionStatus(true);
            if (e instanceof ResponseException) {
                build.setExecutionDescription(e.getMessage());
            } else {
                build.setExecutionDescription("导入过程程序发生错误，请联系开发人员解决");
            }
            redisTemplate.opsForValue().set(RedisKeyPrefix.USER_SIGNATURE_FILE_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        } finally {
            // 释放锁
            redisTemplate.delete(RedisKeyPrefix.USER_SIGNATURE_FILE_LOCK);
            IOUtils.closeQuietly(workbook);
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 读取用户签名上传的excel表格 并校验数据查询对应的附件信息
     *
     * @param unzip
     * @param row
     * @return
     */
    private UserSignatureImportDTO getUserSignatureList(List<FileModel> unzip, Row row) {
        if (row != null) {
            String username = ExcelUtil.getCellStringValue(row.getCell(0));
            String fileName = ExcelUtil.getCellStringValue(row.getCell(1));
            //根据附件名称获取附件
            List<FileModel> filterFile = unzip.stream().filter(fileModel -> fileModel.getFileName().equals(fileName)).collect(Collectors.toList());
            MultipartFile file = null;
            if (!CollectionUtils.isEmpty(filterFile)) {
                file = filterFile.get(0).getFile();
            }
            return UserSignatureImportDTO.builder()
                    .username(username)
                    .fileName(fileName)
                    .file(file)
                    .build();
        }
        return null;
    }

    /**
     * 校验用户签名信息
     *
     * @param excelList
     * @param dto
     * @param index
     * @param stringBuilder
     * @return
     */
    private boolean verifyFileData(List<FileModel> excelList, UserSignatureImportDTO dto, int index, StringBuilder stringBuilder) {
        boolean canImport = true;
        stringBuilder.append(String.format("导入第%s条目标数据;\n\t", index)).append("校验用户签名字段结果：");
        if (dto == null) {
            stringBuilder.append("\n");
            stringBuilder.append("导入结果：").append("NOK；").append("\n");
            return false;
        }
        if (StringUtils.isBlank(dto.getUsername())) {
            stringBuilder.append("用户名字段为空；");
            canImport = false;
        }
        LambdaQueryWrapper<SysUserEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUserEntity::getUsername, dto.getUsername());
        Long count = sysUserMapper.selectCount(qw);
        if (count == 0) {
            stringBuilder.append("用户名在系统中未找到；");
            canImport = false;
        }
        if (StringUtils.isBlank(dto.getFileName()) || CollectionUtils.isEmpty(excelList.stream().filter(fileModel -> fileModel.getFileName().equals(dto.getFileName())).collect(Collectors.toList()))) {
            stringBuilder.append("用户签名文件不合法；");
            canImport = false;
        }
        if (dto.getFile() == null) {
            stringBuilder.append("该用户未找到文件；");
            canImport = false;
        }
        stringBuilder.append("\n");
        stringBuilder.append("导入结果：").append(canImport ? "OK；" : "NOK；").append("\n");
        return canImport;
    }

    /**
     * 用户签名保存（增量保存）
     *
     * @param dto
     * @param username
     */
    private void saveList(UserSignatureImportDTO dto, String username) {
        Date now = new Date();
        LambdaQueryWrapper<SysUserEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SysUserEntity::getUsername, dto.getUsername());
        SysUserEntity userEntity = sysUserMapper.selectOne(qw);
        UploadEntity uploadEntity = null;
        try {
            //上传文件
            uploadEntity = fastDfsClientService.uploadFile(dto.getFile(), username);
        } catch (Exception e) {
            log.error("用户签名导入上传附件失败");
            ImportProgressDTO build1 = ImportProgressDTO.builder().executionDescription(dto.getUsername() + dto.getFileName() + "用户签名导入上传附件失败").progress(Double.valueOf(Constant.ZERO_VALUE)).build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.USER_SIGNATURE_FILE_IMPORT_PROGRESS, JSONObject.toJSONString(build1), 1, TimeUnit.HOURS);
        }
        if (uploadEntity == null) {
            return;
        }
        // 获取上传文件信息
        appendixMapper.insert(AppendixEntity.builder()
                .createTime(new Date())
                .createUser(username)
                .isUsed(true)
                .fileName(dto.getFileName())
                .filePath(uploadEntity.getUrl())
                .fileSize(uploadEntity.getSize())
                .relateId(userEntity.getId().toString())
                .relateName(userEntity.getNickname())
                .type(AppendixTypeEnum.USER_SIGNATURE_APPENDIX.getCode())
                .createTime(now)
                .createUser(username)
                .build());
        SysUserSignatureEntity signatureEntity = this.lambdaQuery().eq(SysUserSignatureEntity::getUserId, userEntity.getId()).one();
        if (signatureEntity == null) {
            signatureEntity = SysUserSignatureEntity.builder()
                    .userId(userEntity.getId()).userName(userEntity.getUsername()).createBy(username).createTime(now)
                    .build();
        }
        signatureEntity.setUpdateBy(username);
        signatureEntity.setUpdateTime(now);
        signatureEntity.setSignatureUrl(uploadEntity.getUrl());
        this.saveOrUpdate(signatureEntity);
        //标记上传文件
        uploadService.markUploadFile(signatureEntity.getSignatureUrl(), signatureEntity);
    }

    @Override
    public SysUserSignatureEntity selectById(Integer id) {
        SysUserSignatureEntity entity = this.getById(id);
        if (entity != null) {
            entity.setNickname(userService.getNicknameByUsername(entity.getUserName()));
        }
        return entity;
    }

    @Override
    public SysUserSignatureEntity selectByUsername(String userName) {
        return this.lambdaQuery().eq(SysUserSignatureEntity::getUserName, userName).one();
    }

    @Override
    public String getSignatureUrlByUsername(String userName) {
        if (StringUtils.isBlank(userName)) {
            return null;
        }
        SysUserSignatureEntity userSignatureEntity = selectByUsername(userName);
        if (!ObjectUtils.isEmpty(userSignatureEntity)) {
            return userSignatureEntity.getSignatureUrl();
        }
        return null;
    }

    @Override
    public Map<String, String> getSignatureUrlMap(List<String> usernames) {
        return this.lambdaQuery().in(!CollectionUtils.isEmpty(usernames), SysUserSignatureEntity::getUserName, usernames)
                .list()
                .stream().filter(o -> StringUtils.isNotBlank(o.getSignatureUrl()))
                .collect(Collectors.toMap(SysUserSignatureEntity::getUserName, SysUserSignatureEntity::getSignatureUrl));
    }

}
