package com.qiluo.system.service;

import java.lang.reflect.Method;
import org.junit.jupiter.api.Test;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.SysNoticeVo;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * 通知公告服务接口签名守护测试（波次 1）
 *
 * <p>为什么存在：C6 契约的机器版逐字守护——管理组 4 方法新签名（Dto/Query/Vo 语义）
 * 与前台 4 方法 + deleteNoticeByIds 的字节级冻结。签名是前端契约与 DashboardController
 * 桥接路径的共同依赖，任何一字的漂移都会破坏等价性证明，故以反射断言（含泛型返回
 * 类型字符串逐字）钉死。</p>
 *
 * @author qiluo
 */
public class ISysNoticeServiceSignatureGuardTest
{
    /**
     * 方法 1（管理组）：selectNoticeById 返回类型为 SysNoticeVo
     */
    @Test
    public void selectNoticeById_接口签名_返回类型为SysNoticeVo()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("selectNoticeById", Long.class);
        assertEquals(SysNoticeVo.class, method.getReturnType(), "selectNoticeById 返回类型必须为 SysNoticeVo");
    }

    /**
     * 方法 2（管理组）：selectNoticeList 参数为 Query，泛型返回逐字为 Vo 列表
     */
    @Test
    public void selectNoticeList_接口签名_参数为Query且泛型返回为Vo列表()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("selectNoticeList", SysNoticeQuery.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(SysNoticeQuery.class, parameterTypes[0], "selectNoticeList 参数类型必须为 SysNoticeQuery");
        assertEquals("java.util.List<com.qiluo.system.domain.vo.SysNoticeVo>",
                method.getGenericReturnType().getTypeName(),
                "selectNoticeList 泛型返回类型字符串必须逐字一致");
    }

    /**
     * 方法 3（管理组）：insertNotice 参数为 Dto 且返回 int
     */
    @Test
    public void insertNotice_接口签名_参数为Dto且返回int()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("insertNotice", SysNoticeDto.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(SysNoticeDto.class, parameterTypes[0], "insertNotice 参数类型必须为 SysNoticeDto");
        assertEquals(int.class, method.getReturnType(), "insertNotice 返回类型必须为 int");
    }

    /**
     * 方法 4（管理组）：updateNotice 参数为 Dto 且返回 int
     */
    @Test
    public void updateNotice_接口签名_参数为Dto且返回int()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("updateNotice", SysNoticeDto.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(SysNoticeDto.class, parameterTypes[0], "updateNotice 参数类型必须为 SysNoticeDto");
        assertEquals(int.class, method.getReturnType(), "updateNotice 返回类型必须为 int");
    }

    /**
     * 方法 5（管理组）：deleteNoticeByIds 签名逐字节原样（本就无 DO，Q2 精化）
     */
    @Test
    public void deleteNoticeByIds_接口签名_参数Long数组返回int原样()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("deleteNoticeByIds", Long[].class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(Long[].class, parameterTypes[0], "deleteNoticeByIds 参数类型必须保持 Long 数组");
        assertEquals(int.class, method.getReturnType(), "deleteNoticeByIds 返回类型必须保持 int");
    }

    /**
     * 方法 6（前台冻结）：selectHomeNoticeList 泛型返回类型字符串逐字为 Map 列表
     */
    @Test
    public void selectHomeNoticeList_冻结签名_泛型返回逐字为Map列表()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("selectHomeNoticeList", Long.class, int.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(2, parameterTypes.length);
        assertEquals(Long.class, parameterTypes[0]);
        assertEquals(int.class, parameterTypes[1]);
        assertEquals("java.util.List<java.util.Map<java.lang.String, java.lang.Object>>",
                method.getGenericReturnType().getTypeName(),
                "冻结签名的泛型返回类型字符串必须逐字一致");
    }

    /**
     * 方法 7（前台冻结）：countUnread 参数 Long 返回 int
     */
    @Test
    public void countUnread_冻结签名_参数Long返回int()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("countUnread", Long.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(Long.class, parameterTypes[0]);
        assertEquals(int.class, method.getReturnType(), "冻结签名的返回类型必须保持 int");
    }

    /**
     * 方法 8（前台冻结）：markRead 参数逐位 (Long, Long) 返回 int
     */
    @Test
    public void markRead_冻结签名_参数LongLong返回int()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("markRead", Long.class, Long.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(2, parameterTypes.length);
        assertEquals(Long.class, parameterTypes[0]);
        assertEquals(Long.class, parameterTypes[1]);
        assertEquals(int.class, method.getReturnType(), "冻结签名的返回类型必须保持 int");
    }

    /**
     * 方法 9（前台冻结）：markAllRead 参数 Long 返回 int
     */
    @Test
    public void markAllRead_冻结签名_参数Long返回int()
            throws Exception
    {
        Method method = ISysNoticeService.class.getMethod("markAllRead", Long.class);
        Class<?>[] parameterTypes = method.getParameterTypes();
        assertEquals(1, parameterTypes.length);
        assertEquals(Long.class, parameterTypes[0]);
        assertEquals(int.class, method.getReturnType(), "冻结签名的返回类型必须保持 int");
    }
}
