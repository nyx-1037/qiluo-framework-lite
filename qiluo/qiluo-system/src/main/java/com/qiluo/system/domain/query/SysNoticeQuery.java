package com.qiluo.system.domain.query;

/**
 * 通知公告查询对象（列表查询入参）
 *
 * @author qiluo
 */
public class SysNoticeQuery
{
    /** 公告标题 */
    private String noticeTitle;

    /** 创建者 */
    private String createBy;

    /** 公告类型（1通知 2公告） */
    private String noticeType;

    public String getNoticeTitle()
    {
        return noticeTitle;
    }

    public void setNoticeTitle(String noticeTitle)
    {
        this.noticeTitle = noticeTitle;
    }

    public String getCreateBy()
    {
        return createBy;
    }

    public void setCreateBy(String createBy)
    {
        this.createBy = createBy;
    }

    public String getNoticeType()
    {
        return noticeType;
    }

    public void setNoticeType(String noticeType)
    {
        this.noticeType = noticeType;
    }
}
