package ust.servicetool.common.security.configuration.feign;

import ust.servicetool.common.security.constant.CustomSecurityHttpHeaders;
import ust.servicetool.common.services.utils.RequestUtils;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;

@Component
public class AuthRequestInterceptor implements RequestInterceptor {

    @Value("${security.api-key}")
    private String apiKey;

    @Override
    public void apply(RequestTemplate requestTemplate) {
        RequestUtils.getAuthorizationHeader()
                .ifPresent(token -> requestTemplate.header(HttpHeaders.AUTHORIZATION, token));
        requestTemplate.header(CustomSecurityHttpHeaders.X_API_KEY, apiKey);
    }
}
