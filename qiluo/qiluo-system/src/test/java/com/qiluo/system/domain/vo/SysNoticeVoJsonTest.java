package com.qiluo.system.domain.vo;

import java.sql.Timestamp;
import java.util.HashSet;
import java.util.Set;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import com.qiluo.system.domain.SysNotice;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 通知公告视图对象 JSON 序列化测试（波次 1）
 *
 * <p>为什么存在：锁定 DO↔Vo 的 JSON 键集等价门禁——同值 twin 实例经 Jackson
 * 序列化后键集必须一致（改造前后对外 JSON 契约不变，ADR-06 超集原则以"键集相等"满足）；
 * createTime 在 SysNoticeVo 侧由自带 @JsonFormat 保持日期时间形态；HomeNoticeVo
 * 不挂 @JsonFormat，createTime 保持毫秒时间戳数字形态（ADR-09，与改造前 HashMap
 * 路径的现行形态一致）。纯 Jackson 断言，无 Spring 上下文。</p>
 *
 * @author qiluo
 */
public class SysNoticeVoJsonTest
{
    /** 10 键基线（SysNotice DO 现行 JSON 可见键集，与 T2 基线形态一致） */
    private static final Set<String> JSON_KEY_BASELINE = Set.of(
            "noticeId", "noticeTitle", "noticeType", "noticeContent", "status",
            "createBy", "createTime", "updateBy", "updateTime", "remark");

    /** 首页公告行键集（SysNoticeMapper.xml 列别名 6 键） */
    private static final Set<String> HOME_NOTICE_KEY_BASELINE = Set.of(
            "noticeId", "noticeTitle", "noticeType", "noticeContent", "createTime", "readFlag");

    /** 与 @JsonFormat pattern 逐字一致的日期时间形态 */
    private static final String DATETIME_FORM_REGEX = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

    /**
     * 构造全字段 DO 实例（形态与 T2 基线一致：searchValue 赋值钉死 @JsonIgnore，params 保持 null）
     */
    private SysNotice buildTwinNotice()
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
     * 构造与 DO 同值的 twin 视图实例
     */
    private SysNoticeVo buildTwinVo()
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
        vo.setRemark("全字段基线实例");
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
     * 同值 twin 实例：Vo 序列化键集 == DO 序列化键集 == 10 键基线
     *
     * <p>DO 侧键集基线由波次 0 的 T2 钉死；本断言在此之上加一道 Vo 侧等价门禁——
     * 管理端 list/getInfo 的对外 JSON 键集与改造前逐键一致。</p>
     */
    @Test
    public void serialize_同值twin实例_Vo键集等于DO键集等于10键基线()
    {
        ObjectMapper mapper = new ObjectMapper();
        Set<String> doKeys = fieldNamesOf(mapper.valueToTree(buildTwinNotice()));
        Set<String> voKeys = fieldNamesOf(mapper.valueToTree(buildTwinVo()));

        assertEquals(doKeys, voKeys, "Vo 序列化键集必须与同值 DO 一致，否则管理端 JSON 契约已变");
        assertEquals(JSON_KEY_BASELINE, voKeys, "Vo 序列化键集必须恰为 10 键基线");
    }

    /**
     * 全字段 Vo 实例：createTime 形如 yyyy-MM-dd HH:mm:ss（Vo 自带 @JsonFormat，与 DO 侧形态一致）
     *
     * <p>只断言形态不断言具体值：@JsonFormat 只声明 pattern，时区取序列化器缺省，
     * 具体数值随环境时区平移属正常行为，形态才是被注解钉死的契约。</p>
     */
    @Test
    public void serialize_全字段视图实例_createTime为日期时间形态()
    {
        ObjectMapper mapper = new ObjectMapper();
        JsonNode root = mapper.valueToTree(buildTwinVo());
        String createTime = root.get("createTime").asText();

        assertTrue(createTime.matches(DATETIME_FORM_REGEX),
                "Vo createTime 应形如 yyyy-MM-dd HH:mm:ss，实际为：" + createTime);
    }

    /**
     * 全字段首页视图实例：键集恰为 6 键，createTime 为毫秒时间戳数字形态（ADR-09）
     */
    @Test
    public void serialize_全字段首页视图_键集等于6键且createTime为毫秒数字形态()
    {
        HomeNoticeVo vo = new HomeNoticeVo();
        vo.setNoticeId(9L);
        vo.setNoticeTitle("升级公告");
        vo.setNoticeType("2");
        vo.setNoticeContent("系统将于近期升级");
        vo.setCreateTime(Timestamp.valueOf("2026-11-22 08:30:00"));
        vo.setReadFlag(Boolean.TRUE);

        JsonNode root = new ObjectMapper().valueToTree(vo);

        assertEquals(HOME_NOTICE_KEY_BASELINE, fieldNamesOf(root), "首页视图键集必须恰为 6 键");
        assertTrue(root.get("createTime").isNumber(),
                "HomeNoticeVo 不挂 @JsonFormat，createTime 应保持毫秒时间戳数字形态");
        assertEquals(Timestamp.valueOf("2026-11-22 08:30:00").getTime(), root.get("createTime").asLong(),
                "毫秒值应等于 Date 的 epoch 毫秒");
    }
}
