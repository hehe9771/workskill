/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.biz.modular.dict.service;

import cn.hutool.core.lang.tree.Tree;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import vip.ql.biz.modular.dict.entity.BizDict;
import vip.ql.biz.modular.dict.param.BizDictEditParam;
import vip.ql.biz.modular.dict.param.BizDictPageParam;
import vip.ql.biz.modular.dict.result.BizDictDetailResult;

import java.util.List;

/**
 * 业务字典Service接口
 *
 * @author xuyuxiang
 **/
public interface BizDictService extends IService<BizDict> {

    /**
     * 获取业务字典分页
     *
     * @author xuyuxiang
     * @date 2026/8/19 10:30
     */
    Page<BizDict> page(BizDictPageParam bizDictPageParam);

    /**
     * 获取业务字典树
     *
     * @author xuyuxiang
     * @date 2026/8/24 18:24
     */
    List<Tree<String>> tree();

    /**
     * 获取所有字典树
     *
     * @author xuyuxiang
     * @date 2026/6/5 14:51
     */
    List<Tree<String>> treeAll();

    /**
     * 编辑业务字典
     *
     * @author xuyuxiang
     * @date 2026/8/15 10:15
     */
    void edit(BizDictEditParam bizDictEditParam);

    /**
     * 获取业务字典详情（含 extJson 与上级字典值）
     */
    BizDictDetailResult detail(String id);

    /**
     * 获取业务字典详情
     *
     * @author xuyuxiang
     * @date 2026/8/31 18:51
     */
    BizDict queryEntity(String id);
}
