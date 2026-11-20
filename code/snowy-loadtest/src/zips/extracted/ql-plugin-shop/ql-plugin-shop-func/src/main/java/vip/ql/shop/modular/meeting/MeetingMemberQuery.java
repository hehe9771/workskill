/**
 * 青蓝集团3.0系统开发 **/
package vip.ql.shop.modular.meeting;

/**
 * 用户编码校验只用 CID。keyword 与 cid 相同，不带手机号或账号。
 */
public record MeetingMemberQuery(int cid, String keyword) {
}
