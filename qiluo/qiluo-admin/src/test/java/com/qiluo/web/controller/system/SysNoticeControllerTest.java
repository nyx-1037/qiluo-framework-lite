package com.qiluo.web.controller.system;

import java.lang.reflect.Method;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.pagehelper.Page;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.qiluo.common.annotation.Log;
import com.qiluo.common.core.domain.entity.SysUser;
import com.qiluo.common.core.domain.model.LoginUser;
import com.qiluo.common.enums.BusinessType;
import com.qiluo.common.utils.PageUtils;
import com.qiluo.framework.web.exception.GlobalExceptionHandler;
import com.qiluo.system.domain.SysNotice;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.SysNoticeVo;
import com.qiluo.system.service.ISysNoticeService;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 通知公告控制器契约测试（波次 1）
 *
 * <p>为什么存在：对改造后 SysNoticeController 的对外行为做机器验证——
 * 分页 total 语义链（stub Page total=47 → $.total==47，ADR-04 MUST）、
 * rows/getInfo 键集 10 键基线（含列表行消费的 noticeContent，F7）、
 * 合法 POST/PUT 的审计字段种入（createBy/updateBy 来自 SecurityContext 当前用户，F17）、
 * DELETE 逗号路径参数拆解，以及 5 方法的注解守卫（权限字符串/@Log/映射路径逐字）与
 * 出参守卫（参数与返回类型不含业务 DO，US-03 AC1 机器版）。
 * standalone MockMvc 不激活 @PreAuthorize 鉴权链与 @Log AOP（ADR-10 已登记的覆盖缺口），
 * 二者由反射注解守卫兜底，行为级留用户本地冒烟验收。</p>
 *
 * @author qiluo
 */
public class SysNoticeControllerTest
{
    /** 管理端 JSON 契约 10 键基线（与 DO 键集等价，Vo 平铺设计） */
    private static final Set<String> VO_KEY_BASELINE = Set.of(
            "noticeId", "noticeTitle", "noticeType", "noticeContent", "status",
            "createBy", "createTime", "updateBy", "updateTime", "remark");

    /** 与 @JsonFormat pattern 逐字一致的日期时间形态 */
    private static final String DATETIME_FORM_REGEX = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

    /** 业务 DO 的全限定名（出参守卫的对照常量） */
    private static final String NOTICE_DO_TYPE_NAME = "com.qiluo.system.domain.SysNotice";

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

        // 手工种入安全上下文：LoginUser(SysUser, Set) 作 principal（F17），
        // add/edit 的审计字段种入依赖 getUsername() → LoginUser.getUsername() → sysUser.userName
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
        // 生产环境由 PageHelper 拦截器在查询后清理分页 ThreadLocal，mock 环境无拦截器，测试侧代清
        PageUtils.clearPage();
        SecurityContextHolder.clearContext();
    }

    /**
     * 构造全字段 Vo 实例（10 键基线的数据源）
     */
    private SysNoticeVo buildFullVo()
    {
        SysNoticeVo vo = new SysNoticeVo();
        vo.setNoticeId(1L);
        vo.setNoticeTitle("系统维护公告");
        vo.setNoticeType("1");
        vo.setNoticeContent("今晚 22:00-24:00 系统维护，请提前保存工作内容");
        vo.setStatus("0");
        vo.setCreateBy("admin");
        vo.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));
        vo.setUpdateBy("qiluo");
        vo.setUpdateTime(Timestamp.valueOf("2026-11-22 09:00:00"));
        vo.setRemark("波次1契约实例");
        return vo;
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
     * 分页列表请求：total 为 47（stub Page 透传）、rows 首行键集含 10 键基线（含 noticeContent，F7）、查询条件 3 字段绑入 Query
     */
    @Test
    public void list_分页列表请求_total为47且rows首行键集含10键且查询条件透传()
            throws Exception
    {
        Page<SysNoticeVo> page = new Page<>(1, 10);
        page.setTotal(47L);
        page.setPages(5);
        page.add(buildFullVo());
        Mockito.when(noticeService.selectNoticeList(Mockito.any(SysNoticeQuery.class))).thenReturn(page);

        MvcResult result = mockMvc.perform(get("/system/notice/list")
                        .param("pageNum", "1")
                        .param("pageSize", "10")
                        .param("noticeTitle", "x")
                        .param("createBy", "y")
                        .param("noticeType", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.total").value(47))
                .andReturn();

        JsonNode firstRow = new ObjectMapper().readTree(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("rows").get(0);
        assertTrue(fieldNamesOf(firstRow).containsAll(VO_KEY_BASELINE),
                "rows 首行键集须为 10 键基线超集（列表行消费 noticeContent，F7），实际键集："
                        + fieldNamesOf(firstRow));

        ArgumentCaptor<SysNoticeQuery> captor = ArgumentCaptor.forClass(SysNoticeQuery.class);
        Mockito.verify(noticeService).selectNoticeList(captor.capture());
        assertEquals("x", captor.getValue().getNoticeTitle(), "noticeTitle 查询条件必须绑入 Query");
        assertEquals("y", captor.getValue().getCreateBy(), "createBy 查询条件必须绑入 Query");
        assertEquals("1", captor.getValue().getNoticeType(), "noticeType 查询条件必须绑入 Query");
    }

    /**
     * 详情请求：data 键集恰为 10 键基线，createTime 为日期时间形态
     */
    @Test
    public void getInfo_指定公告ID_data键集等于10键且createTime为日期时间形态()
            throws Exception
    {
        Mockito.when(noticeService.selectNoticeById(5L)).thenReturn(buildFullVo());

        MvcResult result = mockMvc.perform(get("/system/notice/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn();

        JsonNode data = new ObjectMapper().readTree(
                result.getResponse().getContentAsString(StandardCharsets.UTF_8)).get("data");
        assertEquals(VO_KEY_BASELINE, fieldNamesOf(data), "getInfo data 键集须恰为 10 键基线");
        assertTrue(data.get("createTime").asText().matches(DATETIME_FORM_REGEX),
                "createTime 应形如 yyyy-MM-dd HH:mm:ss，实际为：" + data.get("createTime").asText());
    }

    /**
     * 合法新增：code 为 200，dto.createBy 种入安全上下文当前用户名，Service 收到 Dto
     */
    @Test
    public void add_合法新增请求_code为200且createBy种入当前用户()
            throws Exception
    {
        Mockito.when(noticeService.insertNotice(Mockito.any(SysNoticeDto.class))).thenReturn(1);
        String body = "{\"noticeTitle\":\"新增公告\",\"noticeType\":\"1\","
                + "\"noticeContent\":\"新增公告正文\",\"status\":\"0\",\"remark\":\"新增备注\"}";

        mockMvc.perform(post("/system/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<SysNoticeDto> captor = ArgumentCaptor.forClass(SysNoticeDto.class);
        Mockito.verify(noticeService).insertNotice(captor.capture());
        assertEquals("admin", captor.getValue().getCreateBy(), "createBy 应种入安全上下文当前用户名");
        assertEquals("新增公告", captor.getValue().getNoticeTitle(), "Service 收到的应是 Dto 携带的标题");
        assertEquals("新增备注", captor.getValue().getRemark());
    }

    /**
     * 合法修改：code 为 200，dto.updateBy 种入安全上下文当前用户名，Service 收到 Dto
     */
    @Test
    public void edit_合法修改请求_code为200且updateBy种入当前用户()
            throws Exception
    {
        Mockito.when(noticeService.updateNotice(Mockito.any(SysNoticeDto.class))).thenReturn(1);
        String body = "{\"noticeId\":5,\"noticeTitle\":\"修改公告\",\"noticeType\":\"2\","
                + "\"noticeContent\":\"修改公告正文\",\"status\":\"0\",\"remark\":\"修改备注\"}";

        mockMvc.perform(put("/system/notice")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body.getBytes(StandardCharsets.UTF_8)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<SysNoticeDto> captor = ArgumentCaptor.forClass(SysNoticeDto.class);
        Mockito.verify(noticeService).updateNotice(captor.capture());
        assertEquals("admin", captor.getValue().getUpdateBy(), "updateBy 应种入安全上下文当前用户名");
        assertEquals(Long.valueOf(5L), captor.getValue().getNoticeId(), "编辑路径应携带 noticeId");
        assertEquals("修改公告", captor.getValue().getNoticeTitle());
    }

    /**
     * 删除请求：逗号 ID 路径拆解为 Long 数组，Service 收到指定 ID 数组
     */
    @Test
    public void remove_逗号ID路径_service收到指定ID数组()
            throws Exception
    {
        Mockito.when(noticeService.deleteNoticeByIds(Mockito.any(Long[].class))).thenReturn(2);

        mockMvc.perform(delete("/system/notice/1,2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        ArgumentCaptor<Long[]> captor = ArgumentCaptor.forClass(Long[].class);
        Mockito.verify(noticeService).deleteNoticeByIds(captor.capture());
        assertArrayEquals(new Long[] { 1L, 2L }, captor.getValue(), "DELETE 1,2 应拆解为 ID 数组透传");
    }

    /**
     * 注解守卫：5 方法的 @PreAuthorize 权限字符串、@Log（add/edit/remove）与四类映射路径逐字
     */
    @Test
    public void 反射注解守卫_5方法_权限字符串Log与映射路径逐字()
            throws Exception
    {
        Class<SysNoticeController> clazz = SysNoticeController.class;
        assertEquals("/system/notice", clazz.getAnnotation(RequestMapping.class).value()[0],
                "类级 @RequestMapping 路径必须逐字不变");

        Method list = clazz.getMethod("list", SysNoticeQuery.class);
        assertEquals("@ss.hasPermi('system:notice:list')", list.getAnnotation(PreAuthorize.class).value());
        assertEquals("/list", list.getAnnotation(GetMapping.class).value()[0]);
        assertNull(list.getAnnotation(Log.class), "list 不应携带 @Log（与现行一致）");

        Method getInfo = clazz.getMethod("getInfo", Long.class);
        assertEquals("@ss.hasPermi('system:notice:query')", getInfo.getAnnotation(PreAuthorize.class).value());
        assertEquals("/{noticeId}", getInfo.getAnnotation(GetMapping.class).value()[0]);
        assertNull(getInfo.getAnnotation(Log.class), "getInfo 不应携带 @Log（与现行一致）");

        Method add = clazz.getMethod("add", SysNoticeDto.class);
        assertEquals("@ss.hasPermi('system:notice:add')", add.getAnnotation(PreAuthorize.class).value());
        assertEquals(0, add.getAnnotation(PostMapping.class).value().length, "add 为无路径 @PostMapping");
        assertEquals("通知公告", add.getAnnotation(Log.class).title());
        assertEquals(BusinessType.INSERT, add.getAnnotation(Log.class).businessType());

        Method edit = clazz.getMethod("edit", SysNoticeDto.class);
        assertEquals("@ss.hasPermi('system:notice:edit')", edit.getAnnotation(PreAuthorize.class).value());
        assertEquals(0, edit.getAnnotation(PutMapping.class).value().length, "edit 为无路径 @PutMapping");
        assertEquals("通知公告", edit.getAnnotation(Log.class).title());
        assertEquals(BusinessType.UPDATE, edit.getAnnotation(Log.class).businessType());

        Method remove = clazz.getMethod("remove", Long[].class);
        assertEquals("@ss.hasPermi('system:notice:remove')", remove.getAnnotation(PreAuthorize.class).value());
        assertEquals("/{noticeIds}", remove.getAnnotation(DeleteMapping.class).value()[0]);
        assertEquals("通知公告", remove.getAnnotation(Log.class).title());
        assertEquals(BusinessType.DELETE, remove.getAnnotation(Log.class).businessType());
    }

    /**
     * 出参守卫：5 方法的参数与返回类型（含泛型）集合不含业务 DO（US-03 AC1 机器版）
     */
    @Test
    public void 反射出参守卫_5方法_参数与返回类型不含SysNotice数据对象()
            throws Exception
    {
        Class<SysNoticeController> clazz = SysNoticeController.class;
        Method[] methods = {
                clazz.getMethod("list", SysNoticeQuery.class),
                clazz.getMethod("getInfo", Long.class),
                clazz.getMethod("add", SysNoticeDto.class),
                clazz.getMethod("edit", SysNoticeDto.class),
                clazz.getMethod("remove", Long[].class) };

        for (Method method : methods)
        {
            for (Class<?> parameterType : method.getParameterTypes())
            {
                assertFalse(SysNotice.class.equals(parameterType),
                        method.getName() + " 参数类型不得引用业务 DO（Controller 禁 import DO）");
            }
            for (Type genericParameter : method.getGenericParameterTypes())
            {
                assertFalse(NOTICE_DO_TYPE_NAME.equals(genericParameter.getTypeName()),
                        method.getName() + " 泛型参数不得引用业务 DO");
            }
            assertFalse(SysNotice.class.equals(method.getReturnType()),
                    method.getName() + " 返回类型不得引用业务 DO");
            assertFalse(NOTICE_DO_TYPE_NAME.equals(method.getGenericReturnType().getTypeName()),
                    method.getName() + " 泛型返回不得引用业务 DO");
        }
    }
}
