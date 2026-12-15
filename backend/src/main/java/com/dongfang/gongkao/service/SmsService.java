package com.dongfang.gongkao.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Base64;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

/**
 * 短信发送服务。
 *
 * <p>默认是「演示模式」：不真正发短信，把验证码打到日志并回传给前端，方便本地与答辩演示。
 * 一旦在配置文件/环境变量里填好阿里云短信的 AccessKey、签名、模板，
 * {@code app.sms.enabled=true} 就会走阿里云短信 OpenAPI（REST 直接签名，不依赖 SDK）。</p>
 */
@Service
public class SmsService {

    private static final Logger log = LoggerFactory.getLogger(SmsService.class);

    private final boolean enabled;
    private final String accessKeyId;
    private final String accessKeySecret;
    private final String signName;
    private final String templateCode;
    private final String regionId;
    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    public SmsService(@Value("${app.sms.enabled:false}") boolean enabled,
                      @Value("${app.sms.access-key-id:}") String accessKeyId,
                      @Value("${app.sms.access-key-secret:}") String accessKeySecret,
                      @Value("${app.sms.sign-name:}") String signName,
                      @Value("${app.sms.template-code:}") String templateCode,
                      @Value("${app.sms.region-id:cn-hangzhou}") String regionId) {
        this.enabled = enabled;
        this.accessKeyId = accessKeyId;
        this.accessKeySecret = accessKeySecret;
        this.signName = signName;
        this.templateCode = templateCode;
        this.regionId = regionId;
    }

    /** 是否已接入真实短信通道 */
    public boolean isRealChannel() {
        return enabled && notBlank(accessKeyId) && notBlank(accessKeySecret)
                && notBlank(signName) && notBlank(templateCode);
    }

    /**
     * 发送登录验证码。
     *
     * @return true 表示已通过真实短信通道发出；false 表示演示模式（仅日志 + 回显）
     */
    public boolean sendLoginCode(String phone, String code) {
        if (!isRealChannel()) {
            log.info("[演示模式] 手机号 {} 的登录验证码：{}（未配置阿里云短信，验证码仅打印到日志）", phone, code);
            return false;
        }
        try {
            String body = callAliyunSendSms(phone, code);
            log.info("阿里云短信返回：{}", body);
            return body != null && body.contains("\"Code\":\"OK\"");
        } catch (Exception e) {
            log.warn("阿里云短信发送失败，降级为演示模式：{}", e.getMessage());
            return false;
        }
    }

    private String callAliyunSendSms(String phone, String code) throws Exception {
        Map<String, String> params = new TreeMap<>();
        params.put("AccessKeyId", accessKeyId);
        params.put("Action", "SendSms");
        params.put("Format", "JSON");
        params.put("PhoneNumbers", phone);
        params.put("RegionId", regionId);
        params.put("SignName", signName);
        params.put("SignatureMethod", "HMAC-SHA1");
        params.put("SignatureNonce", UUID.randomUUID().toString());
        params.put("SignatureVersion", "1.0");
        params.put("TemplateCode", templateCode);
        params.put("TemplateParam", "{\"code\":\"" + code + "\"}");
        params.put("Timestamp", ZonedDateTime.now(ZoneOffset.UTC)
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'")));
        params.put("Version", "2017-05-25");

        StringBuilder canonical = new StringBuilder();
        for (Map.Entry<String, String> e : params.entrySet()) {
            if (canonical.length() > 0) {
                canonical.append('&');
            }
            canonical.append(percentEncode(e.getKey())).append('=').append(percentEncode(e.getValue()));
        }
        String stringToSign = "GET&%2F&" + percentEncode(canonical.toString());
        Mac mac = Mac.getInstance("HmacSHA1");
        mac.init(new SecretKeySpec((accessKeySecret + "&").getBytes(StandardCharsets.UTF_8), "HmacSHA1"));
        String signature = Base64.getEncoder()
                .encodeToString(mac.doFinal(stringToSign.getBytes(StandardCharsets.UTF_8)));

        String url = "https://dysmsapi.aliyuncs.com/?Signature=" + percentEncode(signature)
                + "&" + canonical;
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        return response.body();
    }

    /** 阿里云要求的 RFC3986 编码：空格 %20、星号 %2A、波浪号保留 */
    private static String percentEncode(String value) {
        try {
            return URLEncoder.encode(value, StandardCharsets.UTF_8)
                    .replace("+", "%20")
                    .replace("*", "%2A")
                    .replace("%7E", "~");
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static boolean notBlank(String s) {
        return s != null && !s.isBlank();
    }
}
