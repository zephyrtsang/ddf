package com.yelink.dfscommon.api.dfs;

import com.yelink.dfscommon.entity.dfs.DictEntity;
import com.yelink.dfscommon.pojo.ResponseData;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;


/**
 * @author xiong
 * @description: 调用dfs对内dict接口
 * @time 2021/7/9 11:35
 */
@FeignClient(value = "dfs", path = "/api")
public interface DictInterface {

    /**
     * 获取记录时间
     *
     * @param date
     * @return
     */
    @RequestMapping("/inner/dict/record/date")
    ResponseData getRecordDate(@RequestParam(value = "date") Long date);

    /**
     * 通过记录日期获取当天的开始时间
     *
     * @param time
     * @return
     */
    @RequestMapping("/inner/dict/begin/report")
    ResponseData getBeginTimeByReportDate(@RequestParam("time") Long time);

    /**
     * 根据配置文件获取开始计算产量时间
     *
     * @param time
     * @return
     */
    @RequestMapping("/inner/dict/out_put/begin/report")
    ResponseData getDayOutputBeginTime(@RequestParam("time") Long time);

    /**
     * 获取详情
     *
     * @param
     * @return
     */
    @RequestMapping("/inner/dict/detail")
    ResponseData getDetail(@RequestParam("id") Integer id);

    /**
     * 根据类型和code 获取name
     *
     * @param code 字典编码
     * @param type 类型
     * @return
     */
    @RequestMapping("/inner/dict/detail/code")
    ResponseData getNameByCodeAndType(@RequestParam("code") String code, @RequestParam("type") String type);

    /**
     * 根据类型和code 获取name
     *
     * @param code 字典编码
     * @param type 类型
     * @return
     */
    @RequestMapping("/inner/one/condition")
    ResponseData getOneByCondition(@RequestParam("code") String code, @RequestParam("type") String type, @RequestParam("name") String name);

    /**
     * 获取详情
     *
     * @param dictIds
     * @return
     */
    @RequestMapping("/inner/list/detail")
    ResponseData listByIds(@RequestParam("dictIds") String dictIds);

    /**
     * 新增
     *
     * @param dictEntity
     * @return
     */
    @RequestMapping("/inner/dict/save")
    ResponseData save(@RequestBody DictEntity dictEntity);

    /**
     * 更新
     *
     * @param dictEntity
     * @return
     */
    @RequestMapping("/inner/dict/update")
    ResponseData update(@RequestBody DictEntity dictEntity);

    /**
     * 通过ID删除
     *
     * @param id
     */
    @RequestMapping("/inner/dict/delete")
    ResponseData removeById(@RequestParam("id") Integer id);

    /**
     * 通过类型获取
     *
     * @param type
     * @return
     */
    @RequestMapping("/inner/dict/detail/type")
    ResponseData getByType(@RequestParam("type") String type);

    /**
     * 通过类型获取
     *
     * @param type
     * @return
     */
    @RequestMapping("/inner/dict/list/type")
    ResponseData listByType(@RequestParam("type") String type);


}
