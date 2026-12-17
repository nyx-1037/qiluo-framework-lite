package com.qiluo.system.domain;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通知公告 DO JSON 序列化基线测试（波次 0 characterization）
 *
 * <p>为什么存在：N3 领域模型改造前，对现行 SysNotice DO 的 Jackson 序列化契约做行为固化——
 * 全字段实例序列化后的 JSON 键集必须恰等于 10 键基线（searchValue 经 @JsonIgnore、
 * params 经 @JsonInclude(NON_EMPTY) 本就不可见），createTime 必须形如 yyyy-MM-dd HH:mm:ss。
 * DO 在改造中永不删除且校验注解保留，因此本测试源码跨改造零修改，两态复跑皆须全绿，
 * 作为行为等价性证明的第一道防线。</p>
 *
 * @author qiluo
 */
public class SysNoticeDoJsonBaselineTest
{
    /** 现行 JSON 契约 10 键基线（SysNotice 5 业务字段 + BaseEntity 5 审计字段） */
    private static final Set<String> JSON_KEY_BASELINE = Set.of(
            "noticeId", "noticeTitle", "noticeType", "noticeContent", "status",
            "createBy", "createTime", "updateBy", "updateTime", "remark");

    /** 与 BaseEntity createTime 的 @JsonFormat 逐字一致的日期时间形态 */
    private static final String DATETIME_FORM_REGEX = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

    /**
     * 构造全字段 DO 实例，模拟生产 mapper 装载后的状态：
     * 10 个业务/审计字段全部赋值；searchValue 赋值（@JsonIgnore 无条件隐藏，用于钉死该注解）；
     * params 保持 null 不赋值——生产 DO 从 mapper 装载时即为 null，BaseEntity.getParams()
     * 惰性分配出的空 Map 经 @JsonInclude(NON_EMPTY) 被排除，这正是现行 10 键不可见的成因。
     */
    private SysNotice buildFullNotice()
    {
        SysNotice notice = new SysNotice();
        notice.setNoticeId(1L);
        notice.setNoticeTitle("系统维护公告");
        notice.setNoticeType("1");
        notice.setNoticeContent("今晚 22:00-24:00 系统维护，请提前保存工作内容");
        notice.setStatus("0");
        notice.setSearchValue("搜索值不应出现在JSON中");
        notice.setCreateBy("admin");
        notice.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));
        notice.setUpdateBy("qiluo");
        notice.setUpdateTime(Timestamp.valueOf("2026-11-22 09:00:00"));
        notice.setRemark("全字段基线实例");
        return notice;
    }

    /**
     * 全字段 DO 经 Jackson 序列化 → JSON 键集恰等于 10 键基线
     */
    @Test
    public void serialize_全字段实例_键集等于10键基线()
    {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.valueToTree(buildFullNotice());
        Set<String> actualKeys = new HashSet<>();
        root.fieldNames().forEachRemaining(actualKeys::add);
        assertEquals(JSON_KEY_BASELINE, actualKeys,
                "DO JSON 键集偏离 10 键基线，现行前端契约已被破坏");
    }

    /**
     * 全字段 DO 经 Jackson 序列化 → createTime 形如 yyyy-MM-dd HH:mm:ss
     *
     * <p>只断言形态不断言具体值：@JsonFormat 只声明 pattern，时区取序列化器缺省，
     * 具体数值随环境时区平移属正常行为，形态才是被 @JsonFormat 钉死的契约。</p>
     */
    @Test
    public void serialize_全字段实例_createTime为日期时间形态()
    {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.valueToTree(buildFullNotice());
        String createTime = root.get("createTime").asText();
        assertTrue(createTime.matches(DATETIME_FORM_REGEX),
                "createTime 应形如 yyyy-MM-dd HH:mm:ss，实际为：" + createTime);
    }
}
