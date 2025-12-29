package com.yelink.dfs.service.impl.order;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.Constant;
import com.yelink.dfs.constant.ImportTypeEnum;
import com.yelink.dfs.constant.ReportFormConstant;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.constant.user.CustomerStateEnum;
import com.yelink.dfs.entity.common.ImportDataRecordEntity;
import com.yelink.dfs.entity.order.CounterpartEntity;
import com.yelink.dfs.entity.order.CustomerAddressEntity;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.order.CustomerMaterialListEntity;
import com.yelink.dfs.entity.order.dto.CounterpartDTO;
import com.yelink.dfs.entity.order.dto.CustomerImportDTO;
import com.yelink.dfs.entity.order.dto.CustomerProfileExcelDTO;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.sys.SysAreaEntity;
import com.yelink.dfs.entity.sys.SysCityEntity;
import com.yelink.dfs.entity.sys.SysProvinceEntity;
import com.yelink.dfs.entity.user.DepartmentEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.order.CustomerMapper;
import com.yelink.dfs.mapper.user.SysUserMapper;
import com.yelink.dfs.open.v1.production.dto.CustomerAddressDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerInsertOrUpdateDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialInsertDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerMaterialListInsertDTO;
import com.yelink.dfs.open.v1.production.dto.CustomerSelectDTO;
import com.yelink.dfs.open.v2.common.constant.BatchOperationErrorType;
import com.yelink.dfs.open.v2.common.util.BatchOperationResultBuilder;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDeleteDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchDeleteDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchInsertDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialBatchUpdateDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerMaterialDetailQueryDTO;
import com.yelink.dfs.open.v2.customer.dto.CustomerQueryDTO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchDeleteResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchInsertResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerBatchUpdateResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerFieldDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialBatchOperationResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialDetailVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerMaterialSyncResultVO;
import com.yelink.dfs.open.v2.customer.vo.CustomerSyncResultVO;
import com.yelink.dfs.provider.FastDfsClientService;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.approve.config.ApproveConfigService;
import com.yelink.dfs.service.common.ImportDataRecordService;
import com.yelink.dfs.service.common.ImportProgressService;
import com.yelink.dfs.service.common.UploadService;
import com.yelink.dfs.service.order.CustomerAddressService;
import com.yelink.dfs.service.order.CustomerMaterialListService;
import com.yelink.dfs.service.order.CustomerService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.sys.SysAreaService;
import com.yelink.dfs.service.sys.SysCityService;
import com.yelink.dfs.service.sys.SysProvinceService;
import com.yelink.dfs.service.user.DepartmentService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RedisKeyPrefix;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.approve.config.ApprovalStatusEnum;
import com.yelink.dfscommon.constant.approve.config.ApproveModuleEnum;
import com.yelink.dfscommon.constant.dfs.UploadFileCodeEnum;
import com.yelink.dfscommon.dto.ApproveBatchDTO;
import com.yelink.dfscommon.dto.ExcelTemplateSetDTO;
import com.yelink.dfscommon.dto.ImportProgressDTO;
import com.yelink.dfscommon.dto.dfs.CustomerMaterialByMaterialDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.exception.BatchOperationException;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelTemplateImportUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import com.yelink.dfscommon.utils.FieldUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.MathUtil;
import com.yelink.dfscommon.utils.PathUtils;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.io.FileUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.io.support.PathMatchingResourcePatternResolver;
import org.springframework.core.io.support.ResourcePatternResolver;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author xiong
 * @Date 2021-04-06 21:00
 */
@Slf4j
@Service
public class CustomerServiceImpl extends ServiceImpl<CustomerMapper, CustomerEntity> implements CustomerService {
    @Resource
    private SysUserService sysUserService;
    @Resource
    private DepartmentService departmentService;
    @Resource
    private ApproveConfigService approveConfigService;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private CustomerMapper customerMapper;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private NumberRuleService numberRuleService;
    @Resource
    private SysUserMapper sysUserMapper;
    @Resource
    private FastDfsClientService fastDfsClientService;
    @Resource
    protected RedisTemplate<String, Object> redisTemplate;
    @Resource
    private ImportDataRecordService importDataRecordService;
    @Resource
    @Lazy
    private CustomerMaterialListService customerMaterialListService;
    @Resource
    @Lazy
    private MaterialService materialService;
    @Resource
    @Lazy
    private CustomerAddressService customerAddressService;
    @Resource
    private UploadService uploadService;
    @Resource
    private ImportProgressService importProgressService;
    @Resource
    private SysProvinceService sysProvinceService;
    @Resource
    private SysCityService sysCityService;
    @Resource
    private SysAreaService sysAreaService;


    @Override
    public Page<CustomerEntity> list(CustomerSelectDTO selectDTO) {
        LambdaQueryWrapper<CustomerEntity> lambda = new LambdaQueryWrapper<>();
        lambda
                .like(StringUtils.isNotBlank(selectDTO.getCustomerCode()), CustomerEntity::getCustomerCode, selectDTO.getCustomerCode())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerName()), CustomerEntity::getCustomerName, selectDTO.getCustomerName())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerContacts()), CustomerEntity::getCustomerContacts, selectDTO.getCustomerContacts())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerMobile()), CustomerEntity::getCustomerMobile, selectDTO.getCustomerMobile())
//                .like(StringUtils.isNotBlank(selectDTO.getCustomerAddr()), CustomerEntity::getCustomerAddr, selectDTO.getCustomerAddr())
//                .like(StringUtils.isNotBlank(selectDTO.getEmail()), CustomerEntity::getEmail, selectDTO.getEmail())
                .like(StringUtils.isNotBlank(selectDTO.getCompanyAddress()), CustomerEntity::getCompanyAddress, selectDTO.getCompanyAddress())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerPriority()), CustomerEntity::getCustomerPriority, selectDTO.getCustomerPriority())
//                .like(StringUtils.isNotBlank(selectDTO.getCustomerCategory()), CustomerEntity::getCustomerCategory, selectDTO.getCustomerCategory())
                .like(StringUtils.isNotBlank(selectDTO.getCompanyType()), CustomerEntity::getCompanyType, selectDTO.getCompanyType())
//                .like(StringUtils.isNotBlank(selectDTO.getCompanyProperty()), CustomerEntity::getCompanyProperty, selectDTO.getCompanyProperty())
                .like(StringUtils.isNotBlank(selectDTO.getCompanyNumber()), CustomerEntity::getCompanyNumber, selectDTO.getCompanyNumber())
                .like(StringUtils.isNotBlank(selectDTO.getBankAccount()), CustomerEntity::getBankAccount, selectDTO.getBankAccount())
                .like(StringUtils.isNotBlank(selectDTO.getBankNumber()), CustomerEntity::getBankNumber, selectDTO.getBankNumber())
                .like(StringUtils.isNotBlank(selectDTO.getDutyParagraph()), CustomerEntity::getDutyParagraph, selectDTO.getDutyParagraph())
                .like(StringUtils.isNotBlank(selectDTO.getRemark()), CustomerEntity::getRemark, selectDTO.getRemark())
                .like(StringUtils.isNotBlank(selectDTO.getSalesman()), CustomerEntity::getSalesman, selectDTO.getSalesman())
                .like(StringUtils.isNotBlank(selectDTO.getCompanyScale()), CustomerEntity::getCompanyScale, selectDTO.getCompanyScale())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldOne()), CustomerEntity::getCustomerExtendFieldOne, selectDTO.getCustomerExtendFieldOne())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldTwo()), CustomerEntity::getCustomerExtendFieldTwo, selectDTO.getCustomerExtendFieldTwo())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldThree()), CustomerEntity::getCustomerExtendFieldThree, selectDTO.getCustomerExtendFieldThree())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldFour()), CustomerEntity::getCustomerExtendFieldFour, selectDTO.getCustomerExtendFieldFour())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldFive()), CustomerEntity::getCustomerExtendFieldFive, selectDTO.getCustomerExtendFieldFive())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldSix()), CustomerEntity::getCustomerExtendFieldSix, selectDTO.getCustomerExtendFieldSix())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldSeven()), CustomerEntity::getCustomerExtendFieldSeven, selectDTO.getCustomerExtendFieldSeven())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldEight()), CustomerEntity::getCustomerExtendFieldEight, selectDTO.getCustomerExtendFieldEight())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldNine()), CustomerEntity::getCustomerExtendFieldNine, selectDTO.getCustomerExtendFieldNine())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerExtendFieldTen()), CustomerEntity::getCustomerExtendFieldTen, selectDTO.getCustomerExtendFieldTen())
                .like(StringUtils.isNotBlank(selectDTO.getCustomerEmail()), CustomerEntity::getCustomerEmail, selectDTO.getCustomerEmail())
                .in(!CollectionUtils.isEmpty(selectDTO.getCustomerCodes()), CustomerEntity::getCustomerCode, selectDTO.getCustomerCodes())
                .between(StringUtils.isNoneBlank(selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime()), CustomerEntity::getCreateTime, selectDTO.getCreateStartTime(), selectDTO.getCreateEndTime());

        // 处理业务员简称查询
        if (StringUtils.isNotBlank(selectDTO.getSalesmanNickName())) {
            List<String> usernames = sysUserService.lambdaQuery()
                    .select(SysUserEntity::getUsername)
                    .like(SysUserEntity::getNickname, selectDTO.getSalesmanNickName())
                    .list().stream().map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(usernames)) {
                lambda.in(CustomerEntity::getSalesman, usernames);
            } else {
                // 如果没有找到匹配的用户，返回空结果
                lambda.eq(CustomerEntity::getCustomerId, -1);
            }
        }

        // 处理业务员手机号查询
        if (StringUtils.isNotBlank(selectDTO.getSalesmanMobile())) {
            List<String> usernames = sysUserService.lambdaQuery()
                    .select(SysUserEntity::getUsername)
                    .like(SysUserEntity::getMobile, selectDTO.getSalesmanMobile())
                    .list().stream().map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(usernames)) {
                lambda.in(CustomerEntity::getSalesman, usernames);
            } else {
                // 如果没有找到匹配的用户，返回空结果
                lambda.eq(CustomerEntity::getCustomerId, -1);
            }
        }

        // 处理创建人查询
        if (StringUtils.isNotBlank(selectDTO.getCreateByName())) {
            List<String> usernames = sysUserService.lambdaQuery()
                    .select(SysUserEntity::getUsername)
                    .like(SysUserEntity::getNickname, selectDTO.getCreateByName())
                    .list().stream().map(SysUserEntity::getUsername)
                    .collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(usernames)) {
                lambda.in(CustomerEntity::getCreateBy, usernames);
            } else {
                // 如果没有找到匹配的用户，返回空结果
                lambda.eq(CustomerEntity::getCustomerId, -1);
            }
        }

        if (StringUtils.isNotBlank(selectDTO.getCusState())) {
            List<Integer> states = Arrays.stream(selectDTO.getCusState().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            lambda.in(CustomerEntity::getCusState, states);
        }
        if (StringUtils.isNotBlank(selectDTO.getApprovalStatus())) {
            List<Integer> states = Arrays.stream(selectDTO.getApprovalStatus().split(Constant.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            lambda.in(CustomerEntity::getApprovalStatus, states);
        }
        List<String> sortColumnsSqlList = new ArrayList<>();
        //排序，后续有空改成统一排序
        if (CollUtil.isNotEmpty(selectDTO.getSortList())) {
            // 处理排序字段
            selectDTO.getSortList().forEach(sortDTO -> {
                switch (sortDTO.getColumn()) {
                    case "customer_code", "customer_name", "salesman", "customer_priority":
                        sortColumnsSqlList.add(sortDTO.getColumn() + " COLLATE utf8mb4_zh_0900_as_cs " + (Boolean.TRUE.equals(sortDTO.getDesc()) ? "desc" : "asc"));
                        break;
                    default:
                        sortColumnsSqlList.add(sortDTO.getColumn() + (Boolean.TRUE.equals(sortDTO.getDesc()) ? " desc" : " asc"));
                        break;
                }
            });
        }
        //如果排序字段中没有包含create_time，默认按create_time排序
        if (CollUtil.isEmpty(selectDTO.getSortList()) || selectDTO.getSortList().stream().noneMatch(s -> "create_time".equals(s.getColumn()))) {
            sortColumnsSqlList.add("create_time desc");
        }
        if (CollUtil.isNotEmpty(sortColumnsSqlList)) {
            lambda.last(" ORDER BY "+String.join(", ", sortColumnsSqlList));
        }
        Page<CustomerEntity> page = this.page(selectDTO.buildPage(), lambda);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        setStateAndNameForList(page.getRecords());
        loadCustomerAddresses(page.getRecords());
        return page;
    }

    /**
     * 展示名称
     */
    private void setStateAndNameForList(List<CustomerEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }
        Set<String> usernameSet = records.stream().map(CustomerEntity::getSalesman).filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        usernameSet.addAll(records.stream().map(CustomerEntity::getApprover).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        usernameSet.addAll(records.stream().map(CustomerEntity::getActualApprover).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        usernameSet.addAll(records.stream().map(CustomerEntity::getCreateBy).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        usernameSet.addAll(records.stream().map(CustomerEntity::getUpdateBy).filter(StringUtils::isNotBlank).collect(Collectors.toSet()));
        Map<String, String> nickNames = sysUserService.getUserNameNickMap(new ArrayList<>(usernameSet));
        Map<String, String> signatureUrlMap = sysUserService.getSignatureUrlMap(new ArrayList<>(usernameSet));
        Map<String, SysUserEntity> userMap = sysUserService.getUserMap(new ArrayList<>(usernameSet));

        // 客户关联的地址
        Map<Integer, List<CustomerAddressEntity>> customerIdAddressMap = customerAddressService.lambdaQuery()
                .in(CustomerAddressEntity::getCustomerId, records.stream().map(CustomerEntity::getCustomerId).collect(Collectors.toList()))
                .list().stream().collect(Collectors.groupingBy(CustomerAddressEntity::getCustomerId));

        for (CustomerEntity entity : records) {
            SysUserEntity sysUserEntity = userMap.get(entity.getSalesman());
            entity.setStateName(CustomerStateEnum.getNameByCode(entity.getCusState()));
            entity.setApprovalStatusName(ApprovalStatusEnum.getNameByCode(entity.getApprovalStatus()));
            entity.setSalesmanNickName(nickNames.getOrDefault(entity.getSalesman(), entity.getSalesman()));
            entity.setSalesmanMobile(Objects.nonNull(sysUserEntity) ? sysUserEntity.getMobile() : "");
            entity.setApproverName(nickNames.getOrDefault(entity.getApprover(), entity.getApprover()));
            entity.setActualApproverName(nickNames.getOrDefault(entity.getActualApprover(), entity.getActualApprover()));
            entity.setActualApproverSignatureUrl(signatureUrlMap.get(entity.getActualApprover()));
            entity.setCreateByName(nickNames.getOrDefault(entity.getCreateBy(), entity.getCreateBy()));
            entity.setUpdateByName(nickNames.getOrDefault(entity.getUpdateBy(), entity.getUpdateBy()));
//            entity.setCustomerAddressList(customerIdAddressMap.get(entity.getCustomerId()));
            List<CustomerAddressEntity> addressList = customerIdAddressMap.get(entity.getCustomerId());
            if (!CollectionUtils.isEmpty(addressList)) {
                for (CustomerAddressEntity address : addressList) {
                    // 设置customerAddress = 省份名称+城市名称+区域名称+详细地址
                    StringBuilder customerAddress = new StringBuilder();
                    if (StringUtils.isNotBlank(address.getProvinceName())) {
                        customerAddress.append(address.getProvinceName());
                    }
                    if (StringUtils.isNotBlank(address.getCityName())) {
                        customerAddress.append(address.getCityName());
                    }
                    if (StringUtils.isNotBlank(address.getAreaName())) {
                        customerAddress.append(address.getAreaName());
                    }
                    if (StringUtils.isNotBlank(address.getDetailAddress())) {
                        customerAddress.append(address.getDetailAddress());
                    }
                    address.setCustomerAddress(customerAddress.toString());
                }
            }
            entity.setCustomerAddressList(addressList);
        }
    }

    /**
     * 加载客户地址信息
     */
    private void loadCustomerAddresses(List<CustomerEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }

        // 获取所有客户ID
        List<Integer> customerIds = records.stream()
                .map(CustomerEntity::getCustomerId)
                .collect(Collectors.toList());

        // 批量查询客户地址
        List<CustomerAddressEntity> addresses = customerAddressService.lambdaQuery()
                .in(CustomerAddressEntity::getCustomerId, customerIds)
                .list();

        // 计算customerAddress字段
        for (CustomerAddressEntity address : addresses) {
            StringBuilder customerAddress = new StringBuilder();
            if (StringUtils.isNotBlank(address.getProvinceName())) {
                customerAddress.append(address.getProvinceName());
            }
            if (StringUtils.isNotBlank(address.getCityName())) {
                customerAddress.append(address.getCityName());
            }
            if (StringUtils.isNotBlank(address.getAreaName())) {
                customerAddress.append(address.getAreaName());
            }
            if (StringUtils.isNotBlank(address.getDetailAddress())) {
                customerAddress.append(address.getDetailAddress());
            }
            address.setCustomerAddress(customerAddress.toString());
        }

        // 按客户ID分组
        Map<Integer, List<CustomerAddressEntity>> addressMap = addresses.stream()
                .collect(Collectors.groupingBy(CustomerAddressEntity::getCustomerId));

        // 设置客户地址列表
        for (CustomerEntity entity : records) {
            List<CustomerAddressEntity> customerAddresses = addressMap.get(entity.getCustomerId());
            entity.setCustomerAddressList(customerAddresses != null ? customerAddresses : new ArrayList<>());
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerEntity addCustomer(CustomerEntity entity) {
        //邮箱重复校验
        insertCheckEmailRepeat(entity);
        // 客户编码生成逻辑调整
        Map<String, String> numberMap = new HashMap<>();
        Map<String, String> relatedMap = new HashMap<>();
        if (StringUtils.isNotBlank(entity.getSalesman())) {
            DepartmentEntity departmentEntity = departmentService.lambdaQuery().eq(DepartmentEntity::getResponsibleName, entity.getSalesman()).last("limit 1").one();
            if (Objects.nonNull(departmentEntity)) {
                numberMap.put("23", departmentEntity.getDepartmentCode());
                relatedMap.put("departmentCode", departmentEntity.getDepartmentCode());
            }
        }

        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder()
                    .id(entity.getNumberRuleId())
                    .numberMap(numberMap)
                    .relatedMap(relatedMap);

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getCustomerCode())) {
                Map<String, String> artificialMap = new HashMap<>(numberMap);
                artificialMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getCustomerCode());
                ruleSeqBuilder.numberMap(artificialMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, CustomerEntity::getCustomerCode);
            entity.setCustomerCode(uniqueCode);
            // 只检查名称重复，编码已由通用服务保证唯一
//            checkNameRepeat(entity);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getCustomerCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查编码和名称重复
                repeatCheck(entity);
            }
        }

        entity.setCreateTime(Objects.nonNull(entity.getCreateTime()) ? entity.getCreateTime() : new Date());
        entity.setUpdateTime(Objects.nonNull(entity.getUpdateTime()) ? entity.getUpdateTime() : new Date());
        entity.setCusState(CustomerStateEnum.CREATED.getCode());
        // 如果需要审批，则缺省为待审核状态
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }
        this.save(entity);
        // 保存客户关联地址
        customerAddressService.saveRelateCustomerAddress(entity);
        // 调用新增客户资料的方法时，推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CUSTOMER_ADD_MESSAGE);
        return entity;
    }

    /**
     * 编号、名称重复判断
     */
    private void repeatCheck(CustomerEntity entity) {
//        //重复名称判断
//        Long count = this.lambdaQuery().eq(CustomerEntity::getCustomerName, entity.getCustomerName()).count();
//        if (count > 0) {
//            throw new ResponseException(RespCodeEnum.CUSTOMER_NAME_REPEAT);
//        }
        //重复编号判断
        LambdaQueryWrapper<CustomerEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CustomerEntity::getCustomerCode, entity.getCustomerCode());
        CustomerEntity customerEntity = getOne(wrapper);
        if (customerEntity != null) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_CODE_REPEAT);
        }

    }


    /**
     * 新增客户时邮箱重复判断
     *
     * @param entity
     */
    private void insertCheckEmailRepeat(CustomerEntity entity) {
        // 重复邮箱判断（只检查非空邮箱）
        if (StringUtils.isNotBlank(entity.getCustomerEmail())) {
            LambdaQueryWrapper<CustomerEntity> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(CustomerEntity::getCustomerEmail, entity.getCustomerEmail());

            Long emailCount = this.count(emailWrapper);
            if (emailCount > 0) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_EMAIL_REPEAT);
            }
        }
    }

    /**
     * 修改客户时邮箱重复判断
     * 更新时排除自身
     *
     * @param entity
     */
    private void updateCheckEmailRepeat(CustomerEntity entity) {
        if (StringUtils.isNotBlank(entity.getCustomerEmail())) {
            LambdaQueryWrapper<CustomerEntity> emailWrapper = new LambdaQueryWrapper<>();
            emailWrapper.eq(CustomerEntity::getCustomerEmail, entity.getCustomerEmail())
                    .ne(entity.getCustomerId() != null, CustomerEntity::getCustomerId, entity.getCustomerId()); // 更新时排除自身

            Long emailCount = this.count(emailWrapper);
            if (emailCount > 0) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_EMAIL_REPEAT);
            }
        }
    }

    private void checkNameRepeat(CustomerEntity entity) {
        //重复名称判断
        Long count = this.lambdaQuery().eq(CustomerEntity::getCustomerName, entity.getCustomerName()).count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_NAME_REPEAT);
        }
    }

    /**
     * 验证客户名称是否重复（用于更新操作，排除当前客户）
     *
     * @param name              客户名称
     * @param currentCustomerId 当前客户ID
     * @throws ResponseException 如果名称重复
     */
    private void validateCustomerNameForUpdate(String name, Integer currentCustomerId) {
        if (StringUtils.isNotBlank(name)) {
            Long count = this.lambdaQuery()
                    .eq(CustomerEntity::getCustomerName, name)
                    .ne(CustomerEntity::getCustomerId, currentCustomerId)
                    .count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_NAME_REPEAT);
            }
        }
    }

    /**
     * 验证客户状态是否为有效值
     *
     * @param newState 新状态
     * @throws ResponseException 如果状态不是有效的枚举值
     */
    private void validateCustomerStateChange(Integer newState) {
        // 校验新状态是否为有效的枚举值
        if (newState != null && CustomerStateEnum.getNameByCode(newState) == null) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_STATE_CHANGE_NOT_ALLOWED
                    .fmtDes("客户状态值无效：" + newState));
        }
    }

    /**
     * 批量新增时的客户字段校验
     *
     * @param entity       客户实体
     * @param allCustomers 所有客户列表（用于检查同步的数据重复）
     * @throws ResponseException 如果校验失败
     */
    private void validateCustomerForBatchInsert(CustomerEntity entity, List<CustomerInsertOrUpdateDTO> allCustomers) {
        // 1. 校验客户名称是否在数据库中重复
        if (StringUtils.isNotBlank(entity.getCustomerName())) {
            Long count = this.lambdaQuery().eq(CustomerEntity::getCustomerName, entity.getCustomerName()).count();
            if (count > 0) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_NAME_REPEAT);
            }

            // 2. 校验客户名称是否在当前批次中重复
            long batchCount = allCustomers.stream()
                    .filter(dto -> entity.getCustomerName().equals(dto.getCustomerName()))
                    .count();
            if (batchCount > 1) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_NAME_REPEAT.fmtDes("同步的数据中客户名称重复"));
            }
        }

        // 3. 校验客户状态是否有效
        if (entity.getCusState() != null && CustomerStateEnum.getNameByCode(entity.getCusState()) == null) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_STATE_CHANGE_NOT_ALLOWED
                    .fmtDes("客户状态值无效：" + entity.getCusState()));
        }
        // 3. 新增邮箱重复检查（数据库和批次内）
        if (StringUtils.isNotBlank(entity.getCustomerEmail())) {
            // 检查数据库中的重复
            Long emailCount = this.lambdaQuery()
                    .eq(CustomerEntity::getCustomerEmail, entity.getCustomerEmail())
                    .count();
            if (emailCount > 0) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_EMAIL_REPEAT);
            }

            // 检查批次内的重复
            long emailBatchCount = allCustomers.stream()
                    .filter(dto -> entity.getCustomerEmail().equals(dto.getCustomerEmail()))
                    .count();
            if (emailBatchCount > 1) {
                throw new ResponseException(RespCodeEnum.CUSTOMER_EMAIL_REPEAT.fmtDes("批次内邮箱重复"));
            }
        }

    }

    /**
     * 新增生效客户档案
     *
     * @param entity
     * @return
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerEntity addReleasedCustomer(CustomerEntity entity) {
        if (approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode())) {
            throw new ResponseException(RespCodeEnum.ORDER_NEED_TO_APPROVE);
        }
        CustomerEntity customerEntity = addCustomer(entity);
        entity.setCusState(CustomerStateEnum.RELEASED.getCode());
        updateCustomer(entity);
        return customerEntity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerEntity deleteCustomerById(Integer id) {
        CustomerEntity entity = getById(id);
        // 生效状态的客户不允许删除
        if (CustomerStateEnum.RELEASED.getCode() == entity.getCusState()) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_STATE_NOT_ALLOWED_DELETE.fmtDes(entity.getCustomerCode()));
        }
        removeById(id);
        // 删除客户关联地址
        customerAddressService.removeRelateCustomerAddress(id);
        // 客户物料清单也需要一起清楚
        customerMaterialListService.lambdaUpdate()
                .eq(CustomerMaterialListEntity::getCustomerCode, entity.getCustomerCode())
                .remove();
        //如果客户档案信息删除的时候，则发布事件消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CUSTOMER_DELETE_MESSAGE);
        return entity;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCustomer(CustomerEntity entity) {
        //重复邮箱判断（只检查非空邮箱）
        updateCheckEmailRepeat(entity);

        CustomerEntity oldEntity = getById(entity.getCustomerId());
        if (oldEntity == null) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_IS_NOT_EXIST);
        }

//        // 校验客户名称是否重复（排除当前客户）
//        validateCustomerNameForUpdate(entity.getCustomerName(), entity.getCustomerId());

        // 校验客户状态变更是否允许
        validateCustomerStateChange(entity.getCusState());

        //如果是驳回状态,修改数据后变更为待审核状态。此处只要是创建状态,状态改为待审批可覆盖这个需求
        if (entity.getCusState() == CustomerStateEnum.CREATED.getCode()
                && approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode())) {
            entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
        }

        //开启审批后不可直接将创建状态改为生效
        boolean enableApproval = approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode());
        if (enableApproval
                && Objects.equals(CustomerStateEnum.CREATED.getCode(), oldEntity.getCusState())
                && Objects.equals(CustomerStateEnum.RELEASED.getCode(), entity.getCusState())) {
            throw new ResponseException(RespCodeEnum.DFS_WORK_ORDER_MATERIAL_LIST_CANNOT_MODIFY_FROM_CREATE_TO_EFFECTIVE_AFTER_APPROVAL);
        }

        entity.setUpdateTime(new Date());
        updateById(entity);
        // 保存客户关联地址
        customerAddressService.saveRelateCustomerAddress(entity);
        //如果客户档案信息变更的时候，则发布事件消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CUSTOMER_UPDATE_MESSAGE);
        //
        if (!oldEntity.getCusState().equals(entity.getCusState())) {
            // 如果状态发生变更，需要发布状态变更消息
            messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_STATE_TOPIC, KafkaMessageTypeEnum.CUSTOMER_STATUS_CHANGE_MESSAGE);
        }
        return true;
    }

    @Override
    public List<CommonType> getAllState() {
        CustomerStateEnum[] values = CustomerStateEnum.values();
        List<CommonType> states = new ArrayList<>();
        for (CustomerStateEnum stateEnum : values) {
            states.add(CommonType.builder().code(stateEnum.getCode()).name(stateEnum.getName()).build());
        }
        return states;
    }

    @Override
    public CustomerEntity detail(Integer id) {
        CustomerEntity entity = this.getById(id);
        if (entity == null) {
            return null;
        }
        setStateAndNameForList(Stream.of(entity).collect(Collectors.toList()));
        return entity;
    }

    @Override
    public void approve(Integer approvalStatus, String approvalSuggestion, Integer id, String username) {
        if (id == null) {
            return;
        }
        LambdaQueryWrapper<CustomerEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.select(CustomerEntity::getCustomerId, CustomerEntity::getCusState, CustomerEntity::getApprovalStatus)
                .eq(CustomerEntity::getCustomerId, id);
        CustomerEntity entity = this.getOne(wrapper);
        if (entity == null || entity.getCusState() == null) {
            return;
        }
        Integer preApprovalStatus = entity.getApprovalStatus();
        if (preApprovalStatus == null) {
            preApprovalStatus = entity.getCusState().equals(CustomerStateEnum.CREATED.getCode()) ?
                    ApprovalStatusEnum.TO_BE_APPROVAL.getCode() : ApprovalStatusEnum.REJECTED.getCode();
        }
        boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();

        boolean toReject = approvalStatus == ApprovalStatusEnum.REJECTED.getCode()
                && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
        if (toApproved || toReject) {
            LambdaUpdateWrapper<CustomerEntity> uw = new LambdaUpdateWrapper<>();
            uw.eq(CustomerEntity::getCustomerId, id)
                    .set(CustomerEntity::getApprovalStatus, approvalStatus)
                    .set(CustomerEntity::getApprovalSuggestion, approvalSuggestion)
                    .set(CustomerEntity::getActualApprover, username)
                    .set(CustomerEntity::getApprovalTime, new Date());
            if (toApproved) {
                uw.set(CustomerEntity::getCusState, CustomerStateEnum.RELEASED.getCode());
            }
            this.update(uw);
        }
    }

    @Override
    public void approveBatch(ApproveBatchDTO dto) {
        //批量审批只支持当前用户审批自己的单子 ——1.8.7版本
        List<Integer> ids = dto.getIds();
        Integer approvalStatus = dto.getApprovalStatus();
        if (CollectionUtils.isEmpty(ids) || approvalStatus == null) {
            return;
        }
        List<CustomerEntity> entities = this.listByIds(ids);
//        List<String> approvers = entities.stream().map(CustomerEntity::getApprover).distinct().collect(Collectors.toList());
//        approvers.remove(dto.getActualApprover());
//        if (!CollectionUtils.isEmpty(approvers)) {
//            throw new ResponseException(RespCodeEnum.CURRENT_USER_CAN_ONLY_APPROVED_HIS_OWN);
//        }
        List<CustomerEntity> list = entities.stream().filter(o -> CustomerStateEnum.CREATED.getCode() == o.getCusState())
                .peek(o -> {
                    if (o.getApprovalStatus() == null) {
                        o.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
                    }
                })
                .filter(o -> o.getApprovalStatus().equals(ApprovalStatusEnum.TO_BE_APPROVAL.getCode()))
                .collect(Collectors.toList());
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        Date date = new Date();
        for (CustomerEntity entity : list) {
            Integer preApprovalStatus = entity.getApprovalStatus();
            entity.setApprovalStatus(dto.getApprovalStatus());
            entity.setApprovalSuggestion(dto.getApprovalSuggestion());
            entity.setActualApprover(dto.getActualApprover());
            entity.setApprovalTime(date);

            boolean toApproved = approvalStatus == ApprovalStatusEnum.APPROVED.getCode()
                    && preApprovalStatus == ApprovalStatusEnum.TO_BE_APPROVAL.getCode();
            if (toApproved) {
                entity.setCusState(CustomerStateEnum.RELEASED.getCode());
            }
        }
        this.updateBatchById(list);
    }

    /**
     * 新增客户档案对接人信息
     *
     * @param counterpartDTO
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insertCounterpart(CounterpartDTO counterpartDTO, String type) {
        //删除历史的客户对接列表
        customerMapper.deleteCounterpartByType(type);
        for (Integer integer : counterpartDTO.getUserIds()) {
            CounterpartEntity counterpartEntity = CounterpartEntity.builder()
                    .userId(integer)
                    .type(type)
                    .build();
            customerMapper.insertCounterparts(counterpartEntity);
        }
    }

    /**
     * 获得客户档案对接人信息
     *
     * @param type 对接表类型  客户、供应商档案
     *             isEnable   有值时只查询对接人配置信息
     * @return
     */
    @Override
    public List<CounterpartEntity> getCounterparts(String type, String isEnable) {
        List<CounterpartEntity> counterparts = customerMapper.getCounterparts(type);
        counterparts.forEach(counterpartEntity -> {
            SysUserEntity sysUserEntity = sysUserService.selectById(counterpartEntity.getUserId());
            if (sysUserEntity != null) {
                counterpartEntity.setUserName(sysUserEntity.getUsername());
                counterpartEntity.setNickName(sysUserEntity.getNickname());
                counterpartEntity.setDepartmentId(sysUserEntity.getDepartmentId());
                counterpartEntity.setDepartmentName(sysUserEntity.getDepartmentName());
                counterpartEntity.setMobile(sysUserEntity.getMobile());
            }
        });
        //当客户档案对接人为空时取用户信息
        if (CollectionUtils.isEmpty(counterparts) && StringUtils.isBlank(isEnable)) {
            List<SysUserEntity> sysUserEntities = sysUserService.selectList();
            for (SysUserEntity sysUserEntity : sysUserEntities) {
                CounterpartEntity counterpartEntity = CounterpartEntity.builder()
                        .userName(sysUserEntity.getUsername())
                        .nickName(sysUserEntity.getNickname())
                        .departmentId(sysUserEntity.getDepartmentId())
                        .departmentName(sysUserEntity.getDepartmentName())
                        .mobile(sysUserEntity.getMobile())
                        .build();
                counterparts.add(counterpartEntity);
            }
        }
        return counterparts;
    }

    /**
     * 下载客户档案模板
     */
    @Override
    public void exportTemplate(HttpServletResponse response) {
        String fileName;
        InputStream inputStream = null;
        try {
            //从项目中获取默认模板
            fileName = ReportFormConstant.DEFAULT_CUSTOMER_TEMPLATE + Constant.XLSX;
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template" + File.separator + fileName);
            if (!resource.exists()) {
                throw new ResponseException(RespCodeEnum.TEMPLATE_NOT_EXIST);
            }
            inputStream = resource.getInputStream();
            ExcelTemplateImportUtil.responseToClient(response, inputStream, "客户档案导入模板" + Constant.XLSX);
        } catch (Exception e) {
            log.error("中文转码失败", e);
            throw new ResponseException(RespCodeEnum.FILE_DOWNLOAD_FAILED);
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 客户档案信息导入
     *
     * @return
     */
    @Async
    @Override
    public void uploadCustomerList(MultipartFile multipartFile, String username) {
        String importUrl = null;
        InputStream inputStream = null;
        try {
            inputStream = multipartFile.getInputStream();
            List<CustomerImportDTO> customerEntities = EasyExcelUtil.read(inputStream, CustomerImportDTO.class, 1, 2);
            //数据校验
            List<CustomerEntity> checkCustomers = checkCustomers(customerEntities, username);
            //校验结果上传服务器
            importUrl = fastDfsClientService.listToExcelUploadTo(customerEntities, CustomerImportDTO.class, username);
            //保存数据
            saveData(customerEntities, checkCustomers, username, importUrl);
        } catch (Exception e) {
            log.error("excel导入数据错误", e);
            Object importObj = redisTemplate.opsForValue().get(RedisKeyPrefix.CUSTOMER_IMPORT_PROGRESS);
            ImportProgressDTO build;
            if (importObj != null) {
                build = JSONObject.parseObject((String) importObj, ImportProgressDTO.class);
            } else {
                build = ImportProgressDTO.builder().progress(1.0).build();
            }
            if (e instanceof DataIntegrityViolationException) {
                build.setExecutionDescription("导入数据超出合法长度，请确认");
            }
            build.setExecutionStatus(true);
            redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        } finally {
            // 释放锁
            redisTemplate.delete(RedisKeyPrefix.CUSTOMER_IMPORT_LOCK);
            if (StringUtils.isBlank(importUrl)) {
                fastDfsClientService.deleteFile(importUrl);
            }
            IOUtils.closeQuietly(inputStream);
        }
    }

    @Override
    public List<CounterpartEntity> getExistCounterparts() {
        List<CustomerEntity> lists = this.list();
        List<String> distinctLists = lists.stream().distinct().map(CustomerEntity::getSalesman).collect(Collectors.toList());
        List<SysUserEntity> listByUserNames = sysUserService.getListByUserNames(distinctLists);
        List<CounterpartEntity> counterpartEntities = new ArrayList<>();
        listByUserNames.forEach(list -> {
            CounterpartEntity counterpartEntity = CounterpartEntity.builder()
                    .nickName(list.getNickname())
                    .userName(list.getUsername()).build();
            counterpartEntities.add(counterpartEntity);
        });
        return counterpartEntities;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveCustomerMaterials(CustomerEntity entity) {
        String customerCode = entity.getCustomerCode();
        if (StringUtils.isBlank(customerCode)) {
            return;
        }
        CustomerEntity customerEntity = judgeCustomerEntityIsExist(customerCode);
        //拿到已经存在的物料编码
        List<CustomerMaterialListEntity> materialList = customerMaterialListService.lambdaQuery().eq(CustomerMaterialListEntity::getCustomerCode, customerCode).list();
        //构建成key为getMaterialCode,value为CustomerMaterialListEntity的map
        Map<String, CustomerMaterialListEntity> exitMaterialCodeMap = materialList.stream().collect(Collectors.toMap(CustomerMaterialListEntity::getMaterialCode, Function.identity()));

        List<CustomerMaterialListEntity> materialInsertList = entity.getMaterialList();
        if (CollectionUtils.isEmpty(materialInsertList)) {
            return;
        }

        //拿到和entity.getMaterialList()中不同的物料编码
        List<String> exitMaterialCodeList = materialList.stream().map(CustomerMaterialListEntity::getMaterialCode).toList();
        List<String> materialInsertCodeList = entity.getMaterialList().stream().map(CustomerMaterialListEntity::getMaterialCode).toList();
        //移除掉exitMaterialCodeList中materialInsertCodeList包含的物料编码
        List<String> diffMaterialCodeList = exitMaterialCodeList.stream().filter(code -> !materialInsertCodeList.contains(code)).toList();
        //删除diffMaterialCodeList中的物料
        if (CollUtil.isNotEmpty(diffMaterialCodeList)) {
            customerMaterialListService.lambdaUpdate().eq(CustomerMaterialListEntity::getCustomerCode, customerCode).in(CustomerMaterialListEntity::getMaterialCode, diffMaterialCodeList).remove();
        }

        List<CustomerMaterialListEntity> list = new ArrayList<>();
//        CustomerEntity customerEntity = this.getById(entity.getCustomerId());
        // 物料相同时抛出异常
        long distinctCount = materialInsertList.stream().map(CustomerMaterialListEntity::getMaterialCode).distinct().count();
        if (distinctCount != materialInsertList.size()) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_MATERIAL_NOT_REPEAT);
        }

        for (CustomerMaterialListEntity insertDTO : materialInsertList) {
            //如果是存在的物料编码，更新
            Integer id = null;
            Date createTime = new Date();
            if (exitMaterialCodeMap.containsKey(insertDTO.getMaterialCode())) {
                id = exitMaterialCodeMap.get(insertDTO.getMaterialCode()).getId();
                createTime = exitMaterialCodeMap.get(insertDTO.getMaterialCode()).getCreateTime();
            }
            CustomerMaterialListEntity build = CustomerMaterialListEntity.builder()
                    .id(id)
                    .customerCode(customerEntity.getCustomerCode())
                    .materialCode(insertDTO.getMaterialCode())
                    .state(insertDTO.getState())
                    .customerMaterialCode(insertDTO.getCustomerMaterialCode())
                    .customerMaterialName(insertDTO.getCustomerMaterialName())
                    .customerMaterialStandard(insertDTO.getCustomerMaterialStandard())
                    .remark(insertDTO.getRemark())
                    .price(insertDTO.getPrice())
                    .createBy(entity.getCreateBy())
                    .updateBy(entity.getCreateBy())
                    .createTime(createTime)
                    .updateTime(new Date())
                    .customerMaterialExtendFieldOne(insertDTO.getCustomerMaterialExtendFieldOne())
                    .customerMaterialExtendFieldTwo(insertDTO.getCustomerMaterialExtendFieldTwo())
                    .customerMaterialExtendFieldThree(insertDTO.getCustomerMaterialExtendFieldThree())
                    .customerMaterialExtendFieldFour(insertDTO.getCustomerMaterialExtendFieldFour())
                    .customerMaterialExtendFieldFive(insertDTO.getCustomerMaterialExtendFieldFive())
                    .customerMaterialExtendFieldSix(insertDTO.getCustomerMaterialExtendFieldSix())
                    .customerMaterialExtendFieldSeven(insertDTO.getCustomerMaterialExtendFieldSeven())
                    .customerMaterialExtendFieldEight(insertDTO.getCustomerMaterialExtendFieldEight())
                    .customerMaterialExtendFieldNine(insertDTO.getCustomerMaterialExtendFieldNine())
                    .customerMaterialExtendFieldTen(insertDTO.getCustomerMaterialExtendFieldTen())
                    .build();
            list.add(build);
        }
        customerMaterialListService.saveOrUpdateBatch(list);
        // 调用添加客户物料清单的方法时，推送消息
        messagePushToKafkaService.pushNewMessage(list, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.CUSTOMER_MATERIAL_ADD_MESSAGE);
    }

    @Override
    public CustomerEntity getMaterials(String customerCode) {
        CustomerEntity customerEntity = this.lambdaQuery().eq(CustomerEntity::getCustomerCode, customerCode).one();
        if (customerEntity == null) {
            return null;
        }
        List<CustomerMaterialListEntity> list = customerMaterialListService.lambdaQuery().eq(CustomerMaterialListEntity::getCustomerCode, customerCode).list();

        if (!CollectionUtils.isEmpty(list)) {
            // 批量查询物料信息
            List<String> materialCodes = list.stream()
                    .map(CustomerMaterialListEntity::getMaterialCode)
                    .distinct()
                    .collect(Collectors.toList());
            Map<String, MaterialEntity> materialMap = materialService.lambdaQuery()
                    .in(MaterialEntity::getCode, materialCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(MaterialEntity::getCode, entity -> entity));

            // 批量查询客户信息（虽然这里通常只有一个客户，但保持一致性）
            List<String> customerCodes = list.stream()
                    .map(CustomerMaterialListEntity::getCustomerCode)
                    .distinct()
                    .collect(Collectors.toList());
            Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                    .in(CustomerEntity::getCustomerCode, customerCodes)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

            // 设置关联信息
            for (CustomerMaterialListEntity customerMaterialListEntity : list) {
                customerMaterialListEntity.setMaterialFields(materialMap.get(customerMaterialListEntity.getMaterialCode()));
                customerMaterialListEntity.setCustomerFields(customerMap.get(customerMaterialListEntity.getCustomerCode()));
            }
        }

        customerEntity.setMaterialList(list);
        // 展示名称
        setStateAndNameForList(Stream.of(customerEntity).collect(Collectors.toList()));
        return customerEntity;
    }

    @Override
    public Page<CustomerAddressDTO> listCustomerAddress(CustomerSelectDTO selectDTO) {
        Page<CustomerAddressDTO> pageData = this.getBaseMapper().pageCustomerAddress(selectDTO, new Page<>(selectDTO.getCurrent(), selectDTO.getSize()));
        for (CustomerAddressDTO record : pageData.getRecords()) {
            record.setCusStateName(CustomerStateEnum.getNameByCode(record.getCusState()));
        }
        return pageData;
    }

    @Override
    public void refreshCustomerMaterialsByMaterial(CustomerMaterialByMaterialDTO entity) {
        // 删除原数据
        customerMaterialListService.lambdaUpdate().eq(CustomerMaterialListEntity::getMaterialCode, entity.getMaterialCode()).remove();
        if (CollectionUtils.isEmpty(entity.getCustomerMaterials())) {
            return;
        }
        // 客户物料不能相同
        long distinctCount = entity.getCustomerMaterials().stream().map(CustomerMaterialByMaterialDTO.CustomerMaterialDTO::getCustomerCode).distinct().count();
        if (distinctCount != entity.getCustomerMaterials().size()) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_MATERIAL_NOT_REPEAT);
        }
        List<CustomerMaterialListEntity> list = new ArrayList<>();
        Date date = new Date();

        for (CustomerMaterialByMaterialDTO.CustomerMaterialDTO insertDTO : entity.getCustomerMaterials()) {
            CustomerMaterialListEntity build = CustomerMaterialListEntity.builder()
                    .customerCode(insertDTO.getCustomerCode())
                    .materialCode(entity.getMaterialCode())
                    .state(insertDTO.getState())
                    .customerMaterialCode(insertDTO.getCustomerMaterialCode())
                    .customerMaterialName(insertDTO.getCustomerMaterialName())
                    .customerMaterialStandard(insertDTO.getCustomerMaterialStandard())
                    .remark(insertDTO.getRemark())
                    .createBy(entity.getCreateBy())
                    .updateBy(entity.getCreateBy())
                    .createTime(date)
                    .updateTime(date)
                    .build();
            list.add(build);
        }
        customerMaterialListService.saveBatch(list);
    }

    @Override
    public void incrementCustomerMaterialsByCustomer(CustomerMaterialInsertDTO entity) {
        CustomerEntity customerEntity = judgeCustomerEntityIsExist(entity.getCustomerCode());
        List<CustomerMaterialListInsertDTO> materialList = entity.getMaterialList();
        // 新增的客户物料不能相同
        long distinctMaterialCount = materialList.stream().map(CustomerMaterialListInsertDTO::getMaterialCode).distinct().count();
        if (distinctMaterialCount != materialList.size()) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_MATERIAL_NOT_REPEAT);
        }
        // 不能和历史客户物料数据重复
        List<String> materialCodes = materialList.stream().map(CustomerMaterialListInsertDTO::getMaterialCode).collect(Collectors.toList());
        Long count = customerMaterialListService.lambdaQuery().eq(CustomerMaterialListEntity::getCustomerCode, customerEntity.getCustomerCode())
                .in(CustomerMaterialListEntity::getMaterialCode, materialCodes)
                .count();
        if (count > 0) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_MATERIAL_NOT_REPEAT);
        }

        List<CustomerMaterialListEntity> list = new ArrayList<>();
        Date date = new Date();

        for (CustomerMaterialListInsertDTO insertDTO : materialList) {
            CustomerMaterialListEntity build = CustomerMaterialListEntity.builder()
                    .customerCode(customerEntity.getCustomerCode())
                    .materialCode(insertDTO.getMaterialCode())
                    .state(insertDTO.getState())
                    .customerMaterialCode(insertDTO.getCustomerMaterialCode())
                    .customerMaterialName(insertDTO.getCustomerMaterialName())
                    .customerMaterialStandard(insertDTO.getCustomerMaterialStandard())
                    .remark(insertDTO.getRemark())
                    .createBy(entity.getCreateBy())
                    .updateBy(entity.getCreateBy())
                    .createTime(date)
                    .updateTime(date)
                    .build();
            list.add(build);
        }
        customerMaterialListService.saveBatch(list);
    }

    /**
     * 判断客户是否存在
     */
    private CustomerEntity judgeCustomerEntityIsExist(String entity) {
        // 判断客户是否存在
        CustomerEntity customerEntity = this.lambdaQuery().eq(CustomerEntity::getCustomerCode, entity).one();
        if (Objects.isNull(customerEntity)) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_NOT_EXIST);
        }
        return customerEntity;
    }

    @Override
    public void updateCustomerMaterialsByCustomer(CustomerMaterialInsertDTO entity) {
        CustomerEntity customerEntity = judgeCustomerEntityIsExist(entity.getCustomerCode());
        for (CustomerMaterialListInsertDTO materialListEntity : entity.getMaterialList()) {
            customerMaterialListService.lambdaUpdate().eq(CustomerMaterialListEntity::getCustomerCode, customerEntity.getCustomerCode())
                    .eq(CustomerMaterialListEntity::getMaterialCode, materialListEntity.getMaterialCode())
                    .set(Objects.nonNull(materialListEntity.getState()), CustomerMaterialListEntity::getState, materialListEntity.getState())
                    .set(StringUtils.isNotBlank(materialListEntity.getCustomerMaterialCode()), CustomerMaterialListEntity::getCustomerMaterialCode, materialListEntity.getCustomerMaterialCode())
                    .set(StringUtils.isNotBlank(materialListEntity.getCustomerMaterialName()), CustomerMaterialListEntity::getCustomerMaterialName, materialListEntity.getCustomerMaterialName())
                    .set(StringUtils.isNotBlank(materialListEntity.getCustomerMaterialStandard()), CustomerMaterialListEntity::getCustomerMaterialStandard, materialListEntity.getCustomerMaterialStandard())
                    .set(StringUtils.isNotBlank(materialListEntity.getRemark()), CustomerMaterialListEntity::getRemark, materialListEntity.getRemark())
                    .set(CustomerMaterialListEntity::getUpdateBy, materialListEntity.getCreateBy())
                    .set(Objects.nonNull(materialListEntity.getUpdateTime()), CustomerMaterialListEntity::getUpdateTime, new Date())
                    .update();
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void upsert(CustomerEntity entity) {
        CustomerEntity one = this.lambdaQuery().eq(CustomerEntity::getCustomerCode, entity.getCustomerCode()).one();
        if (one == null) {
            if (entity.getCusState() != null && CustomerStateEnum.CREATED.getCode() == entity.getCusState()) {
                addCustomer(entity);
            } else {
                //新增
                addReleasedCustomer(entity);
            }
            return;
        }
        //更新
        FieldUtil.copyValueTo(one, entity);
        updateCustomer(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerSyncResultVO sync(List<CustomerInsertOrUpdateDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerSyncResultVO.CustomerSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedCodes = new ArrayList<>();
        List<String> updatedCodes = new ArrayList<>();

        // 批量查询已存在的客户
        List<String> allCustomerCodes = dtos.stream()
                .map(CustomerInsertOrUpdateDTO::getCustomerCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, CustomerEntity> existingCustomerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, allCustomerCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        for (CustomerInsertOrUpdateDTO dto : dtos) {
            try {
                // 转换DTO为实体
                CustomerEntity entity = JacksonUtil.convertObject(dto, CustomerEntity.class);
                // 检查客户是否已存在（使用批量查询结果）
                CustomerEntity existingCustomer = existingCustomerMap.get(entity.getCustomerCode());

                if (existingCustomer == null) {
                    // 新增客户
                    if (entity.getCusState() != null && CustomerStateEnum.CREATED.getCode() == entity.getCusState()) {
                        addCustomer(entity);
                    } else {
                        addReleasedCustomer(entity);
                    }
                    insertedCodes.add(entity.getCustomerCode());
                } else {
                    // 更新客户
                    FieldUtil.copyValueTo(existingCustomer, entity);
                    updateCustomer(entity);
                    updatedCodes.add(entity.getCustomerCode());
                }
                resultBuilder.addSuccess(entity.getCustomerCode());
            } catch (Exception e) {
                log.error("同步客户失败，客户编码：{}, 错误：{}", dto.getCustomerCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerSyncResultVO.CustomerSyncFailureVO.builder()
                        .customerCode(dto.getCustomerCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }
        // 构建结果
        CustomerSyncResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerSyncResultVO.class);
        result.setInsertedCodes(insertedCodes);
        result.setUpdatedCodes(updatedCodes);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerMaterialSyncResultVO syncMaterials(List<CustomerMaterialInsertDTO> dtos) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerMaterialSyncResultVO.CustomerMaterialSyncFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        List<String> insertedIdentifiers = new ArrayList<>();
        List<String> updatedIdentifiers = new ArrayList<>();

        // 批量查询客户信息
        List<String> allCustomerCodes = dtos.stream()
                .map(CustomerMaterialInsertDTO::getCustomerCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, allCustomerCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        for (CustomerMaterialInsertDTO dto : dtos) {
            try {

                // 验证客户是否存在
                CustomerEntity customerEntity = customerMap.get(dto.getCustomerCode());
                if (customerEntity == null) {
                    throw new ResponseException(RespCodeEnum.CUSTOMER_NOT_EXIST);
                }

                // 验证物料是否存在
                List<String> materialCodes = dto.getMaterialList().stream()
                        .map(CustomerMaterialListInsertDTO::getMaterialCode)
                        .collect(Collectors.toList());
                Long count = materialService.lambdaQuery().in(MaterialEntity::getCode, materialCodes).count();
                if (count != materialCodes.size()) {
                    // 找出不存在的物料编码
                    Set<String> existingMaterialCodes = materialService.lambdaQuery()
                            .select(MaterialEntity::getCode)
                            .in(MaterialEntity::getCode, materialCodes)
                            .list().stream()
                            .map(MaterialEntity::getCode)
                            .collect(Collectors.toSet());

                    for (String materialCode : materialCodes) {
                        if (!existingMaterialCodes.contains(materialCode)) {
                            resultBuilder.addFailure(CustomerMaterialSyncResultVO.CustomerMaterialSyncFailureVO.builder()
                                    .customerCode(dto.getCustomerCode())
                                    .materialCode(materialCode)
                                    .customerMaterialCode("")
                                    .customerMaterialName("")
                                    .failureReason("物料不存在")
                                    .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                                    .build());
                        }
                    }
                    continue;
                }

                // 查询现有的客户物料
                List<CustomerMaterialListEntity> customerMaterialListEntities = customerMaterialListService.lambdaQuery()
                        .eq(CustomerMaterialListEntity::getCustomerCode, customerEntity.getCustomerCode()).list();
                Map<String, CustomerMaterialListEntity> existingMap = customerMaterialListEntities.stream()
                        .collect(Collectors.toMap(CustomerMaterialListEntity::getMaterialCode, v -> v));

                Date now = new Date();
                for (CustomerMaterialListInsertDTO insertDTO : dto.getMaterialList()) {
                    String identifier = dto.getCustomerCode() + "-" + insertDTO.getMaterialCode();

                    // 构建实体
                    CustomerMaterialListEntity entity = CustomerMaterialListEntity.builder()
                            .customerCode(customerEntity.getCustomerCode())
                            .materialCode(insertDTO.getMaterialCode())
                            .state(insertDTO.getState())
                            .customerMaterialCode(insertDTO.getCustomerMaterialCode())
                            .customerMaterialName(insertDTO.getCustomerMaterialName())
                            .customerMaterialStandard(insertDTO.getCustomerMaterialStandard())
                            .remark(insertDTO.getRemark())
                            .createBy(insertDTO.getCreateBy())
                            .updateBy(insertDTO.getCreateBy())
                            .createTime(now)
                            .updateTime(now)
                            .build();

                    // 存在则更新，不存在则新增
                    if (existingMap.containsKey(insertDTO.getMaterialCode())) {
                        CustomerMaterialListEntity existing = existingMap.get(insertDTO.getMaterialCode());
                        entity.setId(existing.getId());
                        entity.setCreateTime(existing.getCreateTime());
                        entity.setCreateBy(existing.getCreateBy());
                        customerMaterialListService.updateById(entity);
                        updatedIdentifiers.add(identifier);
                    } else {
                        customerMaterialListService.save(entity);
                        existingMap.put(insertDTO.getMaterialCode(), entity);
                        insertedIdentifiers.add(identifier);
                    }
                    resultBuilder.addSuccess(identifier);
                }

            } catch (Exception e) {
                log.error("同步客户物料失败，客户编码：{}, 错误：{}", dto.getCustomerCode(), e.getMessage(), e);
                // 为该客户的所有物料添加失败记录
                for (CustomerMaterialListInsertDTO materialListEntity : dto.getMaterialList()) {
                    resultBuilder.addFailure(CustomerMaterialSyncResultVO.CustomerMaterialSyncFailureVO.builder()
                            .customerCode(dto.getCustomerCode())
                            .materialCode(materialListEntity.getMaterialCode())
                            .customerMaterialCode(materialListEntity.getCustomerMaterialCode())
                            .customerMaterialName(materialListEntity.getCustomerMaterialName())
                            .failureReason(e.getMessage())
                            .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                            .build());
                }
            }
        }

        // 构建结果
        CustomerMaterialSyncResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerMaterialSyncResultVO.class);
        result.setInsertedIdentifiers(insertedIdentifiers);
        result.setUpdatedIdentifiers(updatedIdentifiers);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerBatchDeleteResultVO batchDelete(CustomerDeleteDTO dto) {
        if (CollectionUtils.isEmpty(dto.getCustomerCodes())) {
            throw new ResponseException(RespCodeEnum.PARAM_EXCEPTION);
        }
        List<String> customerCodes = dto.getCustomerCodes();
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerBatchDeleteResultVO.CustomerBatchDeleteFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的客户
        Map<String, CustomerEntity> existingCustomersMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 第一阶段：验证所有数据，收集失败项和有效的删除目标
        List<CustomerEntity> validEntities = new ArrayList<>();
        for (String customerCode : customerCodes) {
            try {
                // 检查客户是否存在
                CustomerEntity existingCustomer = existingCustomersMap.get(customerCode);
                if (existingCustomer == null) {
                    // 客户不存在，添加到失败列表
                    resultBuilder.addFailure(CustomerBatchDeleteResultVO.CustomerBatchDeleteFailureVO.builder()
                            .customerCode(customerCode)
                            .failureReason("客户编码不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }
                // 检查客户状态是否允许删除
                if (CustomerStateEnum.RELEASED.getCode() == existingCustomer.getCusState()) {
                    // 生效状态的客户不允许删除
                    resultBuilder.addFailure(CustomerBatchDeleteResultVO.CustomerBatchDeleteFailureVO.builder()
                            .customerCode(customerCode)
                            .failureReason("客户档案编码状态不符合删除条件")
                            .errorType(BatchOperationErrorType.BUSINESS_ERROR)
                            .build());
                    continue;
                }
                validEntities.add(existingCustomer);
                resultBuilder.addSuccess(customerCode);
            } catch (Exception e) {
                log.error("批量删除客户验证失败，客户编码：{}，错误信息：{}", customerCode, e.getMessage(), e);
                resultBuilder.addFailure(CustomerBatchDeleteResultVO.CustomerBatchDeleteFailureVO.builder()
                        .customerCode(customerCode)
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerBatchDeleteResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerBatchDeleteResultVO.class);
            throw new BatchOperationException("批量删除客户操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有删除操作
        for (CustomerEntity entity : validEntities) {
            try {
                // 执行删除操作
                deleteCustomerById(entity.getCustomerId());
            } catch (Exception e) {
                log.error("批量删除客户执行失败，客户编码：{}，错误信息：{}", entity.getCustomerCode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量删除客户执行失败，客户编码：" + entity.getCustomerCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        return JacksonUtil.convertObject(resultBuilder, CustomerBatchDeleteResultVO.class);
    }

    /**
     * 保存客户档案数据
     *
     * @param customerEntities 导入数据
     * @param checkCustomers   校验通过数据
     * @param username
     * @param importUrl
     */
    private void saveData(List<CustomerImportDTO> customerEntities, List<CustomerEntity> checkCustomers, String username, String importUrl) {
        int rowTotal = checkCustomers.size();
        int importDataSize = customerEntities.size();
        if (rowTotal > 0) {
            for (int i = 0; i < rowTotal; i++) {
                this.save(checkCustomers.get(i));
                //计算处理进度
                Double processPercent = MathUtil.divideDouble(i + 1, rowTotal, 2);
                ImportProgressDTO build = ImportProgressDTO.builder()
                        .progress(processPercent)
                        .executionDescription(processPercent.compareTo(1.0) == 0 ? String.format("导入完成：成功%s条；不可导入%s条", rowTotal, importDataSize - rowTotal) : String.format("正在保存中，已完成%s条；", i))
                        .executionStatus(processPercent.compareTo(1.0) == 0)
                        .importUrl(processPercent.compareTo(1.0) == 0 ? importUrl : null)
                        .build();
                redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
            }
        } else {
            ImportProgressDTO build = ImportProgressDTO.builder()
                    .progress(1.0)
                    .executionDescription(String.format("导入完成：成功%s条；不可导入%s条", 0, importDataSize))
                    .executionStatus(true)
                    .importUrl(importUrl)
                    .build();
            redisTemplate.opsForValue().set(RedisKeyPrefix.CUSTOMER_IMPORT_PROGRESS, JSONObject.toJSONString(build), 1, TimeUnit.HOURS);
        }
        importDataRecordService.save(ImportDataRecordEntity.builder()
                .importFileName(ImportTypeEnum.CUSTOMER_IMPORT.getTypeName())
                .importType(ImportTypeEnum.CUSTOMER_IMPORT.getType())
                .successNumber(rowTotal)
                .failNumber(importDataSize - rowTotal)
                .logUrl(importUrl)
                .importTime(new Date())
                .operator(username)
                .createBy(username)
                .createTime(new Date())
                .build());
    }

    /**
     * 检测导入客户数据是否异常
     *
     * @param customerEntities
     * @param username
     */
    private List<CustomerEntity> checkCustomers(List<CustomerImportDTO> customerEntities, String username) {
        List<CustomerEntity> list = new ArrayList<>();

        // 批量查询已存在的客户名称
        List<String> customerNames = customerEntities.stream()
                .map(CustomerImportDTO::getCustomerName)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existingCustomerNames = new HashSet<>();
        if (!CollectionUtils.isEmpty(customerNames)) {
            existingCustomerNames = this.lambdaQuery()
                    .in(CustomerEntity::getCustomerName, customerNames)
                    .list()
                    .stream()
                    .map(CustomerEntity::getCustomerName)
                    .collect(Collectors.toSet());
        }

        // 批量查询已存在的客户编码
        List<String> customerCodes = customerEntities.stream()
                .map(CustomerImportDTO::getCustomerCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existingCustomerCodes = new HashSet<>();
        if (!CollectionUtils.isEmpty(customerCodes)) {
            existingCustomerCodes = this.lambdaQuery()
                    .in(CustomerEntity::getCustomerCode, customerCodes)
                    .list()
                    .stream()
                    .map(CustomerEntity::getCustomerCode)
                    .collect(Collectors.toSet());
        }

        // 批量查询业务员信息
        List<String> salesmanNames = customerEntities.stream()
                .map(CustomerImportDTO::getSalesmanName)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
        Map<String, SysUserEntity> salesmanMap = new HashMap<>();
        if (!CollectionUtils.isEmpty(salesmanNames)) {
            salesmanMap = sysUserService.lambdaQuery()
                    .in(SysUserEntity::getNickname, salesmanNames)
                    .list()
                    .stream()
                    .collect(Collectors.toMap(SysUserEntity::getNickname, entity -> entity));
        }

        for (CustomerImportDTO entity : customerEntities) {
            StringBuilder stringBuilder = new StringBuilder();
            if (StringUtils.isBlank(entity.getCustomerName())) {
                stringBuilder.append("客户名称不能为空;");
            } else {
                //重复名称判断（使用批量查询结果）
                if (existingCustomerNames.contains(entity.getCustomerName())) {
                    stringBuilder.append(RespCodeEnum.CUSTOMER_NAME_REPEAT.getMsgDes());
                }
                long count1 = customerEntities.stream().filter(o -> entity.getCustomerName().equals(o.getCustomerName())).count();
                if (count1 > 1) {
                    stringBuilder.append("导入的客户名称重复");
                }
            }
            if (StringUtils.isBlank(entity.getCustomerCode())) {
                stringBuilder.append("客户编号不能为空;");
            } else {
                //重复编码判断（使用批量查询结果）
                if (existingCustomerCodes.contains(entity.getCustomerCode())) {
                    stringBuilder.append(RespCodeEnum.CUSTOMER_CODE_REPEAT.getMsgDes());
                }
                long count = customerEntities.stream().filter(o -> entity.getCustomerCode().equals(o.getCustomerCode())).count();
                if (count > 1) {
                    stringBuilder.append("导入的客户编号重复");
                }
            }
            //业务员校验（使用批量查询结果）
            if (entity.getSalesmanName() != null) {
                SysUserEntity byUserName = salesmanMap.get(entity.getSalesmanName());
                if (byUserName == null) {
                    stringBuilder.append(RespCodeEnum.COUNTERPART_CODE_FAIL.getMsgDes());
                }
                entity.setSalesman(Optional.ofNullable(byUserName).map(SysUserEntity::getUsername).orElse(""));
            }
            //单据开启审批，审批人不能为空
            if (approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode())) {
                if (entity.getApproverName() == null) {
                    stringBuilder.append(RespCodeEnum.APPROVE_IS_USER_PERSON_IS_NOT_EMPTY.getMsgDes());
                } else {
                    //审批人校验
                    SysUserEntity usersByPath = sysUserMapper.getUsersByPathAndNickName(ApproveModuleEnum.CUSTOMER_PROFILE.getPath(), entity.getApproverName());
                    if (usersByPath == null) {
                        stringBuilder.append(RespCodeEnum.APPROVE_PERSON_IS_NOT_EXIST.getMsgDes());
                    }
                    entity.setApprover(Optional.ofNullable(usersByPath).map(SysUserEntity::getUsername).orElse(""));
                }
            }
            // 状态处理
            if (CustomerStateEnum.CREATED.getName().equals(entity.getStateName()) || entity.getStateName() == null) {
                entity.setCusState(CustomerStateEnum.CREATED.getCode());
                entity.setApprovalStatus(ApprovalStatusEnum.TO_BE_APPROVAL.getCode());
            }
            if (CustomerStateEnum.RELEASED.getName().equals(entity.getStateName())) {
                entity.setCusState(CustomerStateEnum.RELEASED.getCode());
                entity.setApprovalStatus(ApprovalStatusEnum.APPROVED.getCode());
                entity.setActualApprover(username);
            }

            if (stringBuilder.toString().isEmpty()) {
                stringBuilder.append("导入成功");
                // 这里做了数据拷贝
                CustomerEntity customer = new CustomerEntity();
                BeanUtils.copyProperties(entity, customer);
                customer.setUpdateBy(username);
                customer.setCreateBy(username);
                customer.setUpdateTime(new Date());
                customer.setCreateTime(Objects.nonNull(entity.getCreateTime()) ? entity.getCreateTime() : new Date());
                list.add(customer);
            }
            entity.setResult(stringBuilder.toString());
        }
        return list;
    }

    @Override
    public void uploadCustomTemplate(MultipartFile file, String operationUsername) {
        String fileName = file.getOriginalFilename();
        if (StringUtils.isEmpty(fileName)) {
            throw new ResponseException(RespCodeEnum.FILE_NAME_NOT_EMPTY);
        }
        // 上传
        uploadService.uploadReferencedFile(UploadFileCodeEnum.CUSTOMER_TEMPLATE_TEMPLATE.getCode(), operationUsername, file);
    }

    @Override
    public byte[] downloadImportTemplate() throws IOException {
        Workbook templateWorkbook = null;
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        InputStream inputStream = null;
        try {
            inputStream = getTransferTemplate();
            templateWorkbook = WorkbookFactory.create(inputStream);
            //删除说明sheet和目标数据sheet
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.removeSheetAt(0);
            templateWorkbook.write(byteArrayOutputStream);
            return byteArrayOutputStream.toByteArray();
        } finally {
            ExcelUtil.closeWorkBook(templateWorkbook);
            org.apache.commons.io.IOUtils.closeQuietly(byteArrayOutputStream);
            org.apache.commons.io.IOUtils.closeQuietly(inputStream);
        }
    }

    /**
     * 获取导入模板, 如果没有导入自定义模板,则取默认的
     */
    private InputStream getTransferTemplate() throws IOException {
        InputStream inputStream;
        byte[] download = uploadService.download(UploadFileCodeEnum.CUSTOMER_TEMPLATE_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            inputStream = new ByteArrayInputStream(download);
        } else {
            //默认模板
            ResourcePatternResolver resolver = new PathMatchingResourcePatternResolver();
            org.springframework.core.io.Resource resource = resolver.getResource("classpath:template/customerTemplate.xlsx");
            inputStream = resource.getInputStream();
        }
        return inputStream;
    }

    @Override
    public InputStream downloadCustomImportTemplate() throws IOException {
        byte[] download = uploadService.download(UploadFileCodeEnum.CUSTOMER_TEMPLATE_TEMPLATE.getCode());
        if (download != null && !ObjectUtils.isEmpty(download)) {
            //用户自定义模板
            return new ByteArrayInputStream(download);
        }
        throw new ResponseException("未配置自定义转换模板");
    }

    @Override
    public void sycImportData(String fileName, InputStream inputStream, String operationUsername, String importProgressKey) {
        // 初始化锁 + 进度
        importProgressService.initLockProgress(RedisKeyPrefix.CUSTOMER_IMPORT_LOCK, importProgressKey);
        InputStream templateInputStream = null;
        File templateFile = null;
        // 添加实际成功和失败的计数器
        int actualSuccessCount = 0;
        int actualFailCount = 0;
        try {
            //是否开启了审配配置
            boolean isApproveEnabled = approveConfigService.getConfigByCode(ApproveModuleEnum.CUSTOMER_PROFILE.getCode());
            //1、获取模板文件 ： 用户自定义/默认模板,转成文件
            templateInputStream = getTransferTemplate();
            templateFile = new File(PathUtils.getAbsolutePath(this.getClass()) + "/temp/" + UUID.randomUUID() + ExcelUtil.XLSX);
            if (!templateFile.getParentFile().exists()) {
                templateFile.getParentFile().mkdirs();
            }
            FileUtils.copyInputStreamToFile(templateInputStream, templateFile);
            //2、读取模板配置
            ExcelTemplateSetDTO excelTemplateSetDTO = EasyExcelUtil.read(Files.newInputStream(templateFile.toPath()), ExcelTemplateSetDTO.class, 0, 3).get(0);
            //3、通过配置将数据转换并复制到模板原始数据
            List<CustomerProfileExcelDTO> customerProfileExcelDTOS = ExcelUtil.executeDataToTarget(WorkbookFactory.create(inputStream), templateFile, excelTemplateSetDTO, CustomerProfileExcelDTO.class);
            //4、校验并转换数据
            verifyFormat(customerProfileExcelDTOS);
            //5、校验默认地址逻辑
            verifyDefaultAddressLogic(customerProfileExcelDTOS);
            List<CustomerProfileExcelDTO> customerProfileExcelDTOList = customerProfileExcelDTOS.stream().filter(CustomerProfileExcelDTO::getVerifyPass).collect(Collectors.toList());
            //5、验证结果上传文件服务器
            String importUrl = importProgressService.verifyResultToExcelUploadTo(customerProfileExcelDTOS, CustomerProfileExcelDTO.class, operationUsername);
            //6、保存导入记录
            int countPass = CollectionUtils.isEmpty(customerProfileExcelDTOS) ? 0 : (int) customerProfileExcelDTOS.stream().filter(CustomerProfileExcelDTO::getVerifyPass).count();
            importDataRecordService.save(ImportDataRecordEntity.builder()
                    .importFileName(fileName)
                    .importType(ImportTypeEnum.CUSTOMER_IMPORT.getType())
                    .importTypeName(ImportTypeEnum.CUSTOMER_IMPORT.getTypeName())
                    .createBy(operationUsername)
                    .createTime(new Date())
                    .failNumber(customerProfileExcelDTOS.size() - countPass)
                    .successNumber(countPass)
                    .importTime(new Date())
                    .logUrl(importUrl)
                    .operator(operationUsername).build());

            //7、保存数据 - 按客户编码分组处理
            Map<String, List<CustomerProfileExcelDTO>> customerGroupMap = customerProfileExcelDTOList.stream()
                    .collect(Collectors.groupingBy(CustomerProfileExcelDTO::getCustomerCode));

            int rowTotal = customerGroupMap.size(); // 按客户数量计算
            int processedCount = 0;
            // 校验失败的记录数
            int failRecordCount = customerProfileExcelDTOS.size() - countPass; // 校验失败的记录数

            if (rowTotal > 0) {
                int dynamicFailCount = actualFailCount + (customerProfileExcelDTOS.size() - countPass);
                for (Map.Entry<String, List<CustomerProfileExcelDTO>> entry : customerGroupMap.entrySet()) {
                    String customerCode = entry.getKey();
                    List<CustomerProfileExcelDTO> customerDataList = entry.getValue();
                    try {
                        // 取第一条记录作为客户基本信息（所有记录的客户基本信息应该相同）
                        CustomerProfileExcelDTO firstRecord = customerDataList.get(0);
                        // 批量处理同一客户的数据
                        if (firstRecord.getIsUpdate()) {
                            updateCustomerWithAddresses(customerCode, customerDataList, operationUsername, isApproveEnabled);
                        } else {
                            addCustomerWithAddresses(customerCode, customerDataList, operationUsername, isApproveEnabled);
                        }
                        // 处理成功，增加成功计数
                        actualSuccessCount++;
                        // 使用正确的成功失败数量更新进度
                        boolean isCompleted = processedCount == rowTotal;
                        // 使用实际成功/失败数量更新进度
                        importProgressService.updateProgress(importProgressKey, importUrl, true,
                                rowTotal, actualSuccessCount, actualFailCount + dynamicFailCount);
                    } catch (Exception e) {
                        log.error("处理客户 {} 的数据时发生错误: {}", customerCode, e.getMessage(), e);
                        actualFailCount++;
                    }
                }
            } else {
                // 没有数据需要保存时，直接完成
                importProgressService.updateProgress(importProgressKey, importUrl, true,
                        customerProfileExcelDTOS.size(), countPass, failRecordCount);
            }
        } catch (Exception e) {
            importProgressService.importProgressException(importProgressKey, e);
            log.error("excel导入数据错误", e);
        } finally {
            // 释放锁
            org.apache.commons.io.IOUtils.closeQuietly(templateInputStream);
            org.apache.commons.io.IOUtils.closeQuietly(inputStream);
            FileUtils.deleteQuietly(templateFile);
            importProgressService.releaseLock(RedisKeyPrefix.CUSTOMER_IMPORT_LOCK);
        }
    }

    @Override
    public ImportProgressDTO importProgress() {
        return null;
    }

    /**
     * 校验客户档案导入数据格式
     *
     * @param customerProfileExcelDTOS 客户档案导入数据列表
     */
    public void verifyFormat(List<CustomerProfileExcelDTO> customerProfileExcelDTOS) {
        boolean canImport;
        StringBuilder importResult;
        Date currentTime = new Date();

        for (CustomerProfileExcelDTO customerProfileExcelDTO : customerProfileExcelDTOS) {
            importResult = new StringBuilder();
            canImport = true;

            // 校验客户编码
            if (StringUtils.isBlank(customerProfileExcelDTO.getCustomerCode())) {
                importResult.append("客户编码不能为空；");
                canImport = false;
            } else {
                Long count = this.lambdaQuery().eq(CustomerEntity::getCustomerCode, customerProfileExcelDTO.getCustomerCode()).count();
                if (count > 0) {
                    importResult.append("客户编码已存在；");
                    canImport = false;
                }
            }

            // 校验客户名称
            if (StringUtils.isBlank(customerProfileExcelDTO.getCustomerName())) {
                importResult.append("客户名称不能为空；");
                canImport = false;
            }

            // 校验邮箱
            if (StringUtils.isNotBlank(customerProfileExcelDTO.getCustomerEmail())) {
                // 检查邮箱是否已存在
                Long emailCount = this.lambdaQuery()
                        .eq(CustomerEntity::getCustomerEmail, customerProfileExcelDTO.getCustomerEmail())
                        .count();
                if (emailCount > 0) {
                    importResult.append("邮箱已存在；");
                    canImport = false;
                }
            }

            // 校验状态
            if (StringUtils.isBlank(customerProfileExcelDTO.getStateName())) {
                importResult.append("状态不能为空；");
                canImport = false;
            } else {
                // 转换状态名称为状态码
                Integer cusState = convertStateNameToCode(customerProfileExcelDTO.getStateName());
                if (cusState == null) {
                    importResult.append("状态值不正确，请检查状态是否为：创建、生效、停用；");
                    canImport = false;
                } else {
                    customerProfileExcelDTO.setCusState(cusState);
                }
            }

            // 校验业务员
            if (StringUtils.isNotBlank(customerProfileExcelDTO.getSalesmanName())) {
                SysUserEntity salesmanUser = sysUserService.lambdaQuery()
                        .eq(SysUserEntity::getNickname, customerProfileExcelDTO.getSalesmanName())
                        .eq(SysUserEntity::getEnabled, Constant.ENABLE)
                        .one();
                if (salesmanUser == null) {
                    importResult.append("业务员不存在；");
                    canImport = false;
                } else {
                    customerProfileExcelDTO.setSalesman(salesmanUser.getUsername());
                }
            }

            // 校验审批人
            if (StringUtils.isNotBlank(customerProfileExcelDTO.getApproverName())) {
                SysUserEntity approverUser = sysUserService.lambdaQuery()
                        .eq(SysUserEntity::getNickname, customerProfileExcelDTO.getApproverName())
                        .eq(SysUserEntity::getEnabled, Constant.ENABLE)
                        .one();
                if (approverUser == null) {
                    importResult.append("审批人不存在；");
                    canImport = false;
                } else {
                    customerProfileExcelDTO.setApprover(approverUser.getUsername());
                }
            }

            if (StringUtils.isBlank(customerProfileExcelDTO.getContactPerson()) && StringUtils.isBlank(customerProfileExcelDTO.getPhone()) && StringUtils.isBlank(customerProfileExcelDTO.getProvinceName()) && StringUtils.isBlank(customerProfileExcelDTO.getCityName()) && StringUtils.isBlank(customerProfileExcelDTO.getAreaName()) && StringUtils.isBlank(customerProfileExcelDTO.getDetailAddress())) {
                canImport = true;
            } else {
                if (StringUtils.isBlank(customerProfileExcelDTO.getContactPerson())) {
                    importResult.append("地址联系人不能为空；");
                    canImport = false;
                } else {
                    // 校验地址联系人长度，长度不能超过50
                    if (customerProfileExcelDTO.getContactPerson().length() > 50) {
                        importResult.append("地址联系人长度不能超过50；");
                        canImport = false;
                    }
                }
                if (StringUtils.isBlank(customerProfileExcelDTO.getPhone())) {
                    importResult.append("地址联系方式不能为空；");
                    canImport = false;
                }
                if (StringUtils.isBlank(customerProfileExcelDTO.getProvinceName())) {
                    importResult.append("省份不能为空；");
                    canImport = false;
                }
                if (StringUtils.isBlank(customerProfileExcelDTO.getCityName())) {
                    importResult.append("城市不能为空；");
                    canImport = false;
                }
                if (StringUtils.isBlank(customerProfileExcelDTO.getAreaName())) {
                    importResult.append("区域不能为空；");
                    canImport = false;
                }
                if (StringUtils.isBlank(customerProfileExcelDTO.getDetailAddress())) {
                    importResult.append("详细地址不能为空；");
                    canImport = false;
                }else {
                    // 校验详细地址的长度，长度大小要在5-150
                    if (customerProfileExcelDTO.getDetailAddress().length() < 5 || customerProfileExcelDTO.getDetailAddress().length() > 150) {
                        importResult.append("详细地址长度必须在5-150之间；");
                        canImport = false;
                    }
                }

                // 校验省份名称
                if (StringUtils.isNotBlank(customerProfileExcelDTO.getProvinceName())) {
                    SysProvinceEntity provinceEntity = sysProvinceService.lambdaQuery()
                            .eq(SysProvinceEntity::getName, customerProfileExcelDTO.getProvinceName())
                            .one();
                    if (provinceEntity == null) {
                        importResult.append("省份名称不存在；");
                        canImport = false;
                    } else {
                        // 如果校验通过，可以将省份ID保存到DTO中，便于后续使用
                        customerProfileExcelDTO.setProvinceId(provinceEntity.getId());
                        // 校验城市（需要同时校验城市存在性和与省份的关联关系）
                        if (StringUtils.isNotBlank(customerProfileExcelDTO.getCityName())) {
                            SysCityEntity cityEntity = sysCityService.lambdaQuery()
                                    .eq(SysCityEntity::getName, customerProfileExcelDTO.getCityName())
                                    .eq(SysCityEntity::getPid, customerProfileExcelDTO.getProvinceId())
                                    .one();
                            if (cityEntity == null) {
                                importResult.append("城市名称不存在；");
                                canImport = false;
                            } else {
                                // 如果校验通过，可以将城市ID保存到DTO中，便于后续使用
                                customerProfileExcelDTO.setCityId(cityEntity.getId());
                                // 校验区域（需要同时校验区域存在性和与城市的关联关系）
                                if (StringUtils.isNotBlank(customerProfileExcelDTO.getAreaName())) {
                                    SysAreaEntity areaEntity = sysAreaService.lambdaQuery()
                                            .eq(SysAreaEntity::getName, customerProfileExcelDTO.getAreaName())
                                            .eq(SysAreaEntity::getPid, customerProfileExcelDTO.getCityId())
                                            .one();
                                    if (areaEntity == null) {
                                        importResult.append("区域名称不存在；");
                                        canImport = false;
                                    } else {
                                        // 如果校验通过，可以将区域ID保存到DTO中，便于后续使用
                                        customerProfileExcelDTO.setAreaId(areaEntity.getId());
                                    }
                                }

                            }
                        }
                    }
                }
            }


            // 校验是否为默认地址字段
            if (StringUtils.isNotBlank(customerProfileExcelDTO.getIsDefaultStr())) {
                String isDefaultStr = customerProfileExcelDTO.getIsDefaultStr().trim();
                if (Constant.TRUE.equals(isDefaultStr)) {
                    customerProfileExcelDTO.setIsDefault(true);
                } else if (Constant.FALSE.equals(isDefaultStr)) {
                    customerProfileExcelDTO.setIsDefault(false);
                } else {
                    importResult.append("是否为默认地址只能为：是/否；");
                    canImport = false;
                }
            } else {
                // 如果没有填写，默认为false
                customerProfileExcelDTO.setIsDefault(false);
            }

            // 当客户存在时校验更新时间
            verifyExistCustomer(customerProfileExcelDTO, importResult, canImport);

            if (customerProfileExcelDTO.getVerifyPass()) {
                // 如果导入文件中没有提供创建时间，才使用当前时间作为默认值
                if (customerProfileExcelDTO.getCreateTime() == null) {
                    customerProfileExcelDTO.setCreateTime(currentTime);
                }
                // 如果导入文件中有创建时间，则以导入文件中的时间为准（不做任何处理）
                customerProfileExcelDTO.setImportResult("数据校验通过");
            } else {
                customerProfileExcelDTO.setImportResult(String.valueOf(importResult));
            }
        }
    }

    /**
     * 校验已存在的客户
     *
     * @param customerProfileExcelDTO 客户档案导入DTO
     * @param importResult            导入结果
     * @param canImport               是否可以导入
     * @return 更新后的canImport状态
     */
    private void verifyExistCustomer(CustomerProfileExcelDTO customerProfileExcelDTO, StringBuilder importResult, boolean canImport) {
        CustomerEntity existingCustomer = this.lambdaQuery()
                .eq(CustomerEntity::getCustomerCode, customerProfileExcelDTO.getCustomerCode())
                .one();
        if (existingCustomer != null) {
            // 客户已存在，需要校验更新时间
            Date dtoUpdateTime = customerProfileExcelDTO.getUpdateTime();
            if (dtoUpdateTime == null) {
                importResult.append("导入系统中已存在的客户，未获取到更新时间或更新时间为空，不作导入；");
                canImport = false;
                dtoUpdateTime = new Date(); // 避免空指针异常
            } else {
                Date now = new Date();
                dtoUpdateTime = dtoUpdateTime.after(now) ? now : dtoUpdateTime;
                if (existingCustomer.getUpdateTime() != null && dtoUpdateTime.before(existingCustomer.getUpdateTime())) {
                    importResult.append("更新时间早于系统中更新时间；");
                    canImport = false;
                }
            }
            customerProfileExcelDTO.setIsUpdate(true);
            customerProfileExcelDTO.setCustomerId(existingCustomer.getCustomerId());
            // 如果导入文件中没有提供创建时间，则使用数据库中的创建时间
            if (customerProfileExcelDTO.getCreateTime() == null) {
                customerProfileExcelDTO.setCreateTime(existingCustomer.getCreateTime());
            }
            // 如果导入文件中有创建时间，则以导入文件中的时间为准（不做任何处理，保持原值）
        } else {
            // 新增客户，校验状态不能为停用
            if (CustomerStateEnum.DEACTIVATE.getCode() == customerProfileExcelDTO.getCusState()) {
                importResult.append("新增客户不能设置为停用状态；");
                canImport = false;
            }
            customerProfileExcelDTO.setIsUpdate(false);
        }
        customerProfileExcelDTO.setVerifyPass(canImport);
    }

    /**
     * 校验默认地址逻辑
     * 1、如果同个客户下无默认地址，默认将第一条作为默认地址
     * 2、如果同个客户下有多个默认地址，默认取第一条作为默认
     *
     * @param customerProfileExcelDTOS 客户档案导入数据列表
     */
    private void verifyDefaultAddressLogic(List<CustomerProfileExcelDTO> customerProfileExcelDTOS) {
        // 按客户编码分组
        Map<String, List<CustomerProfileExcelDTO>> customerGroupMap = customerProfileExcelDTOS.stream()
                .filter(CustomerProfileExcelDTO::getVerifyPass) // 只处理校验通过的数据
                .collect(Collectors.groupingBy(CustomerProfileExcelDTO::getCustomerCode));

        for (Map.Entry<String, List<CustomerProfileExcelDTO>> entry : customerGroupMap.entrySet()) {
            List<CustomerProfileExcelDTO> customerDataList = entry.getValue();

            // 过滤出有地址信息的记录
            List<CustomerProfileExcelDTO> addressRecords = customerDataList.stream()
                    .filter(dto -> StringUtils.isNotBlank(dto.getDetailAddress()) ||
                            StringUtils.isNotBlank(dto.getContactPerson()) ||
                            StringUtils.isNotBlank(dto.getPhone()))
                    .collect(Collectors.toList());

            if (addressRecords.isEmpty()) {
                continue; // 没有地址信息，跳过
            }

            // 统计默认地址数量
            long defaultCount = addressRecords.stream()
                    .filter(dto -> Boolean.TRUE.equals(dto.getIsDefault()))
                    .count();

            if (defaultCount == 0) {
                // 如果没有默认地址，将第一条设为默认
                addressRecords.get(0).setIsDefault(true);
            } else if (defaultCount > 1) {
                // 如果有多个默认地址，只保留第一个为默认，其他设为非默认
                boolean firstDefaultFound = false;
                for (CustomerProfileExcelDTO dto : addressRecords) {
                    if (Boolean.TRUE.equals(dto.getIsDefault())) {
                        if (!firstDefaultFound) {
                            firstDefaultFound = true;
                            // 保持第一个为默认
                        } else {
                            // 其他的设为非默认
                            dto.setIsDefault(false);
                        }
                    }
                }
            }
        }
    }

    /**
     * 转换状态名称为状态码
     *
     * @param stateName 状态名称
     * @return 状态码
     */
    private Integer convertStateNameToCode(String stateName) {
        if (StringUtils.isBlank(stateName)) {
            return null;
        }
        for (CustomerStateEnum stateEnum : CustomerStateEnum.values()) {
            if (stateEnum.getName().equals(stateName)) {
                return stateEnum.getCode();
            }
        }
        return null;
    }

    /**
     * 转换CustomerProfileExcelDTO为CustomerEntity
     *
     * @param dto 客户档案导入DTO
     * @return 客户实体
     */
    private CustomerEntity convertToCustomerEntity(CustomerProfileExcelDTO dto) {
        CustomerEntity entity = JacksonUtil.convertObject(dto, CustomerEntity.class);
        if (dto.getCreateTime() != null) {
            entity.setCreateTime(dto.getCreateTime());
        } else {
            entity.setCreateTime(new Date());
        }
        if (dto.getUpdateTime() != null) {
            entity.setUpdateTime(dto.getUpdateTime());
        } else {
            entity.setUpdateTime(new Date());
        }
        return entity;
    }

    /**
     * 新增客户及其多个地址
     *
     * @param customerCode      客户编码
     * @param customerDataList  同一客户的多条数据（包含不同地址）
     * @param operationUsername 操作用户名
     */
    private void addCustomerWithAddresses(String customerCode, List<CustomerProfileExcelDTO> customerDataList, String operationUsername, Boolean isApproveEnabled) {
        try {
            // 取第一条记录作为客户基本信息
            CustomerProfileExcelDTO firstRecord = customerDataList.get(0);
            CustomerEntity customerEntity = convertToCustomerEntity(firstRecord);
            customerEntity.setCreateBy(operationUsername);
            customerEntity.setUpdateBy(operationUsername);
            if (CustomerStateEnum.CREATED.getCode() == customerEntity.getCusState()) {
                addCustomer(customerEntity);
            } else {
                //开启了审批导入生效还是创建态
                if (isApproveEnabled) {
                    addCustomer(customerEntity);
                } else {
                    addReleasedCustomer(customerEntity);
                }
            }

            // 批量保存所有地址
            saveCustomerAddresses(customerEntity, customerDataList);

        } catch (Exception e) {
            log.error("新增客户 {} 及其地址失败：{}", customerCode, e.getMessage(), e);
            throw new ResponseException("新增客户档案失败：" + e.getMessage());
        }
    }

    /**
     * 更新客户及其多个地址
     *
     * @param customerCode      客户编码
     * @param customerDataList  同一客户的多条数据（包含不同地址）
     * @param operationUsername 操作用户名
     */
    private void updateCustomerWithAddresses(String customerCode, List<CustomerProfileExcelDTO> customerDataList, String operationUsername, Boolean isApproveEnabled) {
        try {
            // 取第一条记录作为客户基本信息
            CustomerProfileExcelDTO firstRecord = customerDataList.get(0);
            CustomerEntity customerEntity = convertToCustomerEntity(firstRecord);
            customerEntity.setCustomerId(firstRecord.getCustomerId());
            customerEntity.setUpdateBy(operationUsername);
            customerEntity.setUpdateTime(new Date());
            updateCustomer(customerEntity);

            // 批量更新所有地址
            saveCustomerAddresses(customerEntity, customerDataList);

        } catch (Exception e) {
            log.error("更新客户 {} 及其地址失败：{}", customerCode, e.getMessage(), e);
            throw new ResponseException("更新客户档案失败：" + e.getMessage());
        }
    }

    /**
     * 批量保存客户的多个地址
     *
     * @param customerEntity   客户实体
     * @param customerDataList 同一客户的多条数据（包含不同地址）
     */
    private void saveCustomerAddresses(CustomerEntity customerEntity, List<CustomerProfileExcelDTO> customerDataList) {
        List<CustomerAddressEntity> addressList = new ArrayList<>();

        for (CustomerProfileExcelDTO customerData : customerDataList) {
            // 只有当有地址信息时才创建地址记录
            if (StringUtils.isNotBlank(customerData.getDetailAddress()) ||
                    StringUtils.isNotBlank(customerData.getContactPerson()) ||
                    StringUtils.isNotBlank(customerData.getPhone())) {

                CustomerAddressEntity addressEntity = new CustomerAddressEntity();
                addressEntity.setCustomerId(customerEntity.getCustomerId());
                addressEntity.setCustomerCode(customerEntity.getCustomerCode());
                addressEntity.setDetailAddress(customerData.getDetailAddress());
                addressEntity.setContactPerson(customerData.getContactPerson());
                addressEntity.setPhone(customerData.getPhone());
                addressEntity.setIsDefault(customerData.getIsDefault());

                // 设置省市区信息
                addressEntity.setProvinceId(customerData.getProvinceId());
                addressEntity.setProvinceName(customerData.getProvinceName());
                addressEntity.setCityId(customerData.getCityId());
                addressEntity.setCityName(customerData.getCityName());
                addressEntity.setAreaId(customerData.getAreaId());
                addressEntity.setAreaName(customerData.getAreaName());

                addressList.add(addressEntity);
            }
        }

        if (!addressList.isEmpty()) {
            // 设置地址关联
            customerEntity.setCustomerAddressList(addressList);
            // 保存地址（会先删除旧地址再保存新地址）
            customerAddressService.saveRelateCustomerAddress(customerEntity);
        }
    }

    @Override
    public Page<CustomerEntity> getList(CustomerQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<CustomerEntity> page = this.baseMapper.getList(sql, dto.getPage());
        loadCustomerAddresses(page.getRecords());
        return page;
    }

    @Override
    public CustomerFieldDetailVO detail(CustomerDetailQueryDTO dto) {
        CustomerEntity entity = null;
        // 优先使用客户编码查询
        if (StringUtils.isNotBlank(dto.getCustomerCode())) {
            entity = this.lambdaQuery()
                    .eq(CustomerEntity::getCustomerCode, dto.getCustomerCode())
                    .one();
        } else if (dto.getCustomerId() != null) {
            entity = this.getById(dto.getCustomerId());
        }
        if (entity == null) {
            return null;
        }
        // 设置状态和名称信息
        setStateAndNameForList(Stream.of(entity).collect(Collectors.toList()));
        // 转换为VO
        return JacksonUtil.convertObject(entity, CustomerFieldDetailVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerBatchInsertResultVO batchInsert(CustomerBatchInsertDTO dto) {
        List<CustomerInsertOrUpdateDTO> customers = dto.getCustomers();
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerBatchInsertResultVO.CustomerBatchInsertFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的客户
        List<String> allCustomerCodes = customers.stream()
                .map(CustomerInsertOrUpdateDTO::getCustomerCode)
                .distinct()
                .collect(Collectors.toList());
        Set<String> existingCustomerCodes = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, allCustomerCodes)
                .list()
                .stream()
                .map(CustomerEntity::getCustomerCode)
                .collect(Collectors.toSet());

        // 第一阶段：验证所有数据，收集失败项
        List<CustomerEntity> validEntities = new ArrayList<>();
        for (CustomerInsertOrUpdateDTO customerDto : customers) {
            try {
                // 检查客户是否已存在（使用批量查询结果）
                if (existingCustomerCodes.contains(customerDto.getCustomerCode())) {
                    // 客户已存在，添加到失败列表
                    resultBuilder.addFailure(CustomerBatchInsertResultVO.CustomerBatchInsertFailureVO.builder()
                            .customerCode(customerDto.getCustomerCode())
                            .failureReason("客户编码已存在")
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .build());
                    continue;
                }

                // 转换DTO为实体
                CustomerEntity entity = JacksonUtil.convertObject(customerDto, CustomerEntity.class);

                // 字段校验
                validateCustomerForBatchInsert(entity, customers);

                validEntities.add(entity);
                resultBuilder.addSuccess(customerDto.getCustomerCode());
            } catch (Exception e) {
                log.error("批量新增客户验证失败，客户编码：{}, 错误：{}", customerDto.getCustomerCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerBatchInsertResultVO.CustomerBatchInsertFailureVO.builder()
                        .customerCode(customerDto.getCustomerCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerBatchInsertResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerBatchInsertResultVO.class);
            throw new BatchOperationException("批量新增客户操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (CustomerEntity entity : validEntities) {
            try {
                // 新增客户
                if (entity.getCusState() != null && CustomerStateEnum.CREATED.getCode() == entity.getCusState()) {
                    addCustomer(entity);
                } else {
                    addReleasedCustomer(entity);
                }
            } catch (Exception e) {
                log.error("批量新增客户执行失败，客户编码：{}, 错误：{}", entity.getCustomerCode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量新增客户执行失败，客户编码：" + entity.getCustomerCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, CustomerBatchInsertResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerBatchUpdateResultVO batchUpdate(CustomerBatchUpdateDTO dto) {
        List<CustomerInsertOrUpdateDTO> customers = dto.getCustomers();
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerBatchUpdateResultVO.CustomerBatchUpdateFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询已存在的客户
        List<String> allCustomerCodes = customers.stream()
                .map(CustomerInsertOrUpdateDTO::getCustomerCode)
                .distinct()
                .collect(Collectors.toList());
        Map<String, CustomerEntity> existingCustomersMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, allCustomerCodes)
                .list()
                .stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 第一阶段：验证所有数据，收集失败项
        List<CustomerEntity> validEntities = new ArrayList<>();
        for (CustomerInsertOrUpdateDTO customerDto : customers) {
            try {
                // 检查客户是否存在（使用批量查询结果）
                CustomerEntity existingCustomer = existingCustomersMap.get(customerDto.getCustomerCode());
                if (existingCustomer == null) {
                    // 客户不存在，添加到失败列表
                    resultBuilder.addFailure(CustomerBatchUpdateResultVO.CustomerBatchUpdateFailureVO.builder()
                            .customerCode(customerDto.getCustomerCode())
                            .failureReason("客户编码不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }
                // 转换DTO为实体
                CustomerEntity entity = JacksonUtil.convertObject(customerDto, CustomerEntity.class);
                FieldUtil.copyValueTo(existingCustomer, entity);
                validEntities.add(entity);
                resultBuilder.addSuccess(customerDto.getCustomerCode());
            } catch (Exception e) {
                log.error("批量更新客户验证失败，客户编码：{}, 错误：{}", customerDto.getCustomerCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerBatchUpdateResultVO.CustomerBatchUpdateFailureVO.builder()
                        .customerCode(customerDto.getCustomerCode())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerBatchUpdateResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerBatchUpdateResultVO.class);
            throw new BatchOperationException("批量更新客户操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        for (CustomerEntity entity : validEntities) {
            try {
                // 更新客户
                updateCustomer(entity);
            } catch (Exception e) {
                log.error("批量更新客户执行失败，客户编码：{}, 错误：{}", entity.getCustomerCode(), e.getMessage(), e);
                // 执行阶段出现异常，直接抛出触发回滚
                throw new BatchOperationException("批量更新客户执行失败，客户编码：" + entity.getCustomerCode() + "，错误：" + e.getMessage(), e, null);
            }
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, CustomerBatchUpdateResultVO.class);
    }

    @Override
    public CustomerMaterialDetailVO getMaterialDetail(CustomerMaterialDetailQueryDTO dto) {
        // 查询客户物料
        CustomerMaterialListEntity entity = customerMaterialListService.lambdaQuery()
                .eq(CustomerMaterialListEntity::getCustomerCode, dto.getCustomerCode())
                .eq(CustomerMaterialListEntity::getMaterialCode, dto.getMaterialCode())
                .one();
        if (entity == null) {
            throw new ResponseException(RespCodeEnum.CUSTOMER_MATERIAL_NOT_FOUND);
        }
        // 设置关联信息
        setMaterialListRelatedInfo(Stream.of(entity).collect(Collectors.toList()));
        // 转换为VO
        CustomerMaterialDetailVO vo = JacksonUtil.convertObject(entity, CustomerMaterialDetailVO.class);
        if (entity.getMaterialFields() != null) {
            vo.setMaterialName(entity.getMaterialFields().getName());
            vo.setMaterialStandard(entity.getMaterialFields().getStandard());
        }
        if (entity.getCustomerFields() != null) {
            vo.setCustomerName(entity.getCustomerFields().getCustomerName());
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerMaterialBatchOperationResultVO batchInsertMaterials(CustomerMaterialBatchInsertDTO dto) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询客户信息
        List<String> customerCodes = dto.getMaterials().stream()
                .map(CustomerMaterialBatchInsertDTO.CustomerMaterialInsertItemDTO::getCustomerCode)
                .distinct().collect(Collectors.toList());
        Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 批量查询物料信息
        List<String> materialCodes = dto.getMaterials().stream()
                .map(CustomerMaterialBatchInsertDTO.CustomerMaterialInsertItemDTO::getMaterialCode)
                .distinct().collect(Collectors.toList());
        Map<String, MaterialEntity> materialMap = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .list().stream()
                .collect(Collectors.toMap(MaterialEntity::getCode, entity -> entity));

        // 批量查询已存在的客户物料
        List<CustomerMaterialListEntity> existingMaterials = customerMaterialListService.lambdaQuery()
                .in(CustomerMaterialListEntity::getCustomerCode, customerCodes).list();
        Set<String> existingIdentifiers = existingMaterials.stream()
                .map(entity -> entity.getCustomerCode() + "-" + entity.getMaterialCode())
                .collect(Collectors.toSet());

        // 第一阶段：验证所有数据，收集失败项
        List<CustomerMaterialListEntity> validEntities = new ArrayList<>();
        for (CustomerMaterialBatchInsertDTO.CustomerMaterialInsertItemDTO materialDto : dto.getMaterials()) {
            try {
                String identifier = materialDto.getCustomerCode() + "-" + materialDto.getMaterialCode();

                // 验证客户是否存在
                CustomerEntity customer = customerMap.get(materialDto.getCustomerCode());
                if (customer == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode(materialDto.getCustomerMaterialCode())
                            .customerMaterialName(materialDto.getCustomerMaterialName())
                            .failureReason("客户不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                // 检查物料是否存在
                MaterialEntity material = materialMap.get(materialDto.getMaterialCode());
                if (material == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode(materialDto.getCustomerMaterialCode())
                            .customerMaterialName(materialDto.getCustomerMaterialName())
                            .failureReason("物料不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                // 检查客户物料是否已存在
                if (existingIdentifiers.contains(identifier)) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode(materialDto.getCustomerMaterialCode())
                            .customerMaterialName(materialDto.getCustomerMaterialName())
                            .failureReason("客户物料已存在")
                            .errorType(BatchOperationErrorType.DATA_ALREADY_EXISTS)
                            .build());
                    continue;
                }

                CustomerMaterialListEntity entity = JacksonUtil.convertObject(materialDto, CustomerMaterialListEntity.class);
                validEntities.add(entity);
                resultBuilder.addSuccess(identifier);
            } catch (Exception e) {
                log.error("批量新增客户物料验证失败，客户编码：{}, 物料编码：{}, 错误：{}",
                        materialDto.getCustomerCode(), materialDto.getMaterialCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                        .customerCode(materialDto.getCustomerCode())
                        .materialCode(materialDto.getMaterialCode())
                        .customerMaterialCode(materialDto.getCustomerMaterialCode())
                        .customerMaterialName(materialDto.getCustomerMaterialName())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerMaterialBatchOperationResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
            throw new BatchOperationException("批量新增客户物料操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有操作
        try {
            if (!CollectionUtils.isEmpty(validEntities)) {
                customerMaterialListService.saveBatch(validEntities);
                // 同步扩展字段信息
                setMaterialListRelatedInfo(validEntities);
            }
        } catch (Exception e) {
            log.error("批量新增客户物料执行失败，错误：{}", e.getMessage(), e);
            throw new BatchOperationException("批量新增客户物料执行失败，错误：" + e.getMessage(), e, null);
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerMaterialBatchOperationResultVO batchUpdateMaterials(CustomerMaterialBatchUpdateDTO dto) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询客户信息
        List<String> customerCodes = dto.getMaterials().stream()
                .map(CustomerMaterialBatchUpdateDTO.CustomerMaterialUpdateItemDTO::getCustomerCode)
                .distinct().collect(Collectors.toList());
        Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 批量查询已存在的客户物料
        List<CustomerMaterialListEntity> existingMaterials = customerMaterialListService.lambdaQuery()
                .in(CustomerMaterialListEntity::getCustomerCode, customerCodes)
                .list();
        Map<String, CustomerMaterialListEntity> existingMaterialMap = existingMaterials.stream()
                .collect(Collectors.toMap(entity -> entity.getCustomerCode() + "-" + entity.getMaterialCode(), entity -> entity));

        // 第一阶段：验证所有数据，收集失败项
        List<CustomerMaterialListEntity> validEntities = new ArrayList<>();
        for (CustomerMaterialBatchUpdateDTO.CustomerMaterialUpdateItemDTO materialDto : dto.getMaterials()) {
            try {
                String identifier = materialDto.getCustomerCode() + "-" + materialDto.getMaterialCode();

                // 验证客户是否存在
                CustomerEntity customer = customerMap.get(materialDto.getCustomerCode());
                if (customer == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode(materialDto.getCustomerMaterialCode())
                            .customerMaterialName(materialDto.getCustomerMaterialName())
                            .failureReason("客户不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                // 检查客户物料是否存在
                CustomerMaterialListEntity existing = existingMaterialMap.get(identifier);
                if (existing == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode(materialDto.getCustomerMaterialCode())
                            .customerMaterialName(materialDto.getCustomerMaterialName())
                            .failureReason("客户物料不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                // 构建更新实体，只更新非空字段
                CustomerMaterialListEntity entity = JacksonUtil.convertObject(materialDto, CustomerMaterialListEntity.class);
                FieldUtil.copyValueTo(existing, entity);
                validEntities.add(entity);
                resultBuilder.addSuccess(identifier);

            } catch (Exception e) {
                log.error("批量更新客户物料验证失败，客户编码：{}, 物料编码：{}, 错误：{}",
                        materialDto.getCustomerCode(), materialDto.getMaterialCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                        .customerCode(materialDto.getCustomerCode())
                        .materialCode(materialDto.getMaterialCode())
                        .customerMaterialCode(materialDto.getCustomerMaterialCode())
                        .customerMaterialName(materialDto.getCustomerMaterialName())
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerMaterialBatchOperationResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
            throw new BatchOperationException("批量更新客户物料操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有更新操作
        try {
            if (!CollectionUtils.isEmpty(validEntities)) {
                customerMaterialListService.updateBatchById(validEntities);
            }
        } catch (Exception e) {
            log.error("批量更新客户物料执行失败，错误：{}", e.getMessage(), e);
            throw new BatchOperationException("批量更新客户物料执行失败，错误：" + e.getMessage(), e);
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CustomerMaterialBatchOperationResultVO batchDeleteMaterials(CustomerMaterialBatchDeleteDTO dto) {
        // 使用工具类构建结果
        BatchOperationResultBuilder<CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO> resultBuilder =
                BatchOperationResultBuilder.create();

        // 批量查询客户信息
        List<String> customerCodes = dto.getMaterials().stream()
                .map(CustomerMaterialBatchDeleteDTO.CustomerMaterialDeleteItemDTO::getCustomerCode)
                .distinct().collect(Collectors.toList());
        Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 批量查询已存在的客户物料
        List<CustomerMaterialListEntity> existingMaterials = customerMaterialListService.lambdaQuery()
                .in(CustomerMaterialListEntity::getCustomerCode, customerCodes)
                .list();
        Map<String, CustomerMaterialListEntity> existingMaterialMap = existingMaterials.stream()
                .collect(Collectors.toMap(entity -> entity.getCustomerCode() + "-" + entity.getMaterialCode(), entity -> entity));

        // 第一阶段：验证所有数据，收集失败项
        List<CustomerMaterialBatchDeleteDTO.CustomerMaterialDeleteItemDTO> validItems = new ArrayList<>();
        for (CustomerMaterialBatchDeleteDTO.CustomerMaterialDeleteItemDTO materialDto : dto.getMaterials()) {
            try {
                String identifier = materialDto.getCustomerCode() + "-" + materialDto.getMaterialCode();

                // 验证客户是否存在
                CustomerEntity customer = customerMap.get(materialDto.getCustomerCode());
                if (customer == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode("")
                            .customerMaterialName("")
                            .failureReason("客户不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                // 检查客户物料是否存在
                CustomerMaterialListEntity existing = existingMaterialMap.get(identifier);
                if (existing == null) {
                    resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                            .customerCode(materialDto.getCustomerCode())
                            .materialCode(materialDto.getMaterialCode())
                            .customerMaterialCode("")
                            .customerMaterialName("")
                            .failureReason("客户物料不存在")
                            .errorType(BatchOperationErrorType.DATA_NOT_FOUND)
                            .build());
                    continue;
                }

                validItems.add(materialDto);
                resultBuilder.addSuccess(identifier);

            } catch (Exception e) {
                log.error("批量删除客户物料验证失败，客户编码：{}, 物料编码：{}, 错误：{}",
                        materialDto.getCustomerCode(), materialDto.getMaterialCode(), e.getMessage(), e);
                resultBuilder.addFailure(CustomerMaterialBatchOperationResultVO.CustomerMaterialBatchOperationFailureVO.builder()
                        .customerCode(materialDto.getCustomerCode())
                        .materialCode(materialDto.getMaterialCode())
                        .customerMaterialCode("")
                        .customerMaterialName("")
                        .failureReason(e.getMessage())
                        .errorType(BatchOperationErrorType.SYSTEM_ERROR)
                        .build());
            }
        }

        // 如果有失败项，抛出异常触发事务回滚
        if (resultBuilder.getFailedCount() > 0) {
            CustomerMaterialBatchOperationResultVO result = JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
            throw new BatchOperationException("批量删除客户物料操作失败，存在" + resultBuilder.getFailedCount() + "个失败项", result);
        }

        // 第二阶段：执行所有删除操作
        try {
            if (!CollectionUtils.isEmpty(validItems)) {
                // 收集要删除的客户物料ID
                List<Integer> idsToDelete = new ArrayList<>();
                for (CustomerMaterialBatchDeleteDTO.CustomerMaterialDeleteItemDTO materialDto : validItems) {
                    String identifier = materialDto.getCustomerCode() + "-" + materialDto.getMaterialCode();
                    CustomerMaterialListEntity existing = existingMaterialMap.get(identifier);
                    if (existing != null) {
                        idsToDelete.add(existing.getId());
                    }
                }

                // 批量删除
                if (!CollectionUtils.isEmpty(idsToDelete)) {
                    customerMaterialListService.removeByIds(idsToDelete);
                }
            }
        } catch (Exception e) {
            log.error("批量删除客户物料执行失败，错误：{}", e.getMessage(), e);
            throw new BatchOperationException("批量删除客户物料执行失败，错误：" + e.getMessage(), e);
        }

        // 构建结果
        return JacksonUtil.convertObject(resultBuilder, CustomerMaterialBatchOperationResultVO.class);
    }

    /**
     * 设置客户物料列表的关联信息
     */
    private void setMaterialListRelatedInfo(List<CustomerMaterialListEntity> records) {
        if (CollectionUtils.isEmpty(records)) {
            return;
        }

        // 获取物料信息
        Set<String> materialCodes = records.stream()
                .map(CustomerMaterialListEntity::getMaterialCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, MaterialEntity> materialMap = materialService.lambdaQuery()
                .in(MaterialEntity::getCode, materialCodes)
                .list().stream()
                .collect(Collectors.toMap(MaterialEntity::getCode, entity -> entity));

        // 获取客户信息
        Set<String> customerCodes = records.stream()
                .map(CustomerMaterialListEntity::getCustomerCode)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.toSet());
        Map<String, CustomerEntity> customerMap = this.lambdaQuery()
                .in(CustomerEntity::getCustomerCode, customerCodes)
                .list().stream()
                .collect(Collectors.toMap(CustomerEntity::getCustomerCode, entity -> entity));

        // 设置关联信息
        for (CustomerMaterialListEntity record : records) {
            record.setMaterialFields(materialMap.get(record.getMaterialCode()));
            record.setCustomerFields(customerMap.get(record.getCustomerCode()));
        }
    }

}
