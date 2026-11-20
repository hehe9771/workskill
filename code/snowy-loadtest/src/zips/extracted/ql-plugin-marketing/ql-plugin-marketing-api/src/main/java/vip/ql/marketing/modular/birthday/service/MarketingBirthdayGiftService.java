/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.marketing.modular.birthday.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.marketing.modular.birthday.entity.MarketingBirthdayGift;
import vip.ql.marketing.modular.birthday.param.*;

import java.util.List;

/**
 * 生日有礼Service
 *
 * @author lyq
 **/
public interface MarketingBirthdayGiftService extends IService<MarketingBirthdayGift> {

    Page<MarketingBirthdayGift> page(MarketingBirthdayGiftPageParam param);

    void add(MarketingBirthdayGiftAddParam param);

    void edit(MarketingBirthdayGiftEditParam param);

    void delete(List<MarketingBirthdayGiftIdParam> paramList);

    MarketingBirthdayGift detail(MarketingBirthdayGiftIdParam param);

    void changeStatus(MarketingBirthdayGiftChangeStatusParam param);

    MarketingBirthdayGift queryEntity(Long id);
}
