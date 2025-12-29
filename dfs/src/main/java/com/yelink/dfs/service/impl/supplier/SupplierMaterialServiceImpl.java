package com.yelink.dfs.service.impl.supplier;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.constant.supplier.SupplierMaterialStateEnum;
import com.yelink.dfs.entity.product.MaterialEntity;
import com.yelink.dfs.entity.supplier.SupplierEntity;
import com.yelink.dfs.entity.supplier.SupplierMaterialEntity;
import com.yelink.dfs.mapper.supplier.SupplierMaterialMapper;
import com.yelink.dfscommon.vo.dfs.MaterialFieldVO;
import com.yelink.dfs.open.v2.supplier.dto.SupplierMaterialQueryDTO;
import com.yelink.dfs.open.v2.supplier.vo.SupplierMaterialVO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.product.MaterialService;
import com.yelink.dfs.service.supplier.SupplierMaterialService;
import com.yelink.dfs.service.supplier.SupplierService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfs.utils.SqlUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.entity.CommonType;
import com.yelink.dfscommon.entity.dfs.supplier.SupplierMaterialSelectDTO;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.JacksonUtil;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.yelink.dfs.constant.Constant.SEP;

/**
 * Service
 *
 * @author zhuangweiqin
 * @Date 2021-04-07 15:26
 */
@Service
public class SupplierMaterialServiceImpl extends ServiceImpl<SupplierMaterialMapper, SupplierMaterialEntity> implements SupplierMaterialService {

    @Autowired
    private MessagePushToKafkaService messagePushToKafkaService;
    @Lazy
    @Autowired
    private MaterialService materialService;

    @Override
    public SupplierMaterialEntity removeEntityById(Integer materialId, Integer supplierId) {
        if (materialId == null || supplierId == null) {
            return null;
        }
        LambdaQueryWrapper<SupplierMaterialEntity> qw = new LambdaQueryWrapper<>();
        qw.eq(SupplierMaterialEntity::getSupplierId, supplierId);
        qw.eq(SupplierMaterialEntity::getMaterialId, materialId);
        SupplierMaterialEntity supplierMaterialEntity = this.getOne(qw);
        this.remove(qw);
        // 调用删除供应商物料的方法时，推送消息
        messagePushToKafkaService.pushNewMessage(supplierMaterialEntity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.SUPPLIER_MATERIAL_DELETE_MESSAGE);
        return supplierMaterialEntity;
    }

    @Override
    public void removeBySupplierId(Integer supplierId) {
        LambdaQueryWrapper<SupplierMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierMaterialEntity::getSupplierId, supplierId);
        this.remove(wrapper);
    }

    @Override
    public void removeByMaterialId(Integer materialId) {
        LambdaQueryWrapper<SupplierMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SupplierMaterialEntity::getMaterialId, materialId);
        this.remove(wrapper);
    }

    @Override
    public Page<SupplierMaterialEntity> getSupplierMaterialListByCondition(SupplierMaterialSelectDTO dto) {
        LambdaQueryWrapper<SupplierMaterialEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StringUtils.isNotBlank(dto.getSupplierMaterialCode()), SupplierMaterialEntity::getSupplierMaterialCode, dto.getSupplierMaterialCode())
                .like(StringUtils.isNotBlank(dto.getSupplierMaterialName()), SupplierMaterialEntity::getSupplierMaterialName, dto.getSupplierMaterialName())
                .eq(!ObjectUtils.isEmpty(dto.getMaterialId()), SupplierMaterialEntity::getMaterialId, dto.getMaterialId())
                .eq(!ObjectUtils.isEmpty(dto.getSupplierId()), SupplierMaterialEntity::getSupplierId, dto.getSupplierId())
                .eq(StringUtils.isNotEmpty(dto.getSupplierCode()), SupplierMaterialEntity::getSupplierCode, dto.getSupplierCode())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldOne()), SupplierMaterialEntity::getSupplierMaterialExtendFieldOne, dto.getSupplierMaterialExtendFieldOne())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldTwo()), SupplierMaterialEntity::getSupplierMaterialExtendFieldTwo, dto.getSupplierMaterialExtendFieldTwo())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldThree()), SupplierMaterialEntity::getSupplierMaterialExtendFieldThree, dto.getSupplierMaterialExtendFieldThree())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldFour()), SupplierMaterialEntity::getSupplierMaterialExtendFieldFour, dto.getSupplierMaterialExtendFieldFour())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldFive()), SupplierMaterialEntity::getSupplierMaterialExtendFieldFive, dto.getSupplierMaterialExtendFieldFive())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldSix()), SupplierMaterialEntity::getSupplierMaterialExtendFieldSix, dto.getSupplierMaterialExtendFieldSix())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldSeven()), SupplierMaterialEntity::getSupplierMaterialExtendFieldSeven, dto.getSupplierMaterialExtendFieldSeven())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldEight()), SupplierMaterialEntity::getSupplierMaterialExtendFieldEight, dto.getSupplierMaterialExtendFieldEight())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldNine()), SupplierMaterialEntity::getSupplierMaterialExtendFieldNine, dto.getSupplierMaterialExtendFieldNine())
                .eq(StringUtils.isNotEmpty(dto.getSupplierMaterialExtendFieldTen()), SupplierMaterialEntity::getSupplierMaterialExtendFieldTen, dto.getSupplierMaterialExtendFieldTen())
        ;
        if (StringUtils.isNotBlank(dto.getSupplierCategory())) {
            SupplierService supplierService = SpringUtil.getBean(SupplierService.class);
            List<String> categories = Arrays.stream(dto.getSupplierCategory().split(SEP)).collect(Collectors.toList());
            List<String> supplierCodes = supplierService.lambdaQuery().in(SupplierEntity::getCategory, categories)
                    .list().stream().map(SupplierEntity::getCode)
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(supplierCodes)) {
                wrapper.isNull(SupplierMaterialEntity::getId);
            } else {
                wrapper.in(SupplierMaterialEntity::getSupplierCode, supplierCodes);
            }
        }

        // 分页查询
        Page<SupplierMaterialEntity> page = this.page(dto.sortPage(), wrapper);
        if (CollectionUtils.isEmpty(page.getRecords())) {
            return new Page<>();
        }
        List<SupplierMaterialEntity> records = page.getRecords();
        for (SupplierMaterialEntity record : records) {
            record.setMaterialFields(materialService.getById(record.getMaterialId()));
        }
        return page;
    }

    @Override
    public List<CommonType> getMaterialAllState() {
        SupplierMaterialStateEnum[] values = SupplierMaterialStateEnum.values();
        List<CommonType> states = new ArrayList<>();
        for (SupplierMaterialStateEnum stateEnum : values) {
            states.add(CommonType.builder().code(stateEnum.getCode()).name(stateEnum.getName()).build());
        }
        return states;
    }

    @Override
    public Page<SupplierMaterialVO> getSupplierMaterialList2(SupplierMaterialQueryDTO dto) {
        String sql = SqlUtil.getSql(dto);
        Page<SupplierMaterialEntity> page = this.baseMapper.getList(sql, dto.getPage());
        Page<SupplierMaterialVO> voPage = JacksonUtil.convertPage(page, SupplierMaterialVO.class);
        if (CollectionUtils.isEmpty(voPage.getRecords())) {
            return voPage;
        }
        List<Integer> materialIds = voPage.getRecords().stream().map(SupplierMaterialVO::getMaterialId).collect(Collectors.toList());
        List<MaterialEntity> materialEntities = materialService.listByIds(materialIds);
        List<MaterialFieldVO> materialFieldVOS = JacksonUtil.convertArray(materialEntities, MaterialFieldVO.class);
        Map<Integer, MaterialFieldVO> materialFieldVOMap = materialFieldVOS.stream().collect(Collectors.toMap(MaterialFieldVO::getId, o -> o));
        for (SupplierMaterialVO record : voPage.getRecords()) {
            record.setMaterialFields(materialFieldVOMap.getOrDefault(record.getMaterialId(), new MaterialFieldVO()));
        }
        return voPage;
    }
}
