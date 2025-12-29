package com.yelink.dfs.migration;

import com.yelink.dfs.constant.target.JingzhiVectorEnum;
import lombok.extern.slf4j.Slf4j;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;


/**
 * @author idea
 */
@Slf4j
public class V3_25_2_100__JavaMigration extends BaseJavaMigration {


    @Override
    public void migrate(Context context) {
        for (JingzhiVectorEnum vector : JingzhiVectorEnum.values()) {
            vector.use();
        }
    }

}

