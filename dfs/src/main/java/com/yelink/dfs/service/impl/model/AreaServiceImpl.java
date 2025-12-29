package com.yelink.dfs.service.impl.model;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.google.common.collect.Maps;
import com.yelink.dfs.common.UserAuthenService;
import com.yelink.dfs.constant.RedisKeyPrefix;
import com.yelink.dfs.constant.product.MaterialMatchingEnum;
import com.yelink.dfs.entity.capacity.dto.ProductionBasicUnitTypeDTO;
import com.yelink.dfs.entity.model.AreaEntity;
import com.yelink.dfs.entity.model.GridEntity;
import com.yelink.dfs.entity.model.dto.ExcelAreaDTO;
import com.yelink.dfs.entity.model.dto.WorkCenterSelectDTO;
import com.yelink.dfs.entity.model.vo.ExcelLogVO;
import com.yelink.dfs.entity.user.MyAuthenticationUserDetail;
import com.yelink.dfs.entity.user.SysUserEntity;
import com.yelink.dfs.mapper.model.AreaMapper;
import com.yelink.dfs.mapper.model.GridMapper;
import com.yelink.dfs.open.v1.model.dto.AreaSelectDTO;
import com.yelink.dfs.provider.constant.KafkaMessageTypeEnum;
import com.yelink.dfs.service.model.AreaService;
import com.yelink.dfs.service.model.ModelService;
import com.yelink.dfs.service.model.WorkCenterService;
import com.yelink.dfs.service.user.SysUserService;
import com.yelink.dfs.utils.SpringUtil;
import com.yelink.dfscommon.constant.Constants;
import com.yelink.dfscommon.constant.NetworkStatusEnum;
import com.yelink.dfscommon.constant.RespCodeEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.constant.model.WorkCenterTypeEnum;
import com.yelink.dfscommon.entity.dfs.WorkCenterEntity;
import com.yelink.dfscommon.provider.MessagePushToKafkaService;
import com.yelink.dfscommon.utils.ColumnUtil;
import com.yelink.dfscommon.utils.DateUtil;
import com.yelink.dfscommon.utils.EasyExcelUtil;
import com.yelink.dfscommon.utils.JacksonUtil;
import com.yelink.dfscommon.utils.ValidateUtil;
import com.yelink.dfscommon.utils.WrapperUtil;
import lombok.AllArgsConstructor;
import org.apache.commons.compress.utils.IOUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.annotation.Resource;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Service
 *
 * @author zengzhengfu
 * @Date 2020-12-03 11:01
 */
@Service
public class AreaServiceImpl extends ServiceImpl<AreaMapper, AreaEntity> implements AreaService {
    @Resource
    private GridMapper gridMapper;
    @Resource
    private SysUserService sysUserService;
    @Resource
    private RedisTemplate redisTemplate;
    @Resource
    private MessagePushToKafkaService messagePushToKafkaService;
    @Resource
    private UserAuthenService userAuthenService;

    /**
     * 分页和模糊查询
     *
     * @return
     * @Author yejiarun
     * @Date 2020/12/10 15:13
     * @Param [code, name, current, size]
     */
    @Override
    public Page<AreaEntity> list(AreaSelectDTO selectDTO) {

        QueryWrapper<AreaEntity> wrapper = new QueryWrapper<>();
        LambdaQueryWrapper<AreaEntity> lambda = wrapper.lambda();
        WrapperUtil.eq(lambda, AreaEntity::getAid, selectDTO.getAid());
        WrapperUtil.like(lambda, AreaEntity::getAcode, selectDTO.getCode());
        WrapperUtil.like(lambda, AreaEntity::getAname, selectDTO.getName());
        if (!CollectionUtils.isEmpty(selectDTO.getWorkCenterIds())) {
            WorkCenterService workCenterService = SpringUtil.getBean(WorkCenterService.class);
            List<Integer> aids = workCenterService.listByIds(selectDTO.getWorkCenterIds())
                    .stream().map(WorkCenterEntity::getAid).collect(Collectors.toList());
            lambda.in(AreaEntity::getAid, aids);
        }
        List<ProductionBasicUnitTypeDTO> productionBasicUnitTypeDTOS = selectDTO.getProductionBasicUnitTypeDTOS();
        if (!CollectionUtils.isEmpty(productionBasicUnitTypeDTOS)) {
            WorkCenterService workCenterService = SpringUtil.getBean(WorkCenterService.class);
            Page<WorkCenterEntity> page = workCenterService.list(WorkCenterSelectDTO.builder().productionBasicUnitTypeDTOS(productionBasicUnitTypeDTOS).build());
            List<Integer> aids = page.getRecords().stream().map(WorkCenterEntity::getAid).collect(Collectors.toList());
            lambda.in(AreaEntity::getAid, aids);
        }
        //默认按名称排序
        ModelService modelService = SpringUtil.getBean(ModelService.class);
        modelService.sortByName(lambda, ColumnUtil.getField(AreaEntity::getAname));

        Page<AreaEntity> page = page(selectDTO.buildPage(), wrapper);

        //查询出负责人信息
        List<AreaEntity> records = page.getRecords();
        List<String> usernameList = new ArrayList<>();
        records.forEach(entity -> {
            usernameList.add(entity.getMagName());
            entity.setMaterialCheckTypeName(MaterialMatchingEnum.getNameByType(entity.getMaterialCheckType()));
        });
        setUserInfo(usernameList, records);
        return page;
    }

    private void setUserInfo(List<String> usernameList, List<AreaEntity> records) {
        if (!CollectionUtils.isEmpty(usernameList)) {
            String[] usernames = usernameList.toArray(new String[0]);
            List<SysUserEntity> sysUserEntities = sysUserService.selectByUsernames(usernames);
            Map<String, SysUserEntity> userCollect = sysUserEntities.stream().collect(Collectors.toMap(SysUserEntity::getUsername, entity -> entity));
            for (AreaEntity entity : records) {
                SysUserEntity userEntity = userCollect.get(entity.getMagName());
                if (null != userEntity) {
                    entity.setMagName(userEntity.getUsername());
                    entity.setMagPhone(userEntity.getMobile());
                    entity.setMagNickname(userEntity.getNickname());
                }
            }
        }
    }

    @Override
    public AreaEntity deleteById(Integer id, String username) {
        //判断厂区下是否有车间关联
        QueryWrapper<GridEntity> wrapper = new QueryWrapper<>();
        wrapper.lambda().eq(GridEntity::getAid, id);
        if (gridMapper.selectCount(wrapper) > 0) {
            throw new ResponseException(RespCodeEnum.AREA_GRID_CASCADE);
        }
        AreaEntity result = getById(id);
        if (!removeById(id)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        //推送消息
        messagePushToKafkaService.pushNewMessage(result, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.AREA_DELETE_MESSAGE);
        return result;
    }


    @Override
    public void addEntity(AreaEntity entity) {
        //厂区重复名称判断
        boolean existName = this.lambdaQuery().eq(AreaEntity::getAname, entity.getAname()).exists();
        if (existName) {
            throw new ResponseException(RespCodeEnum.AREA_NAME_REPEAT);
        }
        if (StringUtils.isBlank(entity.getAcode())) {
            entity.setAcode(RandomUtil.randomString(10));
        }
        //厂区重复编号判断
        boolean existCode = this.lambdaQuery().eq(AreaEntity::getAcode, entity.getAcode()).exists();
        if (existCode) {
            throw new ResponseException(RespCodeEnum.AREA_CODE_REPEAT);
        }
        setTime(entity);
        if (!save(entity)) {
            throw new ResponseException(RespCodeEnum.OPERATION_FAILED);
        }
        redisTemplate.delete(redisTemplate.keys(RedisKeyPrefix.INSTANCE_TREE + "*"));
        //推送消息
        messagePushToKafkaService.pushNewMessage(entity, Constants.KAFKA_MAIN_DATA_TOPIC, KafkaMessageTypeEnum.AREA_ADD_MESSAGE);
    }

    @Override
    public AreaEntity detail(Integer id) {
        AreaEntity entity = getById(id);
        entity.setNetworkStatusName(NetworkStatusEnum.getNameByCode(entity.getNetworkStatus()));
        entity.setMaterialCheckTypeName(MaterialMatchingEnum.getNameByType(entity.getMaterialCheckType()));
        //查询负责人信息
        SysUserEntity sysUserEntity = sysUserService.lambdaQuery().eq(SysUserEntity::getUsername, entity.getMagName()).one();
        if(sysUserEntity != null) {
            entity.setMagName(sysUserEntity.getUsername());
            entity.setMagNickname(sysUserEntity.getNickname());
            entity.setMagPhone(sysUserEntity.getMobile());
        }
        return entity;
    }

    @Override
    public AreaEntity getByCode(String instanceCode) {
        LambdaQueryWrapper<AreaEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AreaEntity::getAcode, instanceCode);
        return getOne(wrapper);
    }
    @Override
    public AreaEntity getByName(String name) {
        LambdaQueryWrapper<AreaEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(AreaEntity::getAname, name);
        return getOne(wrapper);
    }

    private void setTime(AreaEntity entity) {
        Date date = DateUtil.formatToDate(new Date(), DateUtil.DATETIME_FORMAT);
        entity.setCreateTime(date);
        entity.setUpdateTime(date);
    }


    @Override
    public Map<Integer, AreaEntity> getMapByIds(Collection<Integer> ids) {
        if(CollectionUtils.isEmpty(ids)){
            return Maps.newHashMap();
        }
        List<AreaEntity> areas = listByIds(ids);
        return areas.stream().collect(Collectors.toMap(AreaEntity::getAid, Function.identity()));

    }

    @Override
    public ExcelLogVO importData(MultipartFile file) {
        InputStream inputStream = null;
        try {
            inputStream = file.getInputStream();
//            List<ExcelAreaDTO> excels = EasyExcelUtil.read(file.getInputStream(), ExcelAreaDTO.class, 0, 1);
            List<ExcelAreaDTO> excels = EasyExcelUtil.dynamicColumnRead(file.getInputStream(), ExcelAreaDTO.class, 0, 1);
            ExcelLogVO vo = ExcelLogVO.init();
            vo.setImportData(excels);
            for (int i=0; i < excels.size(); i++) {
                ExcelAreaDTO dto = excels.get(i);
                try{
                    AreaEntity area = parseDto(dto);
                    addEntity(area);
                    vo.addSuccess();
                    dto.setImportResult("数据校验通过");
                }catch (Exception e) {
                    dto.setImportResult(e.getMessage());
                    vo.appendErr("第" + (i+1) + "个记录异常, msg:" + e.getMessage() + ";\n");
                    vo.addFail();
                }
            }
            return vo;
        } catch (IOException e) {
            throw new ResponseException(String.format("excel导入数据错误: %s", e.getMessage()));
        } finally {
            IOUtils.closeQuietly(inputStream);
        }
    }

    private AreaEntity parseDto(ExcelAreaDTO dto) {
        AreaEntity one = JacksonUtil.convertObject(dto, AreaEntity.class);
        // 用户名
        if(StringUtils.isNotEmpty(dto.getMagNickname())) {
            SysUserEntity user = sysUserService.getOneByNickname(dto.getMagNickname());
            if(user == null) {
                throw new ResponseException("用户名:" + dto.getMagNickname() + "未找到");
            }
            one.setMagName(user.getUsername());
            one.setMagPhone(user.getMobile());
        }else {
            throw new ResponseException("负责人姓名不能为空");
        }
        // network
        if(StringUtils.isNotEmpty(dto.getNetworkStatusName())) {
            Integer networkStatus = NetworkStatusEnum.getCodeByName(dto.getNetworkStatusName());
            if(networkStatus == null) {
                throw new ResponseException("控制校验级别:[" + dto.getNetworkStatusName() + "]有误");
            }
            one.setNetworkStatus(networkStatus);
        }

        // cid
        MyAuthenticationUserDetail userInfo = userAuthenService.getUserInfo();
        if(userInfo != null) {
            one.setCid(userInfo.getCompId());
        }
        // 校验
        ValidateUtil.valid(one, null);
        return one;
    }

}
