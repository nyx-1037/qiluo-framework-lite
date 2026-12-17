package com.qiluo.web.controller.system;

import java.nio.charset.StandardCharsets;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import com.qiluo.framework.web.exception.GlobalExceptionHandler;
import com.qiluo.system.service.ISysNoticeService;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 通知公告新增校验契约测试（波次 0 characterization）
 *
 * <p>为什么存在：N3 改造前固化 @Validated 标题三校验注解的对外文案契约（ADR-07）——
 * 非法标题在参数解析期即抛 MethodArgumentNotValidException，经 GlobalExceptionHandler
 * 返回 HTTP 200 + body code 500 + msg 为注解 message 逐字。本测试只经 HTTP JSON 断言，
 * service 为 mock 且无需 stubbing（校验失败时请求到不了 service），
 * 因此改造前后同一测试源码零修改复跑皆须全绿，是文案等价性门禁。</p>
 *
 * @author qiluo
 */
public class SysNoticeValidationContractTest
{
    private MockMvc mockMvc;

    @BeforeEach
    public void setUp()
    {
        SysNoticeController controller = new SysNoticeController();
        // 校验在参数解析期失败，请求不会到达 service，故仅注入 mock、不做任何 stubbing
        ReflectionTestUtils.setField(controller, "noticeService", Mockito.mock(ISysNoticeService.class));
        // 复刻生产异常路径：MethodArgumentNotValidException 由全局处理器转为 code 500
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    /**
     * 执行 POST /system/notice 并断言校验失败响应（HTTP 200 + code 500 + 指定 msg）
     */
    private void performInvalidTitleAndAssertMessage(String noticeTitle, String expectedMessage) throws Exception
    {
        String body = "{\"noticeTitle\":\"" + noticeTitle + "\","
                + "\"noticeType\":\"1\",\"noticeContent\":\"正文内容\",\"status\":\"0\"}";
        mockMvc.perform(post("/system/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value(expectedMessage));
    }

    /**
     * 标题含 script 标签 → @Xss 拦截，msg 逐字为脚本字符提示
     */
    @Test
    public void add_标题含script标签_msg为脚本字符校验文案()
            throws Exception
    {
        performInvalidTitleAndAssertMessage("<script>alert(1)</script>", "公告标题不能包含脚本字符");
    }

    /**
     * 标题为空字符串 → @NotBlank 拦截（@Xss 对空白放行，注解互不干扰），msg 逐字为非空提示
     */
    @Test
    public void add_标题为空字符串_msg为非空校验文案()
            throws Exception
    {
        performInvalidTitleAndAssertMessage("", "公告标题不能为空");
    }

    /**
     * 标题 51 字超上限 → @Size 拦截，msg 逐字为 50 字上限提示
     */
    @Test
    public void add_标题超50字上限_msg为长度校验文案()
            throws Exception
    {
        performInvalidTitleAndAssertMessage("标".repeat(51), "公告标题不能超过50个字符");
    }
}
