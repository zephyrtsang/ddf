package com.yelink.dfs.controller.target;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.target.TargetTagEntity;
import com.yelink.dfs.entity.target.dto.TargetTagInsertDTO;
import com.yelink.dfs.entity.target.dto.TargetTagUpdateDTO;
import com.yelink.dfs.service.target.TargetTagService;
import com.yelink.dfscommon.pojo.ResponseData;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author shiqidi
 * 指标标签
 */
@RestController
@RequestMapping("/target/tag")
@AllArgsConstructor
public class TargetTagController extends BaseController {


    private TargetTagService targetTagService;

    /**
     * 新增
     */
    @PostMapping("/add")
    public ResponseData add(@RequestBody @Validated TargetTagInsertDTO dto) {
        targetTagService.add(dto);
        return success();
    }

    @PostMapping("/update")
    public ResponseData update(@RequestBody @Validated TargetTagUpdateDTO dto) {
        targetTagService.update(dto);
        return success();
    }
    @DeleteMapping("/delete")
    public ResponseData delete(@RequestParam Integer id) {
        targetTagService.delete(id);
        return success();
    }

    @PostMapping("/list")
    public ResponseData list() {
        List<TargetTagEntity> list = targetTagService.list();
        return success(list);
    }
}
