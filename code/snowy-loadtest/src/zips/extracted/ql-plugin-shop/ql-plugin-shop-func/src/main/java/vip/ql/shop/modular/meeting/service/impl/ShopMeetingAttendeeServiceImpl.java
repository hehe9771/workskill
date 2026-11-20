/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting.service.impl;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import vip.ql.auth.core.util.StpLoginUserUtil;
import vip.ql.common.exception.CommonException;
import vip.ql.common.page.CommonPageRequest;
import vip.ql.common.util.CommonCryptogramUtil;
import vip.ql.common.util.CommonDownloadUtil;
import vip.ql.common.util.CommonResponseUtil;
import vip.ql.shop.modular.meeting.MeetingAttendeeExport;
import vip.ql.shop.modular.meeting.entity.ShopMeetingAttendee;
import vip.ql.shop.modular.meeting.mapper.ShopMeetingAttendeeMapper;
import vip.ql.shop.modular.meeting.param.ShopMeetingAttendeePageParam;
import vip.ql.shop.modular.meeting.result.ShopMeetingAttendeeRow;
import vip.ql.shop.modular.meeting.service.ShopMeetingAttendeeService;

import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

/**
 * 已确认报名里仍占用名额的参会人。电话按明文加密后等值匹配。
 **/
@Slf4j
@Service
public class ShopMeetingAttendeeServiceImpl extends ServiceImpl<ShopMeetingAttendeeMapper, ShopMeetingAttendee>
        implements ShopMeetingAttendeeService {

    @Override
    public Page<ShopMeetingAttendeeRow> page(ShopMeetingAttendeePageParam pageParam) {
        Long meetingId = requireMeetingId(pageParam == null ? null : pageParam.getMeetingId());
        if (noDataScope()) {
            return new Page<>();
        }
        Integer userCode = parseUserCode(pageParam.getUserCode());
        if (userCode != null && userCode < 0) {
            return new Page<>();
        }
        Page<ShopMeetingAttendeeRow> result = baseMapper.selectConfirmedPage(CommonPageRequest.defaultPage(),
                meetingId, userCode, phoneCipher(pageParam.getPhone()));
        result.getRecords().forEach(this::present);
        return result;
    }

    @Override
    public void export(Long meetingId, HttpServletResponse response) throws IOException {
        File tempFile = null;
        try {
            List<ShopMeetingAttendeeRow> dataList;
            if (meetingId == null) {
                throw new CommonException("会议id不能为空");
            }
            if (noDataScope()) {
                dataList = Collections.emptyList();
            } else {
                dataList = baseMapper.selectConfirmedList(meetingId);
                dataList.forEach(this::present);
            }
            String fileName = "参会人_" + DateUtil.format(DateTime.now(), DatePattern.PURE_DATETIME_PATTERN) + ".xlsx";
            tempFile = FileUtil.file(FileUtil.getTmpDir() + FileUtil.FILE_SEPARATOR + fileName);
            EasyExcel.write(tempFile.getPath(), ShopMeetingAttendeeRow.class).sheet("参会人").doWrite(dataList);
            CommonDownloadUtil.download(tempFile, response);
        } catch (Exception e) {
            log.error(">>> 参会人导出失败：", e);
            CommonResponseUtil.renderError(response, "参会人导出失败");
        } finally {
            FileUtil.del(tempFile);
        }
    }

    private void present(ShopMeetingAttendeeRow row) {
        String label = MeetingAttendeeExport.genderLabel(row.getGender());
        row.setGender(StrUtil.isBlank(label) ? null : label);
    }

    private Long requireMeetingId(Long meetingId) {
        if (meetingId == null) {
            throw new CommonException("会议id不能为空");
        }
        return meetingId;
    }

    /**
     * 空表示不按用户编码过滤。无法当成整数的编码返回 -1，调用方给出空页。
     */
    private Integer parseUserCode(String raw) {
        if (StrUtil.isBlank(raw)) {
            return null;
        }
        String text = raw.trim();
        if (!text.matches("\\d{1,9}")) {
            return -1;
        }
        return Integer.valueOf(text);
    }

    private String phoneCipher(String phone) {
        if (StrUtil.isBlank(phone)) {
            return null;
        }
        return CommonCryptogramUtil.doSm4CbcEncrypt(phone.trim());
    }

    private boolean noDataScope() {
        List<String> loginUserDataScope = StpLoginUserUtil.getLoginUserDataScope();
        return loginUserDataScope != null && loginUserDataScope.isEmpty();
    }
}
