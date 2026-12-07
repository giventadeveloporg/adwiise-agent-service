package com.adwiiseagent.config;

import com.adwiiseagent.service.S3Service;
import com.adwiiseagent.service.storage.StagedUploadMultipartResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.multipart.MultipartResolver;
import org.springframework.web.servlet.DispatcherServlet;

/**
 * Replaces Spring Boot's default multipart resolver so every upload endpoint accepts files that
 * were uploaded straight to S3 (see {@link StagedUploadMultipartResolver}).
 */
@Configuration
public class StagedUploadConfiguration {

    @Bean(name = DispatcherServlet.MULTIPART_RESOLVER_BEAN_NAME)
    public MultipartResolver multipartResolver(S3Service s3Service) {
        return new StagedUploadMultipartResolver(s3Service);
    }
}
