package com.qiluo.system.service.impl;

import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.qiluo.system.domain.SysNotice;
import com.qiluo.system.domain.converter.SysNoticeConverter;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.SysNoticeVo;
import com.qiluo.system.mapper.SysNoticeMapper;
import com.qiluo.system.mapper.SysNoticeReadMapper;
import com.qiluo.system.service.ISysNoticeService;

/**
 * 通知公告 服务层处理
 *
 * @author qiluo
 */
@Service
public class SysNoticeServiceImpl implements ISysNoticeService
{
    @Autowired
    private SysNoticeMapper noticeMapper;

    @Autowired
    private SysNoticeReadMapper noticeReadMapper;

    @Override
    public SysNoticeVo selectNoticeById(Long noticeId)
    {
        return SysNoticeConverter.toVo(noticeMapper.selectNoticeById(noticeId));
    }

    @Override
    public List<SysNoticeVo> selectNoticeList(SysNoticeQuery query)
    {
        return SysNoticeConverter.toVoList(noticeMapper.selectNoticeList(SysNoticeConverter.toEntity(query)));
    }

    @Override
    public List<Map<String, Object>> selectHomeNoticeList(Long userId, int limit)
    {
        return noticeMapper.selectHomeNoticeList(userId, limit);
    }

    @Override
    public int countUnread(Long userId)
    {
        return noticeReadMapper.countUnread(userId);
    }

    @Override
    public int markRead(Long userId, Long noticeId)
    {
        return noticeReadMapper.insertNoticeRead(noticeId, userId);
    }

    @Override
    public int markAllRead(Long userId)
    {
        return noticeReadMapper.insertNoticeReadAll(userId);
    }

    @Override
    public int insertNotice(SysNoticeDto dto)
    {
        return noticeMapper.insertNotice(SysNoticeConverter.toEntity(dto));
    }

    @Override
    public int updateNotice(SysNoticeDto dto)
    {
        return noticeMapper.updateNotice(SysNoticeConverter.toEntity(dto));
    }

    /**
     * 批量删除公告并同步清理已读记录（两表同事务，防止孤儿已读数据）
     */
    @Override
    @Transactional
    public int deleteNoticeByIds(Long[] noticeIds)
    {
        noticeMapper.deleteNoticeReadByNoticeIds(noticeIds);
        return noticeMapper.deleteNoticeByIds(noticeIds);
    }
}
