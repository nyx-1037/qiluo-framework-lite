package com.qiluo.web.controller.system;

import java.nio.charset.StandardCharsets;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.qiluo.common.core.domain.entity.SysUser;
import com.qiluo.common.core.domain.model.LoginUser;
import com.qiluo.framework.web.exception.GlobalExceptionHandler;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.service.ISysNoticeService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 通知公告控制器边界补充测试（21 号测试验证节点新增）
 *
 * <p>为什么存在：八类测试（T1-T8）对"数据不存在"（getInfo 目标缺失时 AjaxResult
 * 不放 data 键）、edit（PUT）路径的 @Validated 校验生效性、@Size(max = 50) 上限值
 * 合法边界三处无直接用例——本类按 QA 覆盖准绳补齐。三处行为均属改造前既有形态
 * （getInfo 方法体零字节冻结、edit 与 add 共用同一 Dto 校验、50 字为注解上界），
 * 本测试将其固化为机器断言，防未来漂移。standalone MockMvc + mock service，
 * 无 Spring 上下文、无数据库。</p>
 *
 * @author qiluo
 */
public class SysNoticeControllerBoundaryTest
{
    private MockMvc mockMvc;

    private ISysNoticeService noticeService;

    @BeforeEach
    public void setUp()
    {
        SysNoticeController controller = new SysNoticeController();
        noticeService = Mockito.mock(ISysNoticeService.class);
        ReflectionTestUtils.setField(controller, "noticeService", noticeService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // 手工种入安全上下文：合法新增路径的 createBy 种入依赖 getUsername()
        SysUser sysUser = new SysUser();
        sysUser.setUserName("admin");
        LoginUser loginUser = new LoginUser(sysUser, Set.of());
        SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
        securityContext.setAuthentication(new UsernamePasswordAuthenticationToken(loginUser, null));
        SecurityContextHolder.setContext(securityContext);
    }

    @AfterEach
    public void tearDown()
    {
        SecurityContextHolder.clearContext();
    }

    /**
     * 数据不存在：指定公告 ID 无对应记录 → 响应 code 200 且不携带 data 键
     *
     * <p>service 返回 null 时 AjaxResult.success(null) 按协议不放 data 键——
     * 这是改造前既有行为（getInfo 方法体零字节冻结），本用例固化该"数据不存在"路径。</p>
     */
    @Test
    public void getInfo_公告不存在_响应无data键且code为200()
            throws Exception
    {
        Mockito.when(noticeService.selectNoticeById(404L)).thenReturn(null);

        mockMvc.perform(get("/system/notice/404"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.msg").value("操作成功"))
                .andExpect(jsonPath("$.data").doesNotExist());

        Mockito.verify(noticeService).selectNoticeById(404L);
    }

    /**
     * edit 路径非法标题：PUT 请求标题为空 → @Validated 在参数解析期拦截，msg 逐字为非空文案
     *
     * <p>与 T7（POST 路径）互补：证明 edit 方法同样挂着 @Validated，
     * 同一 Dto 校验注解在 PUT 路径不缺席。校验失败请求到不了 service。</p>
     */
    @Test
    public void edit_标题为空_校验失败msg为非空文案()
            throws Exception
    {
        String body = "{\"noticeId\":5,\"noticeTitle\":\"\",\"noticeType\":\"1\","
                + "\"noticeContent\":\"正文内容\",\"status\":\"0\"}";

        mockMvc.perform(put("/system/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(500))
                .andExpect(jsonPath("$.msg").value("公告标题不能为空"));

        Mockito.verifyNoInteractions(noticeService);
    }

    /**
     * 标题恰为 50 字上限（@Size(max = 50) 合法边界）：校验放行，createBy 种入当前用户
     *
     * <p>与 T7 的 51 字超限用例互补：锁死边界值本身合法——50 字放行、51 字拦截，
     * 两侧都被机器钉死。</p>
     */
    @Test
    public void add_标题恰50字上限_校验放行且createBy种入当前用户()
            throws Exception
    {
        Mockito.when(noticeService.insertNotice(Mockito.any(SysNoticeDto.class))).thenReturn(1);
        String title = "标".repeat(50);
        String body = "{\"noticeTitle\":\"" + title + "\",\"noticeType\":\"1\","
                + "\"noticeContent\":\"边界正文\",\"status\":\"0\"}";

        mockMvc.perform(post("/system/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<SysNoticeDto> captor = ArgumentCaptor.forClass(SysNoticeDto.class);
        Mockito.verify(noticeService).insertNotice(captor.capture());
        assertEquals(title, captor.getValue().getNoticeTitle(), "恰 50 字标题应原样到达 Service");
        assertEquals("admin", captor.getValue().getCreateBy(), "createBy 应种入安全上下文当前用户名");
    }
}
