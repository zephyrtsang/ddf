package com.yelink.dfs.service.impl.order;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.user.CustomerMaterialListStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.entity.order.dto.CustomerMaterialBatchUpdateDTO;
import com.yelink.dfs.entity.order.dto.CustomerMaterialListImportDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.product.dto.MaterialSkuEntitySelectDTO;
import com.yelink.dfs.mapper.order.CustomerMapper;
import com.yelink.dfs.mapper.order.CustomerMaterialListMapper;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialListSelectDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialQueryDTO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.order.CustomerMaterialListService;
import com.yelink.dfs.service.order.CustomerService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.MaterialSkuDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.MathUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Slf4j
@Service
public class CustomerMaterialListServiceImpl extends ServiceImpl<CustomerMaterialListMapper, CustomerMaterialListEntity> implements CustomerMaterialListService {
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private MaterialService materialService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private FastDfsClientService fastDfsClientService;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    private SysUserService userService;
    @Resource
    private CustomerMapper customerMapper;

    @Override
    public Page<CustomerMaterialListEntity> list(CustomerMaterialListSelectDTO selectDTO) {
        int current = selectDTO.getCurrent() == null ? 1 : selectDTO.getCurrent();
        int size = selectDTO.getSize() == null ? Integer.MAX_VALUE : selectDTO.getSize();
        CustomerService customerService = SpringUtil.getBean(CustomerService.class);
        LambdaQueryWrapper<CustomerMaterialListEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper
                .eq(StringUtils.isNotBlank(selectDTO.getMaterialCode()),CustomerMaterialListEntity::getMaterialCode,selectDTO.getMaterialCode())
                .eq(StringUtils.isNotBlank(selectDTO.getFullCustomerMaterialCode()),CustomerMaterialListEntity::getCustomerMaterialCode,selectDTO.getFullCustomerMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getRemark()), CustomerMaterialListEntity::getRemark, selectDTO.getRemark())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialCode()), CustomerMaterialListEntity::getCustomerMaterialCode, selectDTO.getCustomerMaterialCode())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialStandard()), CustomerMaterialListEntity::getCustomerMaterialStandard, selectDTO.getCustomerMaterialStandard())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialName()), CustomerMaterialListEntity::getCustomerMaterialName, selectDTO.getCustomerMaterialName())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldOne()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldOne, selectDTO.getCustomerMaterialExtendFieldOne())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldTwo()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldTwo, selectDTO.getCustomerMaterialExtendFieldTwo())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldThree()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldThree, selectDTO.getCustomerMaterialExtendFieldThree())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldFour()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldFour, selectDTO.getCustomerMaterialExtendFieldFour())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldFive()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldFive, selectDTO.getCustomerMaterialExtendFieldFive())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldSix()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldSix, selectDTO.getCustomerMaterialExtendFieldSix())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldSeven()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldSeven, selectDTO.getCustomerMaterialExtendFieldSeven())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldEight()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldEight, selectDTO.getCustomerMaterialExtendFieldEight())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldNine()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldNine, selectDTO.getCustomerMaterialExtendFieldNine())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMaterialExtendFieldTen()), CustomerMaterialListEntity::getCustomerMaterialExtendFieldTen, selectDTO.getCustomerMaterialExtendFieldTen())
        ;
        if (StringUtils.isNotBlank(selectDTO.getCusStates())) {
            wrapper.in(CustomerMaterialListEntity::getState, Arrays.asList(selectDTO.getCusStates().split(Constant.SEP)));
        }
        if (StringUtils.isNotBlank(selectDTO.getCustomerCode())) {
            wrapper.in(CustomerMaterialListEntity::getCustomerCode, Arrays.asList(selectDTO.getCustomerCode().split(Constant.SEP)));
        }
        if (StringUtils.isNotBlank(selectDTO.getCustomerName())) {
            List<String> customerNames = Arrays.asList(selectDTO.getCustomerName().split(Constant.SEP));
            List<CustomerEntity> customerEntities = customerService.lambdaQuery().in(CustomerEntity::getCustomerName, customerNames).list();
            if (CollectionUtils.isEmpty(customerEntities)) {
                return new Page<>();
            }
            List<String> customerCodes = customerEntities.stream().map(CustomerEntity::getCustomerCode).collect(Collectors.toList());
            wrapper.in(CustomerMaterialListEntity::getCustomerCode, customerCodes);
        }
        //使用物料条件查询
        MaterialSkuEntitySelectDTO skuSelectDTO = MaterialSkuEntitySelectDTO.builder().materialFields(selectDTO.getMaterialFields())
                .materialSkus(selectDTO.getMaterialSkus()).build();
        MaterialSkuDTO skuDTO = materialService.codesAndSkuIdsByMaterialFields(skuSelectDTO);
        if (skuDTO.getUseConditions()) {
            List<String> materialCodes = skuDTO.getMaterialCodes();
            List<Integer> skuIds = skuDTO.getSkuIds();
            if (CollectionUtils.isEmpty(materialCodes) && CollectionUtils.isEmpty(skuIds)) {
                return new Page<>();
            } else {
                wrapper.in(!CollectionUtils.isEmpty(materialCodes), CustomerMaterialListEntity::getMaterialCode, materialCodes);
            }
        }

        // 如果没有指定排序，则默认按更新时间降序排序（最新的在上面）
        if (CollectionUtils.isEmpty(selectDTO.getSortList())) {
            wrapper.orderByDesc(CustomerMaterialListEntity::getUpdateTime)
                    .orderByDesc(CustomerMaterialListEntity::getId);
        }

        // 展示详细信息
        Page<CustomerMaterialListEntity> page = this.page(new Page<>(current, size), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        List<String> customerCodes = page.getRecords().stream().map(CustomerMaterialListEntity::getCustomerCode).collect(Collectors.toList());
        Map<String, CustomerEntity> customerMap = customerService.lambdaQuery().in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, v -> v));
        List<String> materialCodes = page.getRecords().stream().map(CustomerMaterialListEntity::getMaterialCode).collect(Collectors.toList());
        Map<String, MaterialEntity> materialMap = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).list().stream()
                .collect(Collectors.toMap(MaterialEntity::getCode, v -> v));
        Set<String> usernameSet = page.getRecords().stream().map(CustomerMaterialListEntity::getCreateBy).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Map<String, String> nickNames = userService.getUserNameNickMap(new ArrayList<>(usernameSet));

        for (CustomerMaterialListEntity record : page.getRecords()) {
            record.setCustomerFields(customerMap.get(record.getCustomerCode()));
            record.setMaterialFields(materialMap.get(record.getMaterialCode()));
            record.setStateName(CustomerMaterialListStateEnum.getNameByCode(record.getState()));
            record.setMaterialName(materialMap.get(record.getMaterialCode()).getName());
            record.setCreateByName(nickNames.get(record.getCreateBy()));
            record.setUpdateByName(nickNames.get(record.getUpdateBy()));
        }
        return page;
    }

    @Override
    public List<CommonType> getAllState() {
        CustomerMaterialListStateEnum[] values = CustomerMaterialListStateEnum.values();
        List<CommonType> states = new ArrayList<>();
        for (CustomerMaterialListStateEnum stateEnum : values) {
            states.add(CommonType.builder().code(stateEnum.getCode()).name(stateEnum.getName()).build());
        }
        return states;
    }

    @Override
    public CustomerMaterialListEntity removeEntityById(String materialCode, String customerCode) {
        if (StringUtils.isAnyBlank(materialCode, customerCode)) {
            return null;
        }
        LambdaQueryWrapper<CustomerMaterialListEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(CustomerMaterialListEntity::getCustomerCode, customerCode);
        qw.eq(CustomerMaterialListEntity::getMaterialCode, materialCode);
        this.remove(qw);
        CustomerMaterialListEntity customerMaterialEntity = this.getOne(qw);
        // 调用删除客户物料的方法时，推送消息
        messagePushToKafkaService.pushNewMessage(customerMaterialEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CUSTOMER_MATERIAL_DELETE_MESSAGE);
        return customerMaterialEntity;
    }

    @Override
    public void exportTemplate(HttpServletResponse response) throws IOException {
        ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
        org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/defaultCustomerMaterialListTemplate.xlsx");
        ExcelTemplateImportUtil.responseToClient(response, resource.getInputStream(), "客户物料清单导入模板" + Constant.XLSX);
    }

    @Override
    public void uploadCustomerMaterialList(MultipartFile file, String username) {
        // 判断导入文件的合法性
        ExcelUtil.checkImportExcelFile(file);
        // 初始化处理进度
        ImportProgressDTO build = ImportProgressDTO.builder()
                .progress(Double.valueOf(com.yelink.dfscommon.constant.Constant.ZERO_VALUE))
                .executionDescription("正在处理中，请耐心等候...")
                .executionStatus(false)
                .build();
        redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        // 加锁
        Boolean lockStatus = redisTemplate.opsForValue().setIfAbsent(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_LOCK, new Date(), 1, TimeUnit.HOURS);
        if (lockStatus == null || !lockStatus) {
            log.info("获取redis同步锁失败");
            throw new ResponseException(RespCodeEnum.IMPORT_OPREATION_NOT_RE);
        }
        String importUrl = null;
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
            List<CustomerMaterialListImportDTO> customerMaterialListEntities = EasyExcelUtil.read(inputStream, CustomerMaterialListImportDTO.class, 0);
            // 数据校验
            List<CustomerMaterialListEntity> checkCustomers = checkCustomerMaterialList(customerMaterialListEntities, username);
            // 校验结果上传服务器
            importUrl = fastDfsClientService.listToExcelUploadTo(customerMaterialListEntities, CustomerMaterialListImportDTO.class, username);
            // 保存数据
            saveData(customerMaterialListEntities, checkCustomers, username, importUrl, file.getOriginalFilename());
        } catch (Exception e) {
            log.error("excel导入数据错误", e);
            Object importObj = redisTemplate.opsForValue().get(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS);
            if (importObj != null) {
                build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
            } else {
                build = ImportProgressDTO.builder().progress(1.0).build();
            }
            if (e instanceof DataIntegrityViolationException) {
                build.setExecutionDescription("导入数据超出合法长度，请确认");
            }
            build.setExecutionStatus(true);
            redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        } finally {
            // 释放锁
            redisTemplate.delete(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_LOCK);
            if (StringUtils.isBlank(importUrl)) {
                fastDfsClientService.deleteFile(importUrl);
            }
            IOUtils.closeQuietly(inputStream);
        }
    }

    @Override
    public void batchUpdateSupplierMaterials(CustomerMaterialBatchUpdateDTO batchUpdateDTO) {
        this.lambdaUpdate().in(CustomerMaterialListEntity::getId, batchUpdateDTO.getCustomerMaterialIds())
                .set(CustomerMaterialListEntity::getState, batchUpdateDTO.getState())
                .update();
    }

    @Override
    public Page<CustomerMaterialListEntity> getList(CustomerMaterialQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        return this.baseMapper.getList(sql, dto.getPage());
    }

    private void saveData(List<CustomerMaterialListImportDTO> importDTOS, List<CustomerMaterialListEntity> customerMaterialListEntities, String username, String importUrl, String filename) {
        int rowTotal = customerMaterialListEntities.size();
        int importDataSize = importDTOS.size();
        if (rowTotal > 0) {
            for (int i = 0; i < rowTotal; i++) {
                this.save(customerMaterialListEntities.get(i));
                //计算处理进度
                Double processPercent = MathUtil.divideDouble(i + 1, rowTotal, 2);
                ImportProgressDTO build = ImportProgressDTO.builder()
                        .progress(processPercent)
                        .executionDescription(processPercent.compareTo(1.0) == 0 ? String.format("导入完成：成功%s条；不可导入%s条", rowTotal, importDataSize - rowTotal) : String.format("正在保存中，已完成%s条；", i))
                        .executionStatus(processPercent.compareTo(1.0) == 0)
                        .importUrl(processPercent.compareTo(1.0) == 0 ? importUrl : null)
                        .build();
                redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            }
        } else {
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .progress(1.0)
                    .executionDescription(String.format("导入完成：成功%s条；不可导入%s条", 0, importDataSize))
                    .executionStatus(true)
                    .importUrl(importUrl)
                    .build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_MATERIAL_LIST_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        }
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(filename)
                .importType(ImportTypeEnum.CUSTOMER_MATERIAL_LIST_IMPORT.getType())
                .successNumber(rowTotal)
                .failNumber(importDataSize - rowTotal)
                .logUrl(importUrl)
                .importTime(new Date())
                .operator(username)
                .createBy(username)
                .createTime(new Date())
                .build());
    }

    private List<CustomerMaterialListEntity> checkCustomerMaterialList(List<CustomerMaterialListImportDTO> importDTOS, String username) {
        List<CustomerMaterialListEntity> materialListEntities = new ArrayList<>();
        List<String> isSameMaterial = new ArrayList<>();
        for (CustomerMaterialListImportDTO entity : importDTOS) {
            StringBuilder stringBuilder = new StringBuilder();
            String key = entity.getCustomerCode() + Constant.UNDERLINE + entity.getMaterialCode();
            if (StringUtils.isBlank(entity.getCustomerCode())) {
                stringBuilder.append("客户编号不能为空;");
            }
            LambdaQueryWrapper<CustomerEntity> cusWrapper = new LambdaQueryWrapper<>();
            cusWrapper.eq(CustomerEntity::getCustomerCode, entity.getCustomerCode());
            Long customerCount = customerMapper.selectCount(cusWrapper);
            if (customerCount == 0) {
                stringBuilder.append("客户编号不存在;");
            }
            if (StringUtils.isBlank(entity.getMaterialCode())) {
                stringBuilder.append("物料编号不能为空;");
            }
            Long materialCount = materialService.lambdaQuery().eq(MaterialEntity::getCode, entity.getMaterialCode()).count();
            if (materialCount == 0) {
                stringBuilder.append("物料不存在;");
            }
            // 同个客户下物料编码不能重复
            Long customerMaterialCount = this.lambdaQuery().eq(CustomerMaterialListEntity::getCustomerCode, entity.getCustomerCode())
                    .eq(CustomerMaterialListEntity::getMaterialCode, entity.getMaterialCode())
                    .count();
            if (customerMaterialCount > 0) {
                stringBuilder.append("该客户下重复添加物料;");
            }
            if (isSameMaterial.contains(key)) {
                stringBuilder.append("同个客户下物料编码不能重复;");
            }
            if(!StringUtils.isNumeric(entity.getPrice())) {
                stringBuilder.append("价格必须为数值型;");
            }
            if (stringBuilder.toString().isEmpty()) {
                stringBuilder.append("导入成功");
                CustomerMaterialListEntity materialListEntity = new CustomerMaterialListEntity();
                BeanUtils.copyProperties(entity, materialListEntity);
                // 补齐对象
                materialListEntity.setUpdateBy(username);
                materialListEntity.setCreateBy(username);
                materialListEntity.setUpdateTime(new Date());
                materialListEntity.setCreateTime(Objects.nonNull(entity.getCreateTime()) ? entity.getCreateTime() : new Date());
                materialListEntity.setState(CustomerMaterialListStateEnum.getCodeByName(materialListEntity.getStateName()));
                materialListEntity.setPrice(Double.valueOf(entity.getPrice()));
                materialListEntity.setCustomerMaterialExtendFieldOne(entity.getCustomerMaterialExtendFieldOne());
                materialListEntity.setCustomerMaterialExtendFieldTwo(entity.getCustomerMaterialExtendFieldTwo());
                materialListEntity.setCustomerMaterialExtendFieldThree(entity.getCustomerMaterialExtendFieldThree());
                materialListEntity.setCustomerMaterialExtendFieldFour(entity.getCustomerMaterialExtendFieldFour());
                materialListEntity.setCustomerMaterialExtendFieldFive(entity.getCustomerMaterialExtendFieldFive());
                materialListEntity.setCustomerMaterialExtendFieldSix(entity.getCustomerMaterialExtendFieldSix());
                materialListEntity.setCustomerMaterialExtendFieldSeven(entity.getCustomerMaterialExtendFieldSeven());
                materialListEntity.setCustomerMaterialExtendFieldEight(entity.getCustomerMaterialExtendFieldEight());
                materialListEntity.setCustomerMaterialExtendFieldNine(entity.getCustomerMaterialExtendFieldNine());
                materialListEntity.setCustomerMaterialExtendFieldTen(entity.getCustomerMaterialExtendFieldTen());
                materialListEntities.add(materialListEntity);
                isSameMaterial.add(key);
            }
            entity.setResult(stringBuilder.toString());
        }
        return materialListEntities;
    }
}
