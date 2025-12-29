package  com.yelink.dfs.entity.common;

import lombok.Builder;
import lombok.Data;
import lombok.ToString;

import java.util.List;

/**
 *
 * 所有导出功能预览返回的数据格式
 * @author xiong
 * @Date 2021/12/7 11:51
 */

@Data
@ToString
@Builder
public class PreviewTemplateEntity {

    /**
     * 能夠導入的數據
     */
    private List importResult;
    /**
     * 不能導入的數據
     */
    private List wrongResult;
}
