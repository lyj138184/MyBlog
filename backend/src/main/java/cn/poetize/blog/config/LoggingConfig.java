package cn.poetize.blog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.CommonsRequestLoggingFilter;

/**
 * Web 请求日志配置，输出请求方法、路径、头信息与体内容，便于排查问题。
 */
@Configuration
public class LoggingConfig {

    @Bean
    public CommonsRequestLoggingFilter commonsRequestLoggingFilter() {
        CommonsRequestLoggingFilter filter = new CommonsRequestLoggingFilter();
        filter.setIncludeClientInfo(true);
        filter.setIncludeQueryString(true);
        filter.setIncludePayload(true);
        filter.setIncludeHeaders(false);
        filter.setMaxPayloadLength(1024 * 8);
        filter.setAfterMessagePrefix("HTTP REQUEST >>> ");
        return filter;
    }
}
