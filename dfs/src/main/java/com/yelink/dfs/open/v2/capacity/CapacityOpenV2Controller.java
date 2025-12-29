package com.yelink.dfs.open.v2.capacity;

import com.yelink.dfs.common.BaseController;
import com.yelink.dfs.entity.capacity.dto.CapacityGetDTO;
import com.yelink.dfs.service.capacity.CapacityService;
import com.yelink.dfscommon.pojo.ResponseData;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 产能列表 - 对外开放接口
 *
 * @author liangyurong
 * @date 2022-09-19
 */
@Slf4j
@RestController
@RequestMapping("/v2/open/capacity")
@Tag(name = "配置中心/V2/产能列表接口")
public class CapacityOpenV2Controller extends BaseController {

    @Autowired
    private CapacityService capacityService;

    @Operation(summary = "获取产能", description = """
            获取产能
            产能优先级计算算法如下（生产资源包括主资源和关联资源，如涉及到生产资源的，生产资源里的关联资源比主资源的优先级要高）：
            1. 物料+物料类型+关联资源+生产资源类型+工作中心+厂区
            2. 物料+物料类型+主资源+生产资源类型+工作中心+厂区
            3. 物料+物料类型+关联资源+生产资源类型+工作中心
            4. 物料+物料类型+主资源+生产资源类型+工作中心
            5. 物料+物料类型+关联资源+生产资源类型+厂区
            6. 物料+物料类型+主资源+生产资源类型+厂区
            7. 物料+物料类型+关联资源+工作中心+厂区
            8. 物料+物料类型+主资源+工作中心+厂区
            9. 物料+物料类型+生产资源类型+工作中心+厂区
            10. 物料类型+关联资源+生产资源类型+工作中心+厂区
            11. 物料类型+主资源+生产资源类型+工作中心+厂区
            12. 物料+物料类型+关联资源+生产资源类型
            13. 物料+物料类型+主资源+生产资源类型
            14. 物料+物料类型+关联资源+工作中心
            15. 物料+物料类型+主资源+工作中心
            16. 物料+物料类型+关联资源+厂区
            17. 物料+物料类型+主资源+厂区
            18. 物料+物料类型+生产资源类型+工作中心
            19. 物料+物料类型+生产资源类型+厂区
            20. 物料+物料类型+工作中心+厂区
            21. 物料类型+关联资源+生产资源类型+工作中心
            22. 物料类型+主资源+生产资源类型+工作中心
            23. 物料类型+关联资源+生产资源类型+厂区
            24. 物料类型+主资源+生产资源类型+厂区
            25. 物料类型+关联资源+工作中心+ 厂区
            26. 物料类型+主资源+工作中心+ 厂区
            27. 物料类型+生产资源类型+工作中心+厂区
            28. 关联资源+生产资源类型+工作中心+厂区
            29. 主资源+生产资源类型+工作中
            30. 物料+物料类型+关联资源
            31. 物料+物料类型+主资源
            32. 物料+物料类型+生产资源类型
            33. 物料+物料类型+工作中心
            34. 物料+物料类型+厂区
            35. 物料类型+关联资源+生产资源类型
            36. 物料类型+主资源+生产资源类型
            37. 物料类型+关联资源+工作中心
            38. 物料类型+主资源+工作中心
            39. 物料类型+关联资源+厂区
            40. 物料类型+主资源+厂区
            41. 物料类型+生产资源类型+工作中心\s
            42. 物料类型+生产资源类型+厂区
            43. 物料类型+工作中心+厂区
            44. 关联资源+生产资源类型+工作中心
            45. 主资源+生产资源类型+工作中心
            46. 关联资源+生产资源类型+厂区
            47. 主资源+生产资源类型+厂区
            48. 关联资源+工作中心+厂区
            49. 主资源+工作中心+厂区
            50. 生产资源类型+工作中心+厂区
            51. 物料+物料类型
            52. 物料类型+关联资源
            53. 物料类型+主资源
            54. 物料类型+生产资源类型
            55. 物料类型+工作中心
            56. 物料类型+厂区
            57. 关联资源+生产资源类型
            58. 主资源+生产资源类型
            59. 关联资源+工作中心
            60. 主资源+工作中心
            61. 关联资源+产区
            62. 主资源+厂区
            63. 生产资源类型+工作中心
            64. 生产资源类型+厂区
            65. 工作中心+厂区
            66. 物料类型
            67. 关联资源
            68. 主资源
            69. 生产资源类型
            70. 工作中心
            71. 厂区""")
    @PostMapping("/get")
    public ResponseData getCapacityByMaterialCode(@RequestBody CapacityGetDTO capacityGetDTO) {
        return ResponseData.success(capacityService.getCapacity(capacityGetDTO));
    }

}
