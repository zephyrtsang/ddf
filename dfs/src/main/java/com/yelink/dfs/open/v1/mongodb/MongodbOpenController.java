package com.yelink.dfs.open.v1.mongodb;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbAddDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbAddIndexDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbDeleteByConditionsDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbDeleteByIdDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbSelectByIdDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbSelectDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbUpdateByConditionsDTO;
import com.yelink.dfs.open.v1.mongodb.dto.MongodbUpdateByIdDTO;
import com.yelink.dfs.service.mongodb.MongodbService;
import com.yelink.dfscommon.pojo.PageResult;
import com.yelink.dfscommon.pojo.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;


/**
 * @Description: mongodb能力接口
 * @Author: zengzhengfu
 * @Date: 2023/12/18
 */
@Slf4j
@RestController
@RequestMapping("/v1/open/mongodb")
@Tag(name = "配置中心/V1/mongodb接口")
public class MongodbOpenController extends BaseController {

    @Autowired
    private MongodbService mongodbService;

    /**
     * 分页条件查询
     *
     * @param dto
     * @return
     */

    @PostMapping("/find")
    @Operation(summary = "分页条件查询", hidden = true)
    public Result<PageResult<Map>> find(@RequestBody MongodbSelectDTO dto) {
        Page<Map> list = mongodbService.page(dto.getConditions(), dto.getSort(), dto.getCollectionName(), dto.getCurrent(), dto.getSize());
        return Result.success(list);
    }

    /**
     * 条件查询返回一条记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/find/one")
    @Operation(summary = "条件查询返回一条记录", hidden = true)
    public Result<Map> findOne(@RequestBody MongodbSelectDTO dto) {
        Map entity = mongodbService.findOne(dto.getConditions(), dto.getSort(), dto.getCollectionName());
        return Result.success(entity);
    }

    /**
     * 根据id查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/find/id")
    @Operation(summary = "根据id查询", hidden = true)
    public Result<Map> findById(@RequestBody MongodbSelectByIdDTO dto) {
        Map entity = mongodbService.findById(dto.get_id(), dto.getCollectionName());
        return Result.success(entity);
    }

    /**
     * 新增
     *
     * @param dto
     * @return
     */

    @PostMapping("/insert")
    @Operation(summary = "新增", hidden = true)
    public Result add(@RequestBody MongodbAddDTO dto) {
        Object add = mongodbService.add(dto.getObject(), dto.getCollectionName());
        return Result.success(add);
    }

    /**
     * 根据id覆盖更新
     *
     * @param dto
     * @return
     */
    @PutMapping("/update/all/id")
    @Operation(summary = "根据id覆盖更新", hidden = true)
    public Result updateAllById(@RequestBody MongodbUpdateByIdDTO dto) {
        mongodbService.updateAllById(dto.getObject(), dto.getCollectionName());
        return Result.success();
    }

    /**
     * 根据条件覆盖更新
     *
     * @param dto
     * @return
     */
    @PutMapping("/update/all/conditions")
    @Operation(summary = "根据条件覆盖更新", hidden = true)
    public Result updateAllByConditions(@RequestBody MongodbUpdateByConditionsDTO dto) {
        mongodbService.updateAllByConditions(dto.getObject(), dto.getCollectionName(), dto.getConditions());
        return Result.success();
    }

    /**
     * 根据id部分更新
     *
     * @param dto
     * @return
     */
    @PutMapping("/update/sectional/id")
    @Operation(summary = "根据id部分更新", hidden = true)
    public Result updateSectionalById(@RequestBody MongodbUpdateByIdDTO dto) {
        mongodbService.updateSectionalById(dto.getObject(), dto.getCollectionName());
        return Result.success();
    }

    /**
     * 根据条件部分更新
     *
     * @param dto
     * @return
     */
    @PutMapping("/update/sectional/conditions")
    @Operation(summary = "根据条件部分更新", hidden = true)
    public Result updateSectionalByConditions(@RequestBody MongodbUpdateByConditionsDTO dto) {
        mongodbService.updateSectionalByConditions(dto.getObject(), dto.getCollectionName(), dto.getConditions());
        return Result.success();
    }

    /**
     * 通过Id删除
     *
     * @param dto
     * @return
     */
    @DeleteMapping("/delete/id")
    @Operation(summary = "通过Id删除", hidden = true)
    public Result deleteById(@RequestBody MongodbDeleteByIdDTO dto) {
        mongodbService.deleteById(dto.get_id(), dto.getCollectionName());
        return Result.success();
    }

    /**
     * 根据条件删除
     *
     * @return
     */
    @DeleteMapping("/delete/conditions")
    @Operation(summary = "根据条件删除", hidden = true)
    public Result deleteByConditions(@RequestBody MongodbDeleteByConditionsDTO dto) {
        mongodbService.deleteByConditions(dto.getCollectionName(), dto.getConditions());
        return Result.success();
    }


    /**
     * 添加索引
     *
     * @return
     */
    @PostMapping("/add/index")
    @Operation(summary = "添加索引", hidden = true)
    public Result addIndex(@RequestBody MongodbAddIndexDTO dto) {
        mongodbService.addIndices(dto.getFields(), dto.getCollectionName());
        return Result.success();
    }


}
