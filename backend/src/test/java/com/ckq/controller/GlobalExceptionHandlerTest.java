package com.ckq.controller;

import com.ckq.common.ErrorResponse;
import com.ckq.common.exception.AuthenticationException;
import com.ckq.common.exception.AuthorizationException;
import com.ckq.common.exception.ResourceNotFoundException;
import com.ckq.common.exception.ValidationFailedException;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * GlobalExceptionHandler 单元测试
 * 覆盖 404/400/401/403/500 错误响应映射
 */
@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
public class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    // 测试场景：资源不存在返回 404
    @Test
    void shouldReturn404_whenResourceNotFound() {
        ResponseEntity<ErrorResponse> resp = handler.handleNotFound(
                new ResourceNotFoundException("领域不存在"));

        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
        assertEquals("404", resp.getBody().getCode());
        assertEquals("领域不存在", resp.getBody().getMessage());
    }

    // 测试场景：字段校验失败返回 400 与缺失字段明细
    @Test
    void shouldReturn400WithDetails_whenValidationFailed() {
        List<String> missing = java.util.List.of("知识点标题");
        ValidationFailedException ex = new ValidationFailedException("字段完整性校验失败", missing);

        ResponseEntity<ErrorResponse> resp = handler.handleValidation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("400", resp.getBody().getCode());
        assertEquals(missing, resp.getBody().getDetails());
    }

    // 测试场景：@Valid 参数校验异常返回 400 与字段错误
    @Test
    void shouldReturn400WithFieldErrors_whenMethodArgumentNotValid() {
        MethodArgumentNotValidException ex = mock(MethodArgumentNotValidException.class);
        BindingResult bindingResult = mock(BindingResult.class);
        FieldError fieldError = new FieldError("object", "title", "不能为空");
        when(ex.getBindingResult()).thenReturn(bindingResult);
        when(bindingResult.getFieldErrors()).thenReturn(Collections.singletonList(fieldError));

        ResponseEntity<ErrorResponse> resp = handler.handleMethodArgumentNotValid(ex);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("400", resp.getBody().getCode());
        List<?> details = (List<?>) resp.getBody().getDetails();
        assertEquals(1, details.size());
        String detail = (String) details.get(0);
        assertEquals("title: 不能为空", detail);
    }

    // 测试场景：@Validated 路径参数校验异常返回 400
    @Test
    void shouldReturn400WithViolations_whenConstraintViolation() {
        ConstraintViolationException ex = mock(ConstraintViolationException.class);
        ConstraintViolation<?> violation = mock(ConstraintViolation.class);
        Path path = mock(Path.class);
        when(violation.getPropertyPath()).thenReturn(path);
        when(violation.getMessage()).thenReturn("不能为空");
        when(ex.getConstraintViolations()).thenReturn(Collections.singleton(violation));

        ResponseEntity<ErrorResponse> resp = handler.handleConstraintViolation(ex);

        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("400", resp.getBody().getCode());
        List<?> details = (List<?>) resp.getBody().getDetails();
        assertEquals(1, details.size());
        assertTrue(details.get(0).toString().contains("不能为空"));
    }

    // 测试场景：未认证返回 401
    @Test
    void shouldReturn401_whenAuthenticationException() {
        ResponseEntity<ErrorResponse> resp = handler.handleAuth(
                new AuthenticationException("账号或密码错误"));

        assertEquals(HttpStatus.UNAUTHORIZED, resp.getStatusCode());
        assertEquals("401", resp.getBody().getCode());
        assertEquals("账号或密码错误", resp.getBody().getMessage());
    }

    // 测试场景：越权返回 403
    @Test
    void shouldReturn403_whenAuthorizationException() {
        ResponseEntity<ErrorResponse> resp = handler.handleAuthorization(
                new AuthorizationException("权限不足"));

        assertEquals(HttpStatus.FORBIDDEN, resp.getStatusCode());
        assertEquals("403", resp.getBody().getCode());
        assertEquals("权限不足", resp.getBody().getMessage());
    }

    // 测试场景：其他异常返回 500
    @Test
    void shouldReturn500_whenGenericException() {
        ResponseEntity<ErrorResponse> resp = handler.handleGeneric(
                new RuntimeException("数据库连接失败"));

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, resp.getStatusCode());
        assertEquals("500", resp.getBody().getCode());
        assertNotNull(resp.getBody().getMessage());
    }

}