/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.listener;

import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;

import java.util.List;

/**
 * 通用数据变化侦听器，你可以实现该侦听器接口，在数据新增、更新、删除时进行一些AOP操作
 *
 * @author xuyuxiang
 **/
public interface CommonDataChangeListener {

    /**
     * 执行添加，ID
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataId 被添加的数据ID
     * @author 每天一点
     * @date 2026/8/1 14:21
     **/
    void doAddWithDataId(String dataType, String dataId);

    /**
     * 执行添加，ID集合
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataIdList 被添加的数据ID集合
     * @author xuyuxiang
     * @date 2026/7/31 17:00
     **/
    void doAddWithDataIdList(String dataType, List<String> dataIdList);

    /**
     * 执行添加，数据
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param jsonObject 被添加的数据
     * @author 每天一点
     * @date 2026/6/14 12:00
     **/
    void doAddWithData(String dataType, JSONObject jsonObject);

    /**
     * 执行添加，数据集合
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param jsonArray 被添加的数据集合
     * @author xuyuxiang
     * @date 2026/6/7 18:15
     **/
    void doAddWithDataList(String dataType, JSONArray jsonArray);

    /**
     * 执行更新，ID
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataId 被更新的数据ID
     * @author xuyuxiang
     * @date 2026/7/8 12:42
     **/
    void doUpdateWithDataId(String dataType, String dataId);

    /**
     * 执行更新，ID集合
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataIdList 被更新的数据ID集合
     * @author xuyuxiang
     * @date 2026/8/27 12:12
     **/
    void doUpdateWithDataIdList(String dataType, List<String> dataIdList);

    /**
     * 执行更新，数据
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param jsonObject 被更新的数据
     * @author xuyuxiang
     * @date 2026/8/14 15:18
     **/
    void doUpdateWithData(String dataType, JSONObject jsonObject);

    /**
     * 执行更新，数据集合
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param jsonArray 被更新的数据集合
     * @author xuyuxiang
     * @date 2026/8/11 14:36
     **/
    void doUpdateWithDataList(String dataType, JSONArray jsonArray);

    /**
     * 执行删除，ID
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataId 被删除的数据ID
     * @author xuyuxiang
     * @date 2026/7/4 14:15
     **/
    void doDeleteWithDataId(String dataType, String dataId);

    /**
     * 执行删除，ID集合
     *
     * @param dataType 数据类型，如USER、ORG，自行定义
     * @param dataIdList 被删除的数据ID集合
     * @author xuyuxiang
     * @date 2026/8/14 12:15
     **/
    void doDeleteWithDataIdList(String dataType, List<String> dataIdList);
}
