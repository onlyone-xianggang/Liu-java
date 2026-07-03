package cn.iocoder.yudao.module.takeout.framework.order.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(TakeoutOrderProperties.class)
public class TakeoutOrderConfiguration {
}
