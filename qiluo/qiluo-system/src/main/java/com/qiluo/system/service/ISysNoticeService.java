package com.qiluo.system.service;

import java.util.List;
import java.util.Map;
import com.qiluo.system.domain.dto.SysNoticeDto;
import com.qiluo.system.domain.query.SysNoticeQuery;
import com.qiluo.system.domain.vo.SysNoticeVo;

/**
 * 通知公告 服务层
 *
 * @author qiluo
 */
public interface ISysNoticeService
{
    /**
     * 查询公告信息
     *
     * @param noticeId 公告ID
     * @return 公告视图对象
     */
    public SysNoticeVo selectNoticeById(Long noticeId);

    /**
     * 查询公告列表
     *
     * @param query 公告查询条件
     * @return 公告视图集合
     */
    public List<SysNoticeVo> selectNoticeList(SysNoticeQuery query);

    /**
     * 首页公告列表（仅正常状态，携带当前用户已读标记）
     *
     * @param userId 用户ID
     * @param limit 最大条数
     * @return 公告集合
     */
    public List<Map<String, Object>> selectHomeNoticeList(Long userId, int limit);

    /**
     * 统计当前用户未读公告数
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int countUnread(Long userId);

    /**
     * 标记单条公告已读（幂等）
     *
     * @param userId 用户ID
     * @param noticeId 公告ID
     * @return 结果
     */
    public int markRead(Long userId, Long noticeId);

    /**
     * 全部已读
     *
     * @param userId 用户ID
     * @return 结果
     */
    public int markAllRead(Long userId);

    /**
     * 新增公告
     *
     * @param dto 公告数据传输对象
     * @return 结果
     */
    public int insertNotice(SysNoticeDto dto);

    /**
     * 修改公告
     *
     * @param dto 公告数据传输对象
     * @return 结果
     */
    public int updateNotice(SysNoticeDto dto);

    /**
     * 批量删除公告（同步清理已读记录）
     *
     * @param noticeIds 需要删除的公告ID
     * @return 结果
     */
    public int deleteNoticeByIds(Long[] noticeIds);
}
