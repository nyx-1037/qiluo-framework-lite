package com.qiluo.system.domain.converter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import com.github.pagehelper.Page;
import com.qiluo.system.domain.SysNotice;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.HomeNoticeVo;
import com.qiluo.system.domain.vo.SysNoticeVo;

/**
 * 通知公告对象转换器（Query/Dto 与 DO、Vo、首页视图之间的静态映射）
 *
 * @author qiluo
 */
public final class SysNoticeConverter
{
    private SysNoticeConverter()
    {
    }

    // 全静态方法，无 DI、无状态、无 Lombok

    /**
     * 查询对象转数据对象（仅映射列表查询条件字段）
     *
     * @param query 公告查询对象
     * @return 公告数据对象
     */
    public static SysNotice toEntity(SysNoticeQuery query)
    {
        if (query == null)
        {
            return null;
        }
        SysNotice notice = new SysNotice();
        notice.setNoticeTitle(query.getNoticeTitle());
        notice.setCreateBy(query.getCreateBy());
        notice.setNoticeType(query.getNoticeType());
        return notice;
    }

    /**
     * 数据传输对象转数据对象（新增/编辑入参全量字段映射）
     *
     * @param dto 公告数据传输对象
     * @return 公告数据对象
     */
    public static SysNotice toEntity(SysNoticeDto dto)
    {
        if (dto == null)
        {
            return null;
        }
        SysNotice notice = new SysNotice();
        notice.setNoticeId(dto.getNoticeId());
        notice.setNoticeTitle(dto.getNoticeTitle());
        notice.setNoticeType(dto.getNoticeType());
        notice.setNoticeContent(dto.getNoticeContent());
        notice.setStatus(dto.getStatus());
        notice.setRemark(dto.getRemark());
        notice.setCreateBy(dto.getCreateBy());
        notice.setUpdateBy(dto.getUpdateBy());
        return notice;
    }

    /**
     * 数据对象转视图对象（10 字段全量平铺）
     *
     * @param notice 公告数据对象
     * @return 公告视图对象
     */
    public static SysNoticeVo toVo(SysNotice notice)
    {
        if (notice == null)
        {
            return null;
        }
        SysNoticeVo vo = new SysNoticeVo();
        vo.setNoticeId(notice.getNoticeId());
        vo.setNoticeTitle(notice.getNoticeTitle());
        vo.setNoticeType(notice.getNoticeType());
        vo.setNoticeContent(notice.getNoticeContent());
        vo.setStatus(notice.getStatus());
        vo.setCreateBy(notice.getCreateBy());
        vo.setCreateTime(notice.getCreateTime());
        vo.setUpdateBy(notice.getUpdateBy());
        vo.setUpdateTime(notice.getUpdateTime());
        vo.setRemark(notice.getRemark());
        return vo;
    }

    /**
     * 数据对象列表批量转视图对象（PageHelper Page 元数据保留，分页单轨）
     *
     * @param notices 公告数据对象列表
     * @return 公告视图对象列表，入参为 Page 时返回携带元数据的 Page
     */
    public static List<SysNoticeVo> toVoList(List<SysNotice> notices)
    {
        if (notices == null)
        {
            return null;
        }
        List<SysNoticeVo> voList = new ArrayList<>(notices.size());
        for (SysNotice notice : notices)
        {
            voList.add(toVo(notice));
        }
        if (notices instanceof Page)
        {
            @SuppressWarnings("unchecked")
            Page<SysNotice> source = (Page<SysNotice>) notices;
            Page<SysNoticeVo> target = new Page<>(source.getPageNum(), source.getPageSize());
            target.setTotal(source.getTotal());
            target.setPages(source.getPages());
            target.setReasonable(source.getReasonable());
            target.setPageSizeZero(source.getPageSizeZero());
            for (SysNoticeVo vo : voList)
            {
                target.add(vo);
            }
            return target;
        }
        return voList;
    }

    /**
     * 冻结前台路径的 Map 行转首页视图对象（6 键定点读取，不增删键）
     *
     * @param rows 首页公告 Map 行列表
     * @return 首页公告视图对象列表
     */
    public static List<HomeNoticeVo> toHomeNoticeVoList(List<Map<String, Object>> rows)
    {
        if (rows == null)
        {
            return null;
        }
        List<HomeNoticeVo> voList = new ArrayList<>(rows.size());
        for (Map<String, Object> row : rows)
        {
            if (row == null)
            {
                continue;
            }
            HomeNoticeVo vo = new HomeNoticeVo();
            vo.setNoticeId(row.get("noticeId") instanceof Number n ? n.longValue() : null);
            vo.setNoticeTitle((String) row.get("noticeTitle"));
            vo.setNoticeType((String) row.get("noticeType"));
            vo.setNoticeContent((String) row.get("noticeContent"));
            vo.setCreateTime(row.get("createTime") instanceof Date d ? d : null);
            vo.setReadFlag(row.get("readFlag") instanceof Number n ? n.intValue() != 0 : Boolean.TRUE.equals(row.get("readFlag")));
            voList.add(vo);
        }
        return voList;
    }
}
