package com.yelink.dfs.config;

/**
 * 该类解决flyway迁移时，bean未加载的问题
 * 文章来自
 * https://stackoverflow.com/questions/58498265/using-jdbctemplate-in-flyways-java-migration-files-causes-dependency-cycle
 */
/*
@Configuration
@ComponentScan
@ConditionalOnProperty(prefix = "spring.flyway", name = "enabled", matchIfMissing = true)
public class FlywayConfig extends FlywayAutoConfiguration.FlywayConfiguration {

    */
/*@Override
    public Flyway flyway(FlywayProperties properties, DataSourceProperties dataSourceProperties,
                         @Qualifier("webApplicationContext") ResourceLoader resourceLoader, ObjectProvider<DataSource> dataSource,
                         ObjectProvider<DataSource> flywayDataSource,
                         ObjectProvider<FlywayConfigurationCustomizer> fluentConfigurationCustomizers,
                         ObjectProvider<JavaMigration> javaMigrations,
                         ObjectProvider<Callback> callbacks) {
        return super.flyway(properties, dataSourceProperties, resourceLoader, dataSource, flywayDataSource, fluentConfigurationCustomizers,
                javaMigrations, callbacks);
    }*//*


    @Primary
    @Bean(name = "flywayInitializer")
    @DependsOn({"springUtil"})
    @ConditionalOnProperty(prefix = "spring.flyway", name = "enabled", matchIfMissing = true)
    public FlywayMigrationInitializer flywayInitializer(Flyway flyway,
                                                        ObjectProvider<FlywayMigrationStrategy> migrationStrategy) {
        return super.flywayInitializer(flyway, migrationStrategy);
    }
}*/
