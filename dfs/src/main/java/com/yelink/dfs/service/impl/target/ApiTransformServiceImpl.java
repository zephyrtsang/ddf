package com.yelink.dfs.service.impl.target;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.core.type.TypeReference;
import com.yelink.dfs.entity.common.ApiTransFormAddDTO;
import com.yelink.dfs.entity.common.ApiTransFormSelectDTO;
import com.yelink.dfs.entity.common.ApiTransFormUpdateDTO;
import com.yelink.dfs.entity.common.ApiTransFormVO;
import com.yelink.dfs.entity.common.ApiTransformColumnVO;
import com.yelink.dfs.entity.common.ApiTransformInvoker;
import com.yelink.dfs.entity.common.ApiTransformTriggerDTO;
import com.yelink.dfscommon.entity.dfs.ApiTransformEntity;
import com.yelink.dfs.mapper.target.TargetModelApiMapper;
import com.yelink.dfs.service.target.ApiTransformService;
import com.yelink.dfscommon.constant.ApiTransFormStateEnum;
import com.yelink.dfscommon.constant.ResponseException;
import com.yelink.dfscommon.utils.JacksonUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * @author shiqidi
 */
@Service
@Slf4j
public class ApiTransformServiceImpl extends ServiceImpl<TargetModelApiMapper, ApiTransformEntity> implements ApiTransformService {

    @Override
    public ApiTransformEntity getByName(String name) {
        return lambdaQuery().eq(ApiTransformEntity::getName, name).one();
    }
    @Override
    public ApiTransformEntity getByCode(String code) {
        return lambdaQuery().eq(ApiTransformEntity::getCode, code).one();
    }

    @Override
    public ApiTransFormVO detail(Integer id) {
        return JacksonUtil.convertObject(getById(id), ApiTransFormVO.class);
    }

    @Override
    public ApiTransFormVO detail(String code) {
        ApiTransformEntity one = this.lambdaQuery().eq(ApiTransformEntity::getCode, code).one();
        return JacksonUtil.convertObject(one, ApiTransFormVO.class);
    }

    @Override
    public Page<ApiTransFormVO> getPage(ApiTransFormSelectDTO dto) {
        Page<ApiTransformEntity> result = this.page(
                dto.buildPage(),
                buildWrapper(dto)
        );
        return JacksonUtil.convertPage(result, ApiTransFormVO.class);
    }

    private LambdaQueryWrapper<ApiTransformEntity> buildWrapper(ApiTransFormSelectDTO dto) {
        return Wrappers.lambdaQuery(ApiTransformEntity.class)
                .like(StringUtils.isNotEmpty(dto.getName()), ApiTransformEntity::getName, dto.getName())
                .like(StringUtils.isNotEmpty(dto.getCode()), ApiTransformEntity::getName, dto.getCode())
                .eq(dto.getState() != null, ApiTransformEntity::getState, dto.getState())
                .eq(dto.getRequestMethod() != null, ApiTransformEntity::getRequestMethod, dto.getRequestMethod());
    }

    @Override
    public List<ApiTransFormVO> getList(ApiTransFormSelectDTO dto) {
        dto.setState(ApiTransFormStateEnum.ENABLE);
        List<ApiTransformEntity> result = this.list(buildWrapper(dto));
        return JacksonUtil.convertArray(result, ApiTransFormVO.class);
    }

    @Override
    public void add(ApiTransFormAddDTO dto) {
        ApiTransformEntity byName = getByName(dto.getName());
        if(byName != null) {
            throw new ResponseException("api transform name already exist");
        }
        ApiTransformEntity byCode = getByName(dto.getCode());
        if(byCode != null) {
            throw new ResponseException("api transform code already exist");
        }
        ApiTransformEntity saver = JacksonUtil.convertObject(dto, ApiTransformEntity.class);
        saver.setState(ApiTransFormStateEnum.ENABLE);
        this.save(saver);
    }

    @Override
    public void update(ApiTransFormUpdateDTO dto) {
        dto.setCode(null);
        ApiTransformEntity old = getById(dto.getId());
        if(old == null) {
            throw new ResponseException("api transform not exist");
        }
        // 改名字需要判断唯一
        if(!Objects.equals(dto.getName(), old.getName())) {
            if(getByName(dto.getName()) != null) {
                throw new ResponseException("api transform name already exist");
            }
        }
        this.updateById(JacksonUtil.convertObject(dto, ApiTransformEntity.class));
    }

    @Override
    public Object trigger(Integer id) {
        return trigger(ApiTransformTriggerDTO.builder().id(id).build());
    }
    @Override
    public Object trigger(ApiTransformTriggerDTO dto) {
        ApiTransformEntity api = this.getById(dto.getId());
        if(api == null) {
            throw new ResponseException("api transform not exist:" + dto.getId());
        }
        ApiTransformInvoker invoker = JacksonUtil.convertObject(api, ApiTransformInvoker.class);
        invoker.setExtraReqHeader(dto.getExtraReqHeader());
        invoker.setReplaceReqParam(dto.getReplaceReqParam());
        invoker.setReplaceReqBody(dto.getReplaceReqBody());

        return invoker.invoke();
    }



    @Override
    public List<ApiTransformColumnVO> showColumn(Integer id) {
        Object trigger = trigger(id);
        // 强转成数组对象
        List<Map<String, Object>> listMap;
        try {
            listMap = JacksonUtil.convertObject(trigger, new TypeReference<List<Map<String, Object>>>() {
            });
        }catch (Exception e) {
            throw new ResponseException("api调用转换后非数组对象，请修改后再试");
        }
        return listMap.stream()
                // 提取对象的属性值
                .map(Map::keySet)
                // 多个合并去重
                .flatMap(Collection::stream).distinct()
                .map(e -> ApiTransformColumnVO.builder().originColumn(e).build())
                .collect(Collectors.toList());
    }
}
