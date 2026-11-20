package vip.ql.member.modular.log.support;

import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

/**
 * 会员资产流水按发生时间落到物理月表。
 */
@Component
public class MemberLogMonthRouter {

    private final MemberLogArchiveSupport archiveSupport;

    public MemberLogMonthRouter(MemberLogArchiveSupport archiveSupport) {
        this.archiveSupport = archiveSupport;
    }

    public String monthTable(String baseTable, Date createTime) {
        return archiveSupport.archiveTable(baseTable, monthOf(createTime));
    }

    public List<String> idempotentTables(String baseTable, Date createTime) {
        LocalDate month = monthOf(createTime);
        return List.of(
                archiveSupport.archiveTable(baseTable, month),
                archiveSupport.archiveTable(baseTable, month.minusMonths(1)));
    }

    private static LocalDate monthOf(Date createTime) {
        return createTime.toInstant().atZone(ZoneId.systemDefault()).toLocalDate().withDayOfMonth(1);
    }
}
