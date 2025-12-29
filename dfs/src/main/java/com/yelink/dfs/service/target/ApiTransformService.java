package com.yelink.dfs.service.target;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.yelink.dfs.entity.common.ApiTransFormAddDTO;
import com.yelink.dfs.entity.common.ApiTransFormSelectDTO;
import com.yelink.dfs.entity.common.ApiTransFormUpdateDTO;
import com.yelink.dfs.entity.common.ApiTransFormVO;
import com.yelink.dfs.entity.common.ApiTransformColumnVO;
import com.yelink.dfs.entity.common.ApiTransformTriggerDTO;
import com.yelink.dfscommon.entity.dfs.ApiTransformEntity;
import org.openjdk.nashorn.api.scripting.ScriptObjectMirror;

import java.util.List;
import java.util.Map;


/**
 * @author shiqidi
 */
public interface ApiTransformService extends IService<ApiTransformEntity> {

    /**
     * 新增
     * @param dto 入参
     */
    void add(ApiTransFormAddDTO dto);

    /**
     * 更新
     * @param dto 入参
     */
    void update(ApiTransFormUpdateDTO dto);

    /**
     * 获取实例
     * @param name 唯一名称
     * @return  出参
     */
    ApiTransformEntity getByName(String name);
    ApiTransformEntity getByCode(String code);

    /**
     * 获取明细
     * @param id id
     * @return  出参
     */
    ApiTransFormVO detail(Integer id);

    /**
     * 获取明细
     * @return  出参
     */
    ApiTransFormVO detail(String code);

    /**
     * 分页查
     * @param dto 入参
     * @return 分页结果
     */
    Page<ApiTransFormVO> getPage(ApiTransFormSelectDTO dto);

    /**
     * 查启用的列表
     * @param dto 入参
     * @return 列表
     */
    List<ApiTransFormVO> getList(ApiTransFormSelectDTO dto);


    /**
     * js对象转java对象
     * @param scriptObj js结果
     * @return java 对象
     */
    static Object jsToJava(Object scriptObj) {
        if (scriptObj instanceof ScriptObjectMirror) {
            ScriptObjectMirror scriptObjectMirror = (ScriptObjectMirror) scriptObj;
            if (scriptObjectMirror.isArray()) {
                List<Object> list = Lists.newArrayList();
                for (Map.Entry<String, Object> entry : scriptObjectMirror.entrySet()) {
                    list.add(jsToJava(entry.getValue()));
                }
                return list;
            } else {
                Map<String, Object> map = Maps.newHashMap();
                for (Map.Entry<String, Object> entry : scriptObjectMirror.entrySet()) {
                    map.put(entry.getKey(), jsToJava(entry.getValue()));
                }
                return map;
            }
        } else {
            return scriptObj;
        }
    }

    Object trigger(Integer id);

    Object trigger(ApiTransformTriggerDTO dto);

    /**
     *  1. 若api返回的是数组对象，则列出对象的每个字段；
     *  2. 否则报错
     * @param id api的id
     * @return  结果列表的字段
     */
    List<ApiTransformColumnVO> showColumn(Integer id);
}
