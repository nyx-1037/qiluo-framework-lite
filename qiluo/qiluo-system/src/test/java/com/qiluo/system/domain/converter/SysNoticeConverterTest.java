package com.qiluo.system.domain.converter;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.github.pagehelper.Page;
import org.junit.jupiter.api.Test;
import com.qiluo.system.domain.SysNotice;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.HomeNoticeVo;
import com.qiluo.system.domain.vo.SysNoticeVo;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通知公告转换器单元测试（波次 1）
 *
 * <p>为什么存在：逐字段锁定 C3 契约的五个静态方法映射行为——M1 仅 3 查询字段、
 * M2 全 8 字段、M3 全 10 字段平铺（含 BaseEntity 继承字段）、M4 的 PageHelper
 * Page 分页元数据保留（ADR-04 MUST）、M5 的 6 键 Map 行定点桥接（ADR-08 冻结遗留路径）。
 * 纯静态方法无依赖，纯 JUnit 断言即可覆盖，无 Spring 上下文。</p>
 *
 * @author qiluo
 */
public class SysNoticeConverterTest
{
    /**
     * 构造全字段 DO 实例（5 业务字段 + BaseEntity 5 审计字段）
     */
    private SysNotice buildFullNotice(Long noticeId)
    {
        SysNotice notice = new SysNotice();
        notice.setNoticeId(noticeId);
        notice.setNoticeTitle("系统维护公告");
        notice.setNoticeType("1");
        notice.setNoticeContent("今晚 22:00-24:00 系统维护，请提前保存工作内容");
        notice.setStatus("0");
        notice.setCreateBy("admin");
        notice.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));
        notice.setUpdateBy("qiluo");
        notice.setUpdateTime(Timestamp.valueOf("2026-11-22 09:00:00"));
        notice.setRemark("全字段实例");
        return notice;
    }

    /**
     * 构造全 8 字段 Dto 实例（一个 Dto 服务 add+edit，含审计字段职责划分）
     */
    private SysNoticeDto buildFullDto()
    {
        SysNoticeDto dto = new SysNoticeDto();
        dto.setNoticeId(5L);
        dto.setNoticeTitle("年度升级公告");
        dto.setNoticeType("2");
        dto.setNoticeContent("系统将于近期升级到新版本");
        dto.setStatus("0");
        dto.setRemark("新增备注");
        dto.setCreateBy("admin");
        dto.setUpdateBy("qiluo");
        return dto;
    }

    /**
     * 构造 6 键 Map 行（键集与 SysNoticeMapper.xml 列别名逐键一致，值型对齐现行 MySQL 路径）
     */
    private Map<String, Object> buildHomeRow(Object readFlag)
    {
        Map<String, Object> row = new HashMap<>();
        row.put("noticeId", 9L);
        row.put("noticeTitle", "升级公告");
        row.put("noticeType", "2");
        row.put("noticeContent", "系统将于近期升级");
        row.put("createTime", Timestamp.valueOf("2026-11-22 08:30:00"));
        row.put("readFlag", readFlag);
        return row;
    }

    /**
     * M1：三字段查询对象 → DO 仅映射 3 查询字段，业务非条件字段保持为空
     */
    @Test
    public void toEntityByQuery_三字段查询对象_映射3查询字段且非条件字段为空()
    {
        SysNoticeQuery query = new SysNoticeQuery();
        query.setNoticeTitle("维护");
        query.setCreateBy("admin");
        query.setNoticeType("1");

        SysNotice entity = SysNoticeConverter.toEntity(query);

        assertEquals("维护", entity.getNoticeTitle());
        assertEquals("admin", entity.getCreateBy());
        assertEquals("1", entity.getNoticeType());
        assertNull(entity.getNoticeId(), "查询对象不含 noticeId，映射不得越界");
        assertNull(entity.getNoticeContent(), "查询对象不含 noticeContent，映射不得越界");
        assertNull(entity.getStatus(), "查询对象不含 status，映射不得越界");
        assertNull(entity.getRemark(), "查询对象不含 remark，映射不得越界");
        assertNull(entity.getCreateTime(), "查询对象不含 createTime，映射不得越界");
    }

    /**
     * M1：null 查询对象 → null
     */
    @Test
    public void toEntityByQuery_null入参_返回null()
    {
        assertNull(SysNoticeConverter.toEntity((SysNoticeQuery) null));
    }

    /**
     * M2：8 字段传输对象 → DO 全 8 字段映射（含 createBy/updateBy/remark 审计字段）
     */
    @Test
    public void toEntityByDto_8字段传输对象_全8字段映射()
    {
        SysNoticeDto dto = buildFullDto();

        SysNotice entity = SysNoticeConverter.toEntity(dto);

        assertEquals(Long.valueOf(5L), entity.getNoticeId());
        assertEquals("年度升级公告", entity.getNoticeTitle());
        assertEquals("2", entity.getNoticeType());
        assertEquals("系统将于近期升级到新版本", entity.getNoticeContent());
        assertEquals("0", entity.getStatus());
        assertEquals("新增备注", entity.getRemark());
        assertEquals("admin", entity.getCreateBy());
        assertEquals("qiluo", entity.getUpdateBy());
    }

    /**
     * M2：null 传输对象 → null
     */
    @Test
    public void toEntityByDto_null入参_返回null()
    {
        assertNull(SysNoticeConverter.toEntity((SysNoticeDto) null));
    }

    /**
     * M3：全字段 DO → Vo 全 10 字段平铺（BaseEntity 继承字段落到 Vo 同名平铺字段）
     */
    @Test
    public void toVo_全字段数据对象_10字段平铺映射()
    {
        SysNotice notice = buildFullNotice(1L);
        notice.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));

        SysNoticeVo vo = SysNoticeConverter.toVo(notice);

        assertEquals(Long.valueOf(1L), vo.getNoticeId());
        assertEquals("系统维护公告", vo.getNoticeTitle());
        assertEquals("1", vo.getNoticeType());
        assertEquals("今晚 22:00-24:00 系统维护，请提前保存工作内容", vo.getNoticeContent());
        assertEquals("0", vo.getStatus());
        assertEquals("admin", vo.getCreateBy());
        assertEquals(notice.getCreateTime(), vo.getCreateTime());
        assertEquals("qiluo", vo.getUpdateBy());
        assertEquals(notice.getUpdateTime(), vo.getUpdateTime());
        assertEquals("全字段实例", vo.getRemark());
    }

    /**
     * M3：null 数据对象 → null
     */
    @Test
    public void toVo_null入参_返回null()
    {
        assertNull(SysNoticeConverter.toVo(null));
    }

    /**
     * M4：null 列表 → null
     */
    @Test
    public void toVoList_null入参_返回null()
    {
        assertNull(SysNoticeConverter.toVoList(null));
    }

    /**
     * M4：空列表 → 空列表
     */
    @Test
    public void toVoList_空列表_返回空列表()
    {
        List<SysNoticeVo> result = SysNoticeConverter.toVoList(new ArrayList<>());

        assertTrue(result.isEmpty(), "空列表转换后应保持空");
        assertFalse(result instanceof Page, "空列表转换结果不应是 Page");
    }

    /**
     * M4：普通 List（非 Page）→ 普通列表且元素序不变
     */
    @Test
    public void toVoList_普通列表_返回非Page且元素序不变()
    {
        List<SysNotice> notices = new ArrayList<>();
        notices.add(buildFullNotice(1L));
        notices.add(buildFullNotice(2L));

        List<SysNoticeVo> result = SysNoticeConverter.toVoList(notices);

        assertFalse(result instanceof Page, "普通列表入参不应产出 Page");
        assertEquals(2, result.size());
        assertEquals(Long.valueOf(1L), result.get(0).getNoticeId());
        assertEquals(Long.valueOf(2L), result.get(1).getNoticeId());
    }

    /**
     * M4：Page 入参 → Page 出参且分页元数据逐项保留、元素序不变（ADR-04 MUST）
     */
    @Test
    @SuppressWarnings("unchecked")
    public void toVoList_Page入参_返回Page且分页元数据保留元素序不变()
    {
        Page<SysNotice> source = new Page<>(2, 10);
        source.setTotal(47L);
        source.setPages(5);
        source.add(buildFullNotice(1L));
        source.add(buildFullNotice(2L));
        source.add(buildFullNotice(3L));

        List<SysNoticeVo> result = SysNoticeConverter.toVoList(source);

        assertTrue(result instanceof Page, "Page 入参必须产出 Page，否则分页 total 语义链断裂");
        Page<SysNoticeVo> target = (Page<SysNoticeVo>) result;
        assertEquals(47L, target.getTotal(), "total 元数据必须保留");
        assertEquals(5, target.getPages(), "pages 元数据必须保留");
        assertEquals(2, target.getPageNum(), "pageNum 元数据必须保留");
        assertEquals(10, target.getPageSize(), "pageSize 元数据必须保留");
        assertEquals(3, target.size(), "元素个数必须与入参一致");
        assertEquals(Long.valueOf(1L), target.get(0).getNoticeId(), "元素序不变");
        assertEquals(Long.valueOf(2L), target.get(1).getNoticeId(), "元素序不变");
        assertEquals(Long.valueOf(3L), target.get(2).getNoticeId(), "元素序不变");
    }

    /**
     * M5：null 行列表 → null
     */
    @Test
    public void toHomeNoticeVoList_null入参_返回null()
    {
        assertNull(SysNoticeConverter.toHomeNoticeVoList(null));
    }

    /**
     * M5：6 键 Map 行 → 逐字段对齐（值型对齐现行 MySQL 路径）
     */
    @Test
    public void toHomeNoticeVoList_6键Map行_逐字段对齐()
    {
        Timestamp createTime = Timestamp.valueOf("2026-11-22 08:30:00");
        Map<String, Object> row = buildHomeRow(1);
        row.put("createTime", createTime);

        List<HomeNoticeVo> result = SysNoticeConverter.toHomeNoticeVoList(new ArrayList<>(List.of(row)));

        assertEquals(1, result.size());
        HomeNoticeVo vo = result.get(0);
        assertEquals(Long.valueOf(9L), vo.getNoticeId());
        assertEquals("升级公告", vo.getNoticeTitle());
        assertEquals("2", vo.getNoticeType());
        assertEquals("系统将于近期升级", vo.getNoticeContent());
        assertEquals(createTime, vo.getCreateTime());
        assertTrue(vo.getReadFlag(), "readFlag=1 应转换为 true");
    }

    /**
     * M5：readFlag 1/0 → true/false（Q3 已裁决的值级转换）
     */
    @Test
    public void toHomeNoticeVoList_readFlag为1或0_转换为true或false()
    {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildHomeRow(1));
        rows.add(buildHomeRow(0));

        List<HomeNoticeVo> result = SysNoticeConverter.toHomeNoticeVoList(rows);

        assertEquals(2, result.size());
        assertTrue(result.get(0).getReadFlag(), "readFlag=1 应转换为 true");
        assertFalse(result.get(1).getReadFlag(), "readFlag=0 应转换为 false");
    }

    /**
     * M5：缺键行 → 字段为 null 且不抛异常（6 键外不读不写，缺键安全）
     */
    @Test
    public void toHomeNoticeVoList_缺键行_字段为null安全()
    {
        List<HomeNoticeVo> result = SysNoticeConverter.toHomeNoticeVoList(new ArrayList<>(List.of(new HashMap<String, Object>())));

        assertEquals(1, result.size());
        HomeNoticeVo vo = result.get(0);
        assertNull(vo.getNoticeId(), "缺 noticeId 键应落 null");
        assertNull(vo.getNoticeTitle(), "缺 noticeTitle 键应落 null");
        assertNull(vo.getNoticeType(), "缺 noticeType 键应落 null");
        assertNull(vo.getNoticeContent(), "缺 noticeContent 键应落 null");
        assertNull(vo.getCreateTime(), "缺 createTime 键应落 null");
        assertFalse(vo.getReadFlag(), "缺 readFlag 键按非真值处理为 false");
    }

    /**
     * M5：单行 null → 跳过该行不生成元素
     */
    @Test
    public void toHomeNoticeVoList_含null行_跳过null行()
    {
        List<Map<String, Object>> rows = new ArrayList<>();
        rows.add(buildHomeRow(1));
        rows.add(null);

        List<HomeNoticeVo> result = SysNoticeConverter.toHomeNoticeVoList(rows);

        assertEquals(1, result.size(), "null 行应被跳过，不得生成元素");
        assertEquals(Long.valueOf(9L), result.get(0).getNoticeId());
    }
}
