package io.quarkiverse.jooq.pro.deployment;

import java.util.List;

import org.jboss.logging.Logger;
import org.jooq.tools.LoggerListener;

import io.quarkiverse.jooq.deployment.JooqProcessor;
import io.quarkiverse.jooq.pro.runtime.AbstractDslContextProducer;
import io.quarkiverse.jooq.runtime.JooqConfig;
import io.quarkus.agroal.spi.JdbcDataSourceBuildItem;
import io.quarkus.arc.deployment.GeneratedBeanBuildItem;
import io.quarkus.arc.deployment.UnremovableBeanBuildItem;
import io.quarkus.datasource.runtime.DataSourcesBuildTimeConfig;
import io.quarkus.deployment.annotations.BuildProducer;
import io.quarkus.deployment.annotations.BuildStep;
import io.quarkus.deployment.builditem.nativeimage.ReflectiveClassBuildItem;

class JooqProProcessor extends JooqProcessor {

    private static final Logger log = Logger.getLogger(JooqProProcessor.class);

    @SuppressWarnings("unchecked")
    @BuildStep
    @Override
    protected void build(BuildProducer<ReflectiveClassBuildItem> reflectiveClass,
            BuildProducer<UnremovableBeanBuildItem> unremovableBeans,
            JooqConfig jooqConfig,
            BuildProducer<GeneratedBeanBuildItem> generatedBean,
            DataSourcesBuildTimeConfig dataSourceConfig,
            List<JdbcDataSourceBuildItem> jdbcDataSourcesBuildItem) {
        if (isUnconfigured(jooqConfig)) {
            return;
        }

        reflectiveClass.produce(ReflectiveClassBuildItem.builder(AbstractDslContextProducer.class).methods().build());
        reflectiveClass.produce(ReflectiveClassBuildItem.builder(LoggerListener.class).fields().build());

        if (!isPresentDialect(jooqConfig.defaultConfig())) {
            log.warn("No default sql-dialect been defined");
        }

        createDslContextProducerBean(generatedBean, unremovableBeans, jooqConfig, dataSourceConfig, jdbcDataSourcesBuildItem,
                AbstractDslContextProducer.class);
    }
}
