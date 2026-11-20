package vip.ql.member.modular.advertise;

import cn.hutool.json.*;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.core.env.Environment;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import vip.ql.common.auth.InnerFeignAuthSupport;
import vip.ql.common.consts.AppConstant;
import vip.ql.common.exception.CommonException;
import vip.ql.member.api.MemberPointsApi;
import vip.ql.member.modular.user.service.MemberUserExtService;
import vip.ql.ten.core.context.TenContextHolder;
import java.math.*;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.*;

/** Runs in member-app: receipt and member ledger share one local transaction/data source. */
@RestController
@RequestMapping("/feign/advertiseSupport")
@RequiredArgsConstructor
public class AdvertiseSupportController {
    private final JdbcTemplate jdbc;
    private final MemberPointsApi points;
    private final MemberUserExtService members;
    private final HttpServletRequest request;
    private final Environment environment;
    private String tenant(Map<String,Object> in) {
        String token=request.getHeader(AppConstant.INNER_FEIGN_TOKEN_HEADER);
        if(environment.getProperty("QL_INNER_FEIGN_TOKEN","").isBlank()||token==null)throw new CommonException("INTERNAL_AUTH_REQUIRED");
        InnerFeignAuthSupport.requireValid(token);String tenant=request.getHeader("X-Ad-Tenant");
        if(tenant==null||tenant.isBlank()||!tenant.equals(String.valueOf(in.get("tenantId"))))throw new CommonException("TENANT_MISMATCH");
        return tenant;
    }
    @PostMapping("/reward/query")
    public Map<String,Object> query(@RequestBody Map<String,Object> in) {
        String tenant=tenant(in),biz=String.valueOf(in.get("bizNo"));
        var result=jdbc.queryForList("SELECT status,flow_id FROM advertise_support_receipt WHERE tenant_id=? AND biz_no=?",tenant,biz);
        return result.isEmpty()?Map.of("status","NOT_FOUND"):Map.of("status",result.get(0).get("status"),"flowId",String.valueOf(result.get(0).get("flow_id")));
    }
    @PostMapping("/reward/credit")
    @Transactional(rollbackFor=Exception.class)
    public Map<String,Object> credit(@RequestBody Map<String,Object> in) {
        String tenant=tenant(in),previous=TenContextHolder.get();TenContextHolder.put(tenant);
        try {
            String biz=String.valueOf(in.get("bizNo")),asset=String.valueOf(in.get("assetType")),receiver=String.valueOf(in.get("receiverId")),scene=String.valueOf(in.get("scene"));
            if(!biz.matches("AD[0-9]+:(POINTS|BALANCE)")||!Set.of("AD_TASK","AD_ITEM","AD_EXTRA").contains(scene)||!"MEMBER".equals(in.get("receiverType"))||!asset.equals(in.get("assetCode")))throw new CommonException("CREDIT_CONTRACT_INVALID");
            if(!Set.of("POINTS","BALANCE").contains(asset))throw new CommonException("ASSET_MAPPING_NOT_READY");
            BigDecimal amount;
            try{amount=new BigDecimal(String.valueOf(in.get("amount"))).setScale("BALANCE".equals(asset)?2:0,RoundingMode.UNNECESSARY);}catch(Exception e){throw new CommonException("INVALID_AMOUNT_PRECISION");}
            if(amount.signum()<=0||amount.compareTo(new BigDecimal("999999999"))>0)throw new CommonException("INVALID_AMOUNT");
            String digest=hash(String.join("|",tenant,biz,receiver,"MEMBER",asset,amount.toPlainString(),scene));
            var existing=jdbc.queryForList("SELECT request_digest,flow_id,status FROM advertise_support_receipt WHERE tenant_id=? AND biz_no=? FOR UPDATE",tenant,biz);
            if(!existing.isEmpty()) {
                if(!digest.equals(existing.get(0).get("request_digest")))throw new CommonException("IDEMPOTENCY_CONFLICT");
                return Map.of("status",existing.get(0).get("status"),"flowId",String.valueOf(existing.get(0).get("flow_id")));
            }
            var user=jdbc.queryForList("SELECT ID FROM client_user WHERE TENANT_ID=? AND ID=? AND DELETE_FLAG='NOT_DELETE' AND USER_STATUS='ENABLE' FOR UPDATE",tenant,receiver);
            if(user.isEmpty())throw new CommonException("MEMBER_UNAVAILABLE");
            String receipt=IdWorker.getIdStr();
            jdbc.update("INSERT INTO advertise_support_receipt (id,tenant_id,biz_no,request_digest,status,create_time,update_time,delete_flag,version) VALUES (?,?,?,?, 'PROCESSING',UTC_TIMESTAMP(3),UTC_TIMESTAMP(3),'NOT_DELETE',0)",receipt,tenant,biz,digest);
            Long userId=Long.valueOf(receiver);members.ensureExt(userId,tenant);
            String flow;
            if("POINTS".equals(asset)) {
                points.creditPoints(userId,amount.intValueExact(),scene,null,null,biz,"广告福利奖励");
                flow=String.valueOf(jdbc.queryForObject("SELECT id FROM member_points_log WHERE tenant_id=? AND user_id=? AND scene=? AND biz_id=? ORDER BY id DESC LIMIT 1",Long.class,tenant,userId,scene,biz));
            } else {
                members.creditBalancePlain(userId,amount,scene,null,biz,"广告福利奖励 "+biz);
                flow=String.valueOf(jdbc.queryForObject("SELECT id FROM member_balance_log WHERE tenant_id=? AND user_id=? AND scene=? AND order_no=? ORDER BY id DESC LIMIT 1",Long.class,tenant,userId,scene,biz));
            }
            jdbc.update("UPDATE advertise_support_receipt SET status='SUCCEEDED',flow_id=?,update_time=UTC_TIMESTAMP(3) WHERE tenant_id=? AND biz_no=?",flow,tenant,biz);
            return Map.of("status","SUCCEEDED","flowId",flow);
        } finally {if(previous==null)TenContextHolder.remove();else TenContextHolder.put(previous);}
    }
    @PostMapping("/member/relationSnapshot")
    public Map<String,Object> relations(@RequestBody Map<String,Object> in){tenant(in);return Map.of("supported",false,"reason","COMMISSION_RELATION_MAPPING_PENDING","receivers",List.of());}
    @PostMapping("/member/tagOptions")
    public Map<String,Object> tags(@RequestBody Map<String,Object> in){tenant(in);return Map.of("supported",false,"reason","TAG_MAPPING_NOT_READY","records",List.of());}
    @PostMapping("/member/tagBind")
    public Map<String,Object> bind(@RequestBody Map<String,Object> in){tenant(in);throw new CommonException("TAG_MAPPING_NOT_READY");}
    private static String hash(String value){try{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));}catch(Exception e){throw new IllegalStateException(e);}}
}
