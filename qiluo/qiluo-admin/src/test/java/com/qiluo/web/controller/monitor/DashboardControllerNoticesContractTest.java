package com.qiluo.web.controller.monitor;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.qiluo.common.core.domain.entity.SysUser;
import com.qiluo.common.core.domain.model.LoginUser;
import com.qiluo.framework.web.exception.GlobalExceptionHandler;
import com.qiluo.system.service.ISysNoticeService;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 首页公告接口契约测试（波次 0 characterization）
 *
 * <p>为什么存在：N3 改造前固化 GET /dashboard/notices 的响应结构契约（ADR-08/US-07）——
 * data 键集恰为 {list, unread}，list 元素键集恰为 SQL 列别名 6 键，unread 为未读计数。
 * stub 只引用冻结签名方法（selectHomeNoticeList / countUnread），值型对齐现行 MySQL 路径
 * （Long/String/Timestamp/1 或 0），且不 import 任何业务 DO/Dto 类型，只经 HTTP JSON 断言——
 * 因此改造前后本测试源码零修改复跑皆须全绿，是前台冻结路径的等价性门禁。</p>
 *
 * @author qiluo
 */
public class DashboardControllerNoticesContractTest
{
    /** 现行响应契约：data 外层包装键集 */
    private static final Set<String> DATA_KEY_BASELINE = Set.of("list", "unread");

    /** 现行响应契约：首页公告行键集（SysNoticeMapper.xml 列别名逐键） */
    private static final Set<String> HOME_NOTICE_KEY_BASELINE = Set.of(
            "noticeId", "noticeTitle", "noticeType", "noticeContent", "createTime", "readFlag");

    private MockMvc mockMvc;

    @BeforeEach
    public void setUp()
    {
        DashboardController controller = new DashboardController();
        ISysNoticeService noticeService = Mockito.mock(ISysNoticeService.class);
        ReflectionTestUtils.setField(controller, "noticeService", noticeService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();

        // 值型对齐现行 MySQL 路径：noticeId=Long、文本=String、createTime=Timestamp、readFlag=1/0
        Map<String, Object> row = new HashMap<>();
        row.put("noticeId", 1L);
        row.put("noticeTitle", "系统维护公告");
        row.put("noticeType", "1");
        row.put("noticeContent", "今晚 22:00-24:00 系统维护");
        row.put("createTime", Timestamp.valueOf("2026-11-22 08:30:00"));
        row.put("readFlag", 1);
        // 只 stub 冻结签名；userId 用 nullable 匹配（两参构造的 LoginUser 其 userId 字段为 null，与现行运行态一致）
        Mockito.when(noticeService.selectHomeNoticeList(Mockito.nullable(Long.class), Mockito.anyInt()))
                .thenReturn(new ArrayList<>(List.of(row)));
        Mockito.when(noticeService.countUnread(Mockito.nullable(Long.class))).thenReturn(3);

        // 手工种入安全上下文：LoginUser(SysUser, Set) 作 principal（F17）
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
     * 执行 GET /dashboard/notices，断言成功响应后返回 data 节点
     */
    private JsonNode performNoticesAndReturnData() throws Exception
    {
        MvcResult result = mockMvc.perform(get("/dashboard/notices"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();
        String body = result.getResponse().getContentAsString(StandardCharsets.UTF_8);
        return new ObjectMapper().readTree(body).get("data");
    }

    /**
     * 汇总 JSON 节点的一级键集
     */
    private Set<String> fieldNamesOf(JsonNode node)
    {
        Set<String> names = new HashSet<>();
        node.fieldNames().forEachRemaining(names::add);
        return names;
    }

    /**
     * 登录用户请求首页公告 → data 键集恰为 {list, unread}
     */
    @Test
    public void notices_登录用户请求_data键集恰为list与unread()
            throws Exception
    {
        JsonNode data = performNoticesAndReturnData();
        assertEquals(DATA_KEY_BASELINE, fieldNamesOf(data), "data 键集偏离现行契约 {list, unread}");
    }

    /**
     * 冻结签名返回 6 键 Map 行 → list 首行键集恰为 6 键
     */
    @Test
    public void notices_冻结签名返回6键行_list首行键集恰为6键()
            throws Exception
    {
        JsonNode data = performNoticesAndReturnData();
        JsonNode firstRow = data.get("list").get(0);
        assertEquals(HOME_NOTICE_KEY_BASELINE, fieldNamesOf(firstRow), "首页公告行键集偏离 SQL 列别名 6 键契约");
    }

    /**
     * countUnread 桩值为 3 → unread 等于 3
     */
    @Test
    public void notices_countUnread桩值为3_unread等于3()
            throws Exception
    {
        JsonNode data = performNoticesAndReturnData();
        assertEquals(3, data.get("unread").asInt(), "unread 应透传 service 未读计数");
    }
}
