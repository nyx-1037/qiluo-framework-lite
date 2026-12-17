package com.qiluo.system.domain.vo;

import java.util.Date;

/**
 * 首页通知公告视图对象（首页公告展示出参）
 *
 * @author qiluo
 */
public class HomeNoticeVo
{
    /** 公告ID */
    private Long noticeId;

    /** 公告标题 */
    private String noticeTitle;

    /** 公告类型（1通知 2公告） */
    private String noticeType;

    /** 公告内容 */
    private String noticeContent;

    /** 创建时间（不挂 @JsonFormat：与改造前首页同为 Jackson 默认序列化形态，生产 ISO-8601 / 裸 ObjectMapper 下为毫秒数字） */
    private Date createTime;

    /** 已读标记 */
    private Boolean readFlag;

    public Long getNoticeId()
    {
        return noticeId;
    }

    public void setNoticeId(Long noticeId)
    {
        this.noticeId = noticeId;
    }

    public String getNoticeTitle()
    {
        return noticeTitle;
    }

    public void setNoticeTitle(String noticeTitle)
    {
        this.noticeTitle = noticeTitle;
    }

    public String getNoticeType()
    {
        return noticeType;
    }

    public void setNoticeType(String noticeType)
    {
        this.noticeType = noticeType;
    }

    public String getNoticeContent()
    {
        return noticeContent;
    }

    public void setNoticeContent(String noticeContent)
    {
        this.noticeContent = noticeContent;
    }

    public Date getCreateTime()
    {
        return createTime;
    }

    public void setCreateTime(Date createTime)
    {
        this.createTime = createTime;
    }

    public Boolean getReadFlag()
    {
        return readFlag;
    }

    public void setReadFlag(Boolean readFlag)
    {
        this.readFlag = readFlag;
    }
}
