package com.railcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.railcare.common.BizException;
import com.railcare.common.JwtUtil;
import com.railcare.entity.StaffUser;
import com.railcare.mapper.StaffUserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final StaffUserMapper staffMapper;
    private final JwtUtil jwtUtil;

    @Value("${app.wx.appid:}")
    private String appid;

    @Value("${app.wx.secret:}")
    private String secret;

    public Map<String, Object> staffLogin(String username, String password) {
        StaffUser u = staffMapper.selectOne(
                new LambdaQueryWrapper<StaffUser>().eq(StaffUser::getUsername, username));
        if (u == null || !new BCryptPasswordEncoder().matches(password, u.getPassword())) {
            throw new BizException("账号或密码错误");
        }
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("token", jwtUtil.create(username, u.getRole()));
        m.put("name", u.getRealName());
        m.put("role", u.getRole());
        return m;
    }

    public Map<String, Object> familyLogin(String code, String phone) {
        String openid = resolveOpenid(code, phone);
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("token", jwtUtil.create(openid, "FAMILY"));
        m.put("openid", openid);
        return m;
    }

    /** 配置了微信 AppID 就走 code2session，否则用手机号生成 mock openid */
    private String resolveOpenid(String code, String phone) {
        if (!appid.isBlank() && code != null && !code.isBlank()) {
            try {
                String url = "https://api.weixin.qq.com/sns/jscode2session?appid=" + appid
                        + "&secret=" + secret + "&js_code=" + code + "&grant_type=authorization_code";
                HttpClient client = HttpClient.newHttpClient();
                HttpResponse<String> resp = client.send(
                        HttpRequest.newBuilder(URI.create(url)).GET().build(),
                        HttpResponse.BodyHandlers.ofString());
                String body = resp.body();
                int i = body.indexOf("\"openid\":\"");
                if (i > 0) {
                    return body.substring(i + 10, body.indexOf('"', i + 10));
                }
            } catch (Exception ignored) {
                // 网络异常时降级到 mock
            }
        }
        String seed = phone != null && !phone.isBlank() ? phone : code;
        if (seed == null || seed.isBlank()) {
            throw new BizException("缺少 code 或手机号");
        }
        return "mock_" + md5(seed).substring(0, 16);
    }

    private String md5(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(s.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (Exception e) {
            throw new BizException("登录失败");
        }
    }
}
