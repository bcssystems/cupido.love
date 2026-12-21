package com.corazonmio.cantame.infrastructure.http;

import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import com.corazonmio.cantame.shared.pagination.Paginated;
import com.corazonmio.cantame.shared.response.ApiError;
import com.corazonmio.cantame.shared.response.ApiResponse;

@RestControllerAdvice(basePackages = "com.corazonmio.cantame")
public class ResponseWrapperAdvice implements ResponseBodyAdvice<Object> {

    @Override
    public boolean supports(MethodParameter returnType,
            Class<? extends HttpMessageConverter<?>> converterType) {
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType,
            MediaType selectedContentType,
            Class<? extends HttpMessageConverter<?>> selectedConverterType,
            ServerHttpRequest request, ServerHttpResponse response) {

        if (body instanceof ApiResponse<?> || body instanceof ApiError) {
            return body;
        }
        if (body instanceof Paginated<?> paginated) {
            return ApiResponse.of(paginated.data(), paginated.pagination());
        }
        return ApiResponse.of(body);
    }
}
