package com.yelink.dfs.service.impl.code;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yelink.dfs.entity.code.ProductFlowCodeEntity;
import com.yelink.dfs.mapper.code.IdentityCardCodeMapper;
import com.yelink.dfs.open.v1.locationMachine.dto.IdentityCardCodeOpenSelectDTO;
import com.yelink.dfs.service.code.IdentityCardCodeService;
import com.yelink.dfs.service.code.ProductFlowCodeService;
import com.yelink.dfs.service.code.ScannerService;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.dfs.code.ProductFlowCodeRecordStateEnum;
import com.yelink.dfscommon.dto.dfs.IdentityCardCodeDTO;
import com.yelink.dfscommon.entity.dfs.ProductFlowCodeResultEntity;
import com.yelink.dfscommon.entity.dfs.productFlowCode.AddFlowCodeDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.GeneralSubmitDTO;
import com.yelink.dfscommon.entity.dfs.productFlowCode.IdentityCardCodeEntity;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;

/**
 * Service
 *
 * @author huangxiaocheng
 * @Date 2022-04-12 09:31
 */
@Slf4j
@AllArgsConstructor
@Service
public class IdentityCardCodeServiceImpl extends ServiceImpl<IdentityCardCodeMapper, IdentityCardCodeEntity> implements IdentityCardCodeService {

    private ProductFlowCodeService productFlowCodeService;
    private ScannerService scannerService;

    @Override
    public String getCode(String identityCard) {
        IdentityCardCodeEntity entity = this.getByIdentityCard(identityCard);
        if (entity == null) {
            return null;
        }
        return entity.getCode();
    }

    private IdentityCardCodeEntity getByIdentityCard(String identityCard) {
        return this.lambdaQuery().eq(IdentityCardCodeEntity::getIdentityCard, identityCard).one();
    }

    @Override
    public void scannerCheckCode(IdentityCardCodeDTO dto) {
        String code = dto.getCode();
        ProductFlowCodeEntity flowCodeEntity = productFlowCodeService.getByProductFlowCode(dto.getCode());
        if (flowCodeEntity == null) {
            throw new ResponseException("流水码" + code + "无法解析");
        }
        IdentityCardCodeEntity entity = this.lambdaQuery().eq(IdentityCardCodeEntity::getCode, code).one();
        if (entity != null) {
            throw new ResponseException("该条码已绑定身份牌，身份牌为：" + entity.getIdentityCard());
        }
        // 扫码检查
        scannerService.checkAddCodeRecord(getAddFlowCodeDTO(dto));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void bind(IdentityCardCodeDTO dto) {
        String code = dto.getCode();
        Date date = new Date();
        IdentityCardCodeEntity entity = this.getByIdentityCard(dto.getIdentityCard());
        if (entity == null) {
            entity = IdentityCardCodeEntity.builder().identityCard(dto.getIdentityCard()).build();
        } else {
            if (StringUtils.isNotBlank(entity.getCode())) {
                throw new ResponseException("身份牌已绑定条码");
            }
        }
        entity.setCode(code);
        entity.setBindTime(date);
        this.saveOrUpdate(entity);
        if (Boolean.TRUE.equals(dto.getIsAddCodeRecord())) {
            // 添加过站记录
            scannerService.addCodeRecordGeneral(getAddFlowCodeDTO(dto));
        }
    }

    private AddFlowCodeDTO getAddFlowCodeDTO(IdentityCardCodeDTO dto) {
        return AddFlowCodeDTO.builder()
                .productFlowCode(dto.getCode())
                .fid(dto.getFid())
                .state(ProductFlowCodeRecordStateEnum.COMPLETE.getCode())
                .craftProcedureId(dto.getCraftProcedureId()).isEndTime(true)
                .workOrderNumber(dto.getWorkOrderNumber())
                .userName(dto.getUsername())
                .build();
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public void unbind(IdentityCardCodeDTO dto) {
        IdentityCardCodeEntity entity;
        if (StringUtils.isNotBlank(dto.getIdentityCard())) {
            entity = this.getByIdentityCard(dto.getIdentityCard());
        } else if (StringUtils.isNotBlank(dto.getCode())) {
            entity = this.lambdaQuery().eq(IdentityCardCodeEntity::getCode, dto.getCode()).one();
        } else {
            throw new ResponseException("身份牌和条码不能都为空");
        }
        if (entity == null) {
            throw new ResponseException("未找到身份牌");
        } else {
            if (StringUtils.isBlank(entity.getCode())) {
                throw new ResponseException("身份牌未绑定条码");
            }
        }
        this.lambdaUpdate().eq(IdentityCardCodeEntity::getId, entity.getId())
                .set(IdentityCardCodeEntity::getCode, null)
                .set(IdentityCardCodeEntity::getBindTime, null)
                .update();
        if (Boolean.TRUE.equals(dto.getIsAddCodeRecord())) {
            // 添加过站记录
            ProductFlowCodeResultEntity resultEntity = scannerService.addCodeRecordGeneral(getAddFlowCodeDTO(dto));
            // 指标提交
            GeneralSubmitDTO generalSubmitDTO = GeneralSubmitDTO.builder().codeRecordId(resultEntity.getCodeRecordId())
                    .userName(dto.getUsername())
                    .productFlowCode(resultEntity.getProductFlowCode())
                    .procedureInspectionConfigEntityList(dto.getProcedureInspectionConfigEntityList()).build();
            scannerService.generalSubmit(generalSubmitDTO);
        }
    }

    @Override
    public Page<IdentityCardCodeEntity> getList(IdentityCardCodeOpenSelectDTO dto) {
        return this.lambdaQuery().like(StringUtils.isNotBlank(dto.getIdentityCard()), IdentityCardCodeEntity::getIdentityCard, dto.getIdentityCard())
                .orderByDesc(IdentityCardCodeEntity::getBindTime)
                .orderByDesc(IdentityCardCodeEntity::getId)
                .page(new Page<>(dto.getCurrent(), dto.getSize()));
    }

    @Override
    public void scannerCheckIdentityCard(String identityCard) {
        IdentityCardCodeEntity entity = this.getByIdentityCard(identityCard);
        if (entity != null && StringUtils.isNotBlank(entity.getCode())) {
            throw new ResponseException("身份牌已绑定条码");
        }
    }

    @Override
    public String getIdentityCard(String code) {
        IdentityCardCodeEntity entity = this.lambdaQuery().eq(IdentityCardCodeEntity::getCode, code).one();
        if (entity == null) {
            return null;
        }
        return entity.getIdentityCard();
    }

}
