package com.qiluo.system.service.impl;

import java.lang.reflect.Method;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.github.pagehelper.Page;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.transaction.annotation.Transactional;
import com.qiluo.system.domain.SysNotice;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.SysNoticeVo;
import com.qiluo.system.mapper.SysNoticeMapper;
import com.qiluo.system.mapper.SysNoticeReadMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通知公告服务实现单元测试（波次 1）
 *
 * <p>为什么存在：验证 C7 契约的转换收口行为——Query/Dto 在 Impl 边界经
 * SysNoticeConverter 与 DO 互转，mapper 调用形态与改造前完全一致；mapper 返回
 * Page 时分页元数据透传保留（ADR-04 服务层门禁）；deleteNoticeByIds 的两表同事务
 * 编排与前台四方法纯透传委托字节不变。纯 Mockito 单测，无 Spring 上下文、无数据库。</p>
 *
 * @author qiluo
 */
@ExtendWith(MockitoExtension.class)
public class SysNoticeServiceImplTest
{
    @Mock
    private SysNoticeMapper noticeMapper;

    @Mock
    private SysNoticeReadMapper noticeReadMapper;

    @InjectMocks
    private SysNoticeServiceImpl noticeService;

    /**
     * 构造全字段 DO 实例（mapper 层装载形态）
     */
    private SysNotice buildFullNotice(Long noticeId)
    {
        SysNotice notice = new SysNotice();
        notice.setNoticeId(noticeId);
        notice.setNoticeTitle("系统维护公告");
        notice.setNoticeType("1");
        notice.setNoticeContent("今晚 22:00-24:00 系统维护");
        notice.setStatus("0");
        notice.setCreateBy("admin");
        notice.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));
        notice.setUpdateBy("qiluo");
        notice.setUpdateTime(Timestamp.valueOf("2026-11-22 09:00:00"));
        notice.setRemark("全字段实例");
        return notice;
    }

    /**
     * 构造全 8 字段 Dto 实例
     */
    private SysNoticeDto buildFullDto()
    {
        SysNoticeDto dto = new SysNoticeDto();
        dto.setNoticeId(5L);
        dto.setNoticeTitle("年度升级公告");
        dto.setNoticeType("2");
        dto.setNoticeContent("系统将于近期升级");
        dto.setStatus("0");
        dto.setRemark("审计备注");
        dto.setCreateBy("admin");
        dto.setUpdateBy("qiluo");
        return dto;
    }

    /**
     * selectNoticeList：三条件查询对象经转换收口 → mapper 收到携带 3 查询字段的 DO
     */
    @Test
    public void selectNoticeList_三条件查询对象_mapper收到携带3查询字段的DO()
    {
        SysNoticeQuery query = new SysNoticeQuery();
        query.setNoticeTitle("维护");
        query.setCreateBy("admin");
        query.setNoticeType("1");

        noticeService.selectNoticeList(query);

        ArgumentCaptor<SysNotice> captor = ArgumentCaptor.forClass(SysNotice.class);
        Mockito.verify(noticeMapper).selectNoticeList(captor.capture());
        SysNotice entity = captor.getValue();
        assertEquals("维护", entity.getNoticeTitle(), "noticeTitle 查询条件必须透传到 DO");
        assertEquals("admin", entity.getCreateBy(), "createBy 查询条件必须透传到 DO");
        assertEquals("1", entity.getNoticeType(), "noticeType 查询条件必须透传到 DO");
        assertNull(entity.getNoticeId(), "查询对象不含的字段不得臆造进 DO");
        assertNull(entity.getStatus(), "查询对象不含的字段不得臆造进 DO");
    }

    /**
     * selectNoticeList：mapper 返回 Page → 返回值 instanceof Page 且 total==47（ADR-04 服务层门禁）
     */
    @Test
    @SuppressWarnings("unchecked")
    public void selectNoticeList_mapper返回Page_返回值保留分页元数据total47()
    {
        Page<SysNotice> page = new Page<>(2, 10);
        page.setTotal(47L);
        page.setPages(5);
        page.add(buildFullNotice(1L));
        Mockito.when(noticeMapper.selectNoticeList(Mockito.any(SysNotice.class))).thenReturn(page);

        List<SysNoticeVo> result = noticeService.selectNoticeList(new SysNoticeQuery());

        assertTrue(result instanceof Page, "mapper 返回 Page 时服务层出参必须保持 Page，否则 total 语义链断裂");
        Page<SysNoticeVo> voPage = (Page<SysNoticeVo>) result;
        assertEquals(47L, voPage.getTotal(), "Page total 必须保留为 47");
        assertEquals(5, voPage.getPages(), "Page pages 必须保留为 5");
        assertEquals(2, voPage.getPageNum());
        assertEquals(10, voPage.getPageSize());
        assertEquals(1, voPage.size());
        assertEquals(Long.valueOf(1L), voPage.get(0).getNoticeId(), "元素必须已由 DO 转为 Vo");
    }

    /**
     * selectNoticeById：mapper 直查 DO → 出参已转换为 SysNoticeVo 且 10 字段对齐
     */
    @Test
    public void selectNoticeById_数据对象返回_转换为SysNoticeVo且字段对齐()
    {
        SysNotice notice = buildFullNotice(5L);
        Mockito.when(noticeMapper.selectNoticeById(5L)).thenReturn(notice);

        SysNoticeVo vo = noticeService.selectNoticeById(5L);

        Mockito.verify(noticeMapper).selectNoticeById(5L);
        assertEquals(Long.valueOf(5L), vo.getNoticeId());
        assertEquals("系统维护公告", vo.getNoticeTitle());
        assertEquals("1", vo.getNoticeType());
        assertEquals("今晚 22:00-24:00 系统维护", vo.getNoticeContent());
        assertEquals("0", vo.getStatus());
        assertEquals("admin", vo.getCreateBy());
        assertEquals(notice.getCreateTime(), vo.getCreateTime());
        assertEquals("qiluo", vo.getUpdateBy());
        assertEquals(notice.getUpdateTime(), vo.getUpdateTime());
        assertEquals("全字段实例", vo.getRemark());
    }

    /**
     * insertNotice：Dto 全 8 字段（含 createBy/updateBy/remark）→ DO 透传给 mapper
     */
    @Test
    public void insertNotice_8字段传输对象_mapper收到透传DO含审计字段()
    {
        Mockito.when(noticeMapper.insertNotice(Mockito.any(SysNotice.class))).thenReturn(1);

        assertEquals(1, noticeService.insertNotice(buildFullDto()));

        ArgumentCaptor<SysNotice> captor = ArgumentCaptor.forClass(SysNotice.class);
        Mockito.verify(noticeMapper).insertNotice(captor.capture());
        SysNotice entity = captor.getValue();
        assertEquals(Long.valueOf(5L), entity.getNoticeId());
        assertEquals("年度升级公告", entity.getNoticeTitle());
        assertEquals("2", entity.getNoticeType());
        assertEquals("系统将于近期升级", entity.getNoticeContent());
        assertEquals("0", entity.getStatus());
        assertEquals("审计备注", entity.getRemark());
        assertEquals("admin", entity.getCreateBy(), "createBy 审计字段必须随 Dto 透传");
        assertEquals("qiluo", entity.getUpdateBy(), "updateBy 审计字段必须随 Dto 透传");
    }

    /**
     * updateNotice：Dto 全 8 字段 → DO 透传给 mapper（与 insert 同一收口路径）
     */
    @Test
    public void updateNotice_8字段传输对象_mapper收到透传DO含更新者()
    {
        Mockito.when(noticeMapper.updateNotice(Mockito.any(SysNotice.class))).thenReturn(1);

        assertEquals(1, noticeService.updateNotice(buildFullDto()));

        ArgumentCaptor<SysNotice> captor = ArgumentCaptor.forClass(SysNotice.class);
        Mockito.verify(noticeMapper).updateNotice(captor.capture());
        SysNotice entity = captor.getValue();
        assertEquals(Long.valueOf(5L), entity.getNoticeId());
        assertEquals("年度升级公告", entity.getNoticeTitle());
        assertEquals("qiluo", entity.getUpdateBy(), "updateBy 审计字段必须随 Dto 透传");
        assertEquals("admin", entity.getCreateBy(), "createBy 审计字段必须随 Dto 透传");
        assertEquals("审计备注", entity.getRemark());
    }

    /**
     * deleteNoticeByIds：先清已读后删公告的两表编排不变，且保持 @Transactional 同事务
     */
    @Test
    public void deleteNoticeByIds_ID数组_先清已读后删公告两表同事务()
            throws Exception
    {
        Mockito.when(noticeMapper.deleteNoticeReadByNoticeIds(Mockito.any(Long[].class))).thenReturn(1);
        Mockito.when(noticeMapper.deleteNoticeByIds(Mockito.any(Long[].class))).thenReturn(2);

        assertEquals(2, noticeService.deleteNoticeByIds(new Long[] { 1L, 2L }));

        InOrder inOrder = Mockito.inOrder(noticeMapper);
        inOrder.verify(noticeMapper).deleteNoticeReadByNoticeIds(new Long[] { 1L, 2L });
        inOrder.verify(noticeMapper).deleteNoticeByIds(new Long[] { 1L, 2L });
        Method method = SysNoticeServiceImpl.class.getMethod("deleteNoticeByIds", Long[].class);
        assertTrue(method.isAnnotationPresent(Transactional.class),
                "两表删除必须保持在 @Transactional 同一事务内");
    }

    /**
     * selectHomeNoticeList：冻结签名纯透传委托 mapper
     */
    @Test
    public void selectHomeNoticeList_冻结签名_纯透传委托mapper()
    {
        List<Map<String, Object>> rows = new ArrayList<>(List.of(new HashMap<String, Object>()));
        Mockito.when(noticeMapper.selectHomeNoticeList(7L, 10)).thenReturn(rows);

        List<Map<String, Object>> result = noticeService.selectHomeNoticeList(7L, 10);

        assertEquals(rows, result, "冻结路径必须原样透传 mapper 返回值");
        Mockito.verify(noticeMapper).selectHomeNoticeList(7L, 10);
    }

    /**
     * countUnread：冻结签名纯透传委托已读 mapper
     */
    @Test
    public void countUnread_冻结签名_纯透传委托readMapper()
    {
        Mockito.when(noticeReadMapper.countUnread(7L)).thenReturn(3);

        assertEquals(3, noticeService.countUnread(7L));
        Mockito.verify(noticeReadMapper).countUnread(7L);
    }

    /**
     * markRead：冻结签名纯透传，且 mapper 参数序为（公告ID, 用户ID）
     */
    @Test
    public void markRead_冻结签名_纯透传且mapper参数序为公告ID用户ID()
    {
        Mockito.when(noticeReadMapper.insertNoticeRead(5L, 7L)).thenReturn(1);

        assertEquals(1, noticeService.markRead(7L, 5L));
        Mockito.verify(noticeReadMapper).insertNoticeRead(5L, 7L);
    }

    /**
     * markAllRead：冻结签名纯透传委托已读 mapper
     */
    @Test
    public void markAllRead_冻结签名_纯透传readMapper()
    {
        Mockito.when(noticeReadMapper.insertNoticeReadAll(7L)).thenReturn(2);

        assertEquals(2, noticeService.markAllRead(7L));
        Mockito.verify(noticeReadMapper).insertNoticeReadAll(7L);
    }
}
