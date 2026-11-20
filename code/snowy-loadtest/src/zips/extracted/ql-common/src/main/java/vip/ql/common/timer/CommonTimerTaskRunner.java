/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.common.timer;

/**
 * 定时器执行者，定时器都要实现本接口，并需要把实现类加入到spring容器中
 *
 * @author xuyuxiang
 **/
public interface CommonTimerTaskRunner {

    /**
     * 任务执行的具体内容
     *
     * @author xuyuxiang
     * @date 2026/6/24 14:54
     **/
    void action(String extJson);
}
