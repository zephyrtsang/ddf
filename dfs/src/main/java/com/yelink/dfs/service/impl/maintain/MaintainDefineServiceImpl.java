package com.yelink.dfs.service.impl.maintain;

import cn.hutool.core.collection.CollUtil;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.maintain.MaintainDefineStateEnum;
import com.yelink.dfs.constant.maintain.MaintainTypeDictEnum;
import com.yelink.dfs.constant.rule.RulePrefixEnum;
import com.yelink.dfs.entity.defect.DefectDefineEntity;
import com.yelink.dfs.entity.defect.DefectMaintainEntity;
import com.yelink.dfs.entity.defect.dto.DefineBatchUpdateDTO;
import com.yelink.dfs.entity.defect.dto.TypeEnumDTO;
import com.yelink.dfs.entity.maintain.MaintainDefineEntity;
import com.yelink.dfs.entity.maintain.MaintainRecordEntity;
import com.yelink.dfs.entity.maintain.MaintainSchemeDetailEntity;
import com.yelink.dfs.entity.maintain.dto.MaintainDefineExcelDTO;
import com.yelink.dfs.entity.order.CustomerEntity;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.defect.DefectDefineMapper;
import com.yelink.dfs.mapper.maintain.MaintainDefineMapper;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.common.UniqueCodeGeneratorService;
import com.yelink.dfs.service.defect.BaseTypeService;
import com.yelink.dfs.service.defect.DefectMaintainService;
import com.yelink.dfs.service.maintain.MaintainDefineService;
import com.yelink.dfs.service.maintain.MaintainRecordService;
import com.yelink.dfs.service.maintain.MaintainSchemeDetailService;
import com.yelink.dfs.service.order.RuleSeqService;
import com.yelink.dfs.service.rule.NumberRuleService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.CodeDuplicateCheckUtil;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.rule.NumberCodeDTO;
import com.yelink.dfscommon.dto.dfs.RuleSeqDTO;
import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.ExcelUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-10-19 10:35
 */
@Service
public class MaintainDefineServiceImpl extends ServiceImpl<MaintainDefineMapper, MaintainDefineEntity> implements MaintainDefineService {

    @Resource
    private SysUserService userService;
    @Resource
    private BaseTypeService baseTypeService;
    @Resource
    private MaintainRecordService recordService;
    @Resource
    private MaintainSchemeDetailService detailService;
    @Resource
    private MessagePushToKafkaService kafkaService;
    @Resource
    private DefectMaintainService defectMaintainService;
    @Resource
    private DefectDefineMapper defectDefineMapper;
    @Resource
    private RuleSeqService ruleSeqService;
    @Resource
    private NumberRuleService numberRuleService;

    @Override
    public Page<MaintainDefineEntity> getList(String maintainName, String maintainType, Integer current, Integer size, String states, String description) {
        LambdaQueryWrapper<MaintainDefineEntity> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotBlank(maintainName)) {
            wrapper.like(MaintainDefineEntity::getMaintainName, maintainName);
        }
        if (StringUtils.isNotBlank(maintainType)) {
            wrapper.eq(MaintainDefineEntity::getMaintainType, maintainType);
        }
        //状态
        if (StringUtils.isNotBlank(states)) {
            List<Integer> processStatus = Arrays.stream(states.split(Constants.SEP)).map(Integer::valueOf).collect(Collectors.toList());
            wrapper.in(MaintainDefineEntity::getState, processStatus);
        }
        wrapper.like(StringUtils.isNotBlank(description), MaintainDefineEntity::getDescription, description);
        wrapper.orderByDesc(MaintainDefineEntity::getCreateTime)
                .orderByDesc(MaintainDefineEntity::getMaintainId);
        Page<MaintainDefineEntity> page = new Page<>();
        if (current == null || size == null) {
            List<MaintainDefineEntity> list = this.list(wrapper);
            page.setRecords(list).setTotal(list.size()).setCurrent(1).setSize(list.size());
        } else {
            page = this.page(new Page<>(current, size), wrapper);
        }
        List<MaintainDefineEntity> records = page.getRecords();
        setNameByList(records);
        setDefectByList(records);
        return page;
    }

    @Override
    public void setDefectByList(List<MaintainDefineEntity> maintainDefineEntityList) {
        if (CollUtil.isEmpty(maintainDefineEntityList)) {
            return;
        }
        List<Integer> defectIds = null;
        StringBuilder defectCodesSB = null;
        StringBuilder defectNamesSB = null;
        for (MaintainDefineEntity maintainDefineEntity : maintainDefineEntityList) {
            List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByMaintainId(maintainDefineEntity.getMaintainId());
            defectIds = new ArrayList<>();
            defectCodesSB = new StringBuilder();
            defectNamesSB = new StringBuilder();
            if (!defectMaintainEntityList.isEmpty()) {
                for (DefectMaintainEntity item : defectMaintainEntityList) {
                    DefectDefineEntity defectDefineEntity = defectDefineMapper.selectById(item.getDefectId());
                    if (defectDefineEntity != null) {
                        defectIds.add(defectDefineEntity.getDefectId());
                        defectCodesSB.append(defectDefineEntity.getDefectCode()).append(",");
                        defectNamesSB.append(defectDefineEntity.getDefectName()).append(",");
                    }
                }
                maintainDefineEntity.setDefectIds(defectIds);
                maintainDefineEntity.setDefectCodes(defectCodesSB.length() > 0 ? defectCodesSB.substring(0, defectCodesSB.length() - 1) : "");
                maintainDefineEntity.setDefectNames(defectNamesSB.length() > 0 ? defectNamesSB.substring(0, defectNamesSB.length() - 1) : "");
            }
        }
    }

    @Override
    public MaintainDefineEntity getDetailById(Integer defectId) {
        MaintainDefineEntity entity = this.getById(defectId);

        List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByMaintainId(defectId);
        List<Integer> defectIds = new ArrayList<>();
        StringBuilder defectCodeNamesSB = new StringBuilder();
        if (!defectMaintainEntityList.isEmpty()) {
            for (DefectMaintainEntity item : defectMaintainEntityList) {
                DefectDefineEntity defectDefineEntity = defectDefineMapper.selectById(item.getDefectId());
                if (defectDefineEntity != null) {
                    defectIds.add(defectDefineEntity.getDefectId());
                    defectCodeNamesSB.append(defectDefineEntity.getDefectCode()).append("-").append(defectDefineEntity.getDefectName()).append(",");
                }
            }
        }

        if (entity != null) {
            setNameByEntity(entity);
            entity.setDefectIds(defectIds);
            entity.setDefectCodeNames(defectCodeNamesSB.length() > 0 ? defectCodeNamesSB.substring(0, defectCodeNamesSB.length() - 1) : "");
        }
        return entity;
    }

    private void setNameByEntity(MaintainDefineEntity entity) {
        entity.setStateName(MaintainDefineStateEnum.getNameByCode(entity.getState()));
        entity.setMaintainTypeName(baseTypeService.getMaintainTypeNameByCode(entity.getMaintainType()));
        String createBy = entity.getCreateBy();
        String updateBy = entity.getUpdateBy();
        String nickname = userService.getNicknameByUsername(createBy);
        entity.setCreateByName(nickname);
        if (StringUtils.isBlank(updateBy)) {
            return;
        }
        if (updateBy.equals(createBy)) {
            entity.setUpdateByName(nickname);
        } else {
            entity.setUpdateByName(userService.getNicknameByUsername(updateBy));
        }
    }

    private void setNameByList(List<MaintainDefineEntity> list) {
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        String[] userNames = Stream.concat(list.stream().map(MaintainDefineEntity::getCreateBy),
                list.stream().map(MaintainDefineEntity::getCreateBy)).filter(StringUtils::isNotBlank)
                .distinct().toArray(String[]::new);
        List<SysUserEntity> userEntities = userService.selectByUsernames(userNames);
        Map<String, String> map = userEntities.stream()
                .collect(Collectors.toMap(o -> o.getUsername().toLowerCase(), SysUserEntity::getNickname));
        list.forEach(o -> {
            o.setStateName(MaintainDefineStateEnum.getNameByCode(o.getState()));
            o.setMaintainTypeName(baseTypeService.getMaintainTypeNameByCode(o.getMaintainType()));
            o.setCreateByName(map.get(o.getCreateBy()));
            o.setUpdateByName(map.get(o.getUpdateBy()));
        });
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void removeDefineById(Integer maintainId) {
        MaintainDefineEntity entity = this.getById(maintainId);
        if (entity == null) {
            return;
        }
        // 如果是生效状态的删除：需满足：无关联的质检返工记录、质检返工方案
        if (entity.getState().equals(MaintainDefineStateEnum.RELEASED.getCode())) {
            Long recordCount = recordService.lambdaQuery().eq(MaintainRecordEntity::getMaintainId, maintainId).count();
            if (recordCount > 0 ) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_MAINTAIN_RECORD);
            }
            Long planCount = detailService.lambdaQuery().eq(MaintainSchemeDetailEntity::getMaintainId, maintainId).count();
            if (planCount > 0 ) {
                throw new ResponseException(RespCodeEnum.EXIST_RELATED_MAINTAIN_PLAN);
            }
        }

        this.removeById(maintainId);
        LambdaQueryWrapper<MaintainSchemeDetailEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainSchemeDetailEntity::getMaintainId, maintainId);
        detailService.remove(wrapper);
        defectMaintainService.deleteByMaintainId(maintainId);
        kafkaService.pushOldMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_DEFINE_DELETE_MESSAGE);
    }

    @Override
    public void exportDefineList(String maintainName, String maintainType, HttpServletResponse response) throws IOException {
        Page<MaintainDefineEntity> page = getList(maintainName, maintainType, null, null, null, null);
        List<MaintainDefineEntity> list = page.getRecords();
        String jsonString = JSONObject.toJSONString(list);
        List<MaintainDefineExcelDTO> dtos = JSONArray.parseArray(jsonString, MaintainDefineExcelDTO.class);

        if (CollUtil.isNotEmpty(dtos)) {
            for (MaintainDefineExcelDTO dto : dtos) {
                List<DefectMaintainEntity> defectMaintainEntityList = defectMaintainService.listByMaintainId(dto.getMaintainId());
                if (CollUtil.isNotEmpty(defectMaintainEntityList)) {
                    StringBuilder defectCodeSB = new StringBuilder();
                    StringBuilder defectNameSB = new StringBuilder();
                    for (DefectMaintainEntity item : defectMaintainEntityList) {
                        DefectDefineEntity defectDefineEntity = defectDefineMapper.selectById(item.getDefectId());
                        if (defectDefineEntity != null) {
                            defectCodeSB.append(defectDefineEntity.getDefectCode());
                            defectCodeSB.append(",");
                            defectNameSB.append(defectDefineEntity.getDefectName());
                            defectNameSB.append(",");
                        }
                    }
                    dto.setDefectCodes(defectCodeSB.substring(0, defectCodeSB.length() - 1));
                    dto.setDefectNames(defectNameSB.substring(0, defectNameSB.length() - 1));
                }
            }
        }

        EasyExcelUtil.export(response, "defectExcel", "Sheet1", dtos, MaintainDefineExcelDTO.class);
    }

    @Override
    public List<MaintainDefineEntity> getReleasedList() {
        LambdaQueryWrapper<MaintainDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainDefineEntity::getState, MaintainDefineStateEnum.RELEASED.getCode());
        List<MaintainDefineEntity> list = this.list(wrapper);
        setNameByList(list);
        return list;
    }

    @Override
    public JSONObject previewBeforeImport(MultipartFile file) {
        JSONObject jsonObject = new JSONObject();
        if (!ExcelUtil.isExcelFile(file.getOriginalFilename())) {
            throw new ResponseException(RespCodeEnum.PARSING_DATA_IS_EMPTY);
        }
        List<MaintainDefineExcelDTO> dtos = EasyExcelUtil.analysisExcel(file, MaintainDefineExcelDTO.class);
        if (CollectionUtils.isEmpty(dtos)) {
            jsonObject.put("import", null);
            jsonObject.put("wrong", null);
            return jsonObject;
        }
        Set<String> codes = dtos.stream().map(MaintainDefineExcelDTO::getMaintainCode).collect(Collectors.toSet());
        LambdaQueryWrapper<MaintainDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.in(MaintainDefineEntity::getMaintainCode, codes);
        List<MaintainDefineEntity> entities = this.list(wrapper);
        List<String> collect = entities.stream().map(MaintainDefineEntity::getMaintainCode).collect(Collectors.toList());
        List<TypeEnumDTO> typeList = baseTypeService.getTypeList(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), null);
        Map<String, String> typeMap = typeList.stream().collect(Collectors.toMap(TypeEnumDTO::getCode, TypeEnumDTO::getName));
        List<String> stateNames = Arrays.stream(MaintainDefineStateEnum.values()).map(MaintainDefineStateEnum::getName).collect(Collectors.toList());
        List<DefectDefineEntity> defectDefineEntityList = defectDefineMapper.selectList(null);
        Map<String, String> defectCodeNameMap = defectDefineEntityList.isEmpty() ? new HashMap<>() : defectDefineEntityList.stream().collect(Collectors.toMap(DefectDefineEntity::getDefectCode, DefectDefineEntity::getDefectName, (k1, k2) -> k2));

        Map<String, MaintainDefineExcelDTO> map = dtos.stream().filter(o -> {
            boolean b = true;
            StringBuilder builder = new StringBuilder();
            if (StringUtils.isBlank(o.getMaintainCode())) {
                builder.append("维修编号为空;");
                b = false;
            }
            if (StringUtils.isBlank(o.getMaintainName())) {
                builder.append("维修名称为空;");
                b = false;
            }
            if (StringUtils.isBlank(o.getMaintainTypeName())) {
                builder.append("维修类型为空;");
                b = false;
            }
            if (StringUtils.isBlank(o.getStateName())) {
                builder.append("状态为空;");
                b = false;
            }
            if (collect.contains(o.getMaintainCode())) {
                builder.append("编号已存在");
                b = false;
            }
            if (!typeMap.containsKey(o.getMaintainType())) {
                builder.append("未找到该维修类型代号");
                b = false;
            } else {
                o.setMaintainTypeName(typeMap.get(o.getMaintainType()));
            }
            if (!stateNames.contains(o.getStateName())) {
                builder.append("状态只有创建、生效");
                b = false;
            }
            if (!StringUtils.isBlank(o.getDefectCodes())) {
                if (StringUtils.isBlank(o.getDefectNames())) {
                    builder.append("不良代号不为空时，不良名称不能为空");
                    b = false;
                } else {
                    String maintainCheck = checkDefectnData(o.getDefectCodes(), o.getDefectNames(), defectCodeNameMap);
                    if (!StringUtils.isBlank(maintainCheck)) {
                        builder.append(maintainCheck);
                        b = false;
                    }
                }
            }
            String string = builder.toString();
            if (StringUtils.isNotBlank(string)) {
                o.setImportReason(string);
            }
            return b;
        }).collect(Collectors.toMap(MaintainDefineExcelDTO::getMaintainCode, o -> o, (o1, o2) -> {
            o1.setImportReason("编号重复");
            return o2;
        }));
        ArrayList<MaintainDefineExcelDTO> legalData = new ArrayList<>(map.values());
        jsonObject.put("import", legalData);
        dtos.removeAll(legalData);
        jsonObject.put("wrong", dtos);
        return jsonObject;
    }

    private String checkDefectnData(String defectCodes, String defectNames, Map<String, String> defectCodeNameMap) {
        String[] defectCodeArr = defectCodes.split(",");
        String[] defectNameArr = defectNames.split(",");
        if (defectCodeArr.length != defectNameArr.length) {
            return "不良代号和不良名称的个数不一致";
        }

        for (int m = 0, n = defectCodeArr.length; m < n; m++) {
            if (!defectCodeNameMap.containsKey(defectCodeArr[m])) {
                return new StringBuilder().append("不良代号【").append(defectCodeArr[m]).append("】不存在").toString();
            }
            if (!defectCodeNameMap.get(defectCodeArr[m]).equals(defectNameArr[m])) {
                return new StringBuilder().append("不良代号【").append(defectCodeArr[m]).append("】对应的不良名称是【").append(defectCodeNameMap.get(defectCodeArr[m])).append("】而不是【").append(defectNameArr[m]).append("】").toString();
            }
        }
        return "";
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void saveImport(List<MaintainDefineExcelDTO> dtos, String username) {
        if (CollectionUtils.isEmpty(dtos)) {
            return;
        }
        ArrayList<MaintainDefineEntity> list = new ArrayList<>(dtos.size());
        Date date = new Date();
        for (MaintainDefineExcelDTO dto : dtos) {
            list.add(MaintainDefineEntity.builder()
                    .maintainCode(dto.getMaintainCode())
                    .maintainName(dto.getMaintainName())
                    .maintainType(baseTypeService.getMaintainTypeByName(dto.getMaintainTypeName()))
                    .defectCodes(dto.getDefectCodes())
                    .defectNames(dto.getDefectNames())
                    .state(MaintainDefineStateEnum.getCodeByName(dto.getStateName()))
                    .remark(dto.getRemark())
                    .description(dto.getDescription())
                    .createBy(username)
                    .createTime(date)
                    .build());
        }
        this.saveBatch(list);

        // 保存不良对应维修类型
        Map<String, Integer> defineCodeIdMap = new HashMap<>(); // 用于存放维修代号和维修主键ID的绑定关系
        List<DefectMaintainEntity> defectMaintainEntityList = new ArrayList<>();
        for (MaintainDefineEntity maintainDefineEntity : list) {
            if (StringUtils.isEmpty(maintainDefineEntity.getDefectCodes())) {
                continue;
            }
            String[] defectCodeArr = maintainDefineEntity.getDefectCodes().split(",");
            if (defectCodeArr.length == 0) {
                continue;
            }
            for (int m = 0, n = defectCodeArr.length; m < n; m++) {
                LambdaQueryWrapper<DefectDefineEntity> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(DefectDefineEntity::getDefectCode, defectCodeArr[m]);
                if (!defineCodeIdMap.containsKey(defectCodeArr[m])) {
                    DefectDefineEntity defectDefineEntity = defectDefineMapper.selectOne(wrapper);
                    if (defectDefineEntity == null) {
                        continue;
                    }
                    defineCodeIdMap.put(defectCodeArr[m], defectDefineEntity.getDefectId());
                }
                DefectMaintainEntity defectMaintainEntity = new DefectMaintainEntity();
                defectMaintainEntity.setMaintainId(maintainDefineEntity.getMaintainId());
                defectMaintainEntity.setDefectId(defineCodeIdMap.get(defectCodeArr[m]));
                defectMaintainEntityList.add(defectMaintainEntity);
            }
        }

        defectMaintainService.saveBatch(defectMaintainEntityList);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addDefine(MaintainDefineEntity entity) {
        // 维修定义编码生成逻辑调整
        Map<String, String> numberMap = new HashMap<>();
        numberMap.put("31", entity.getMaintainType());

        if (Objects.nonNull(entity.getNumberRuleId())) {
            // 有numberRuleId时，使用编码规则生成编码
            RuleSeqDTO.RuleSeqDTOBuilder ruleSeqBuilder = RuleSeqDTO.builder()
                    .id(entity.getNumberRuleId())
                    .numberMap(numberMap);

            // 如果传入了编码，将其作为人工输入信息
            if (StringUtils.isNotBlank(entity.getMaintainCode())) {
                Map<String, String> artificialMap = new HashMap<>(numberMap);
                artificialMap.put(RulePrefixEnum.ARTIFICIAL_TYPE.getCode(), entity.getMaintainCode());
                ruleSeqBuilder.numberMap(artificialMap);
            }

            // 使用工具类创建重复检查函数并生成唯一编码
            String uniqueCode = CodeDuplicateCheckUtil.generateUniqueCode(ruleSeqBuilder.build(), this, MaintainDefineEntity::getMaintainCode);
            entity.setMaintainCode(uniqueCode);
        } else {
            // 没有numberRuleId的情况
            if (StringUtils.isBlank(entity.getMaintainCode())) {
                // 传入的编码为空且没有numberRuleId，抛出异常
                throw new ResponseException(RespCodeEnum.NEED_NUMBER_RULE);
            } else {
                // 传入的编码有值但没有numberRuleId，直接使用传入的编码作为最终值
                // 检查重复
                MaintainDefineEntity defineEntity = getByCode(entity.getMaintainCode());
                if (defineEntity != null) {
                    throw new ResponseException("编号重复");
                }
            }
        }
        entity.setState(MaintainDefineStateEnum.CREATE.getCode());
        this.save(entity);
        // 保存 不良
        if (CollUtil.isNotEmpty(entity.getDefectIds())) {
            defectMaintainService.saveByMaintainId(entity.getMaintainId(), entity.getDefectIds());
        }
        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_DEFINE_ADD_MESSAGE);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void updateByMaintainId(MaintainDefineEntity entity) {
        Integer maintainId = entity.getMaintainId();
        MaintainDefineEntity maintainDefineEntity = this.getById(maintainId);
        if (maintainDefineEntity.getState().equals(MaintainDefineStateEnum.RELEASED.getCode())) {
            if (!StringUtils.equals(maintainDefineEntity.getRemark(), entity.getRemark())) {
                throw new ResponseException(RespCodeEnum.NOT_ALLOW_TO_UPDATE_REMARK);
            }
        }
        updateById(entity);
        // 保存 不良
        defectMaintainService.saveByMaintainId(entity.getMaintainId(), entity.getDefectIds());

        kafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.MAINTAIN_DEFINE_UPDATE_MESSAGE);
    }

    private MaintainDefineEntity getByCode(String maintainCode) {
        LambdaQueryWrapper<MaintainDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainDefineEntity::getMaintainCode, maintainCode);
        return this.getOne(wrapper);
    }

    /**
     * 删除维修类型
     *
     * @param code
     */
    @Override
    public void removeMaintainTypeByCode(String code) {
        LambdaQueryWrapper<MaintainDefineEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(MaintainDefineEntity::getMaintainType, code).last("limit 1");
        MaintainDefineEntity defineEntity = this.getOne(wrapper);
        LambdaQueryWrapper<MaintainRecordEntity> recordWrapper = new LambdaQueryWrapper<>();
        recordWrapper.eq(MaintainRecordEntity::getMaintainType, code).last("limit 1");
        MaintainRecordEntity recordEntity = recordService.getOne(recordWrapper);
        if (defineEntity != null || recordEntity != null) {
            throw new ResponseException(RespCodeEnum.TYPE_IS_OCCUPIED);
        }
        baseTypeService.removeTypeByCode(MaintainTypeDictEnum.MAINTAIN_TYPE.getCode(), code);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void addReleasedDefine(MaintainDefineEntity entity) {
        addDefine(entity);
        entity.setState(MaintainDefineStateEnum.RELEASED.getCode());
        updateByMaintainId(entity);
    }

    @Override
    public void batchUpdateDefine(DefineBatchUpdateDTO batchUpdateDTO) {
        this.lambdaUpdate()
                .in(MaintainDefineEntity::getMaintainId, batchUpdateDTO.getIds())
                .set(MaintainDefineEntity::getState, batchUpdateDTO.getState())
                .update();
    }
}
