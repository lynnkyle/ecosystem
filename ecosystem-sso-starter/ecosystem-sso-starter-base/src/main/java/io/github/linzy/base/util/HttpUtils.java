package io.github.linzy.base.util;

import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.CollectionUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

public class HttpUtils {

    private static final Logger logger = LoggerFactory.getLogger(HttpUtils.class);
    private static final CloseableHttpClient httpClient;

    static {
        PoolingHttpClientConnectionManager manager = new PoolingHttpClientConnectionManager();
        manager.setMaxTotal(200);
        manager.setDefaultMaxPerRoute(50);

        RequestConfig requestConfig = RequestConfig.custom()
                .setSocketTimeout(5000)
                .setConnectTimeout(5000)
                .setConnectionRequestTimeout(3000)
                .build();

        httpClient = HttpClients.custom()
                .setConnectionManager(manager)
                .setDefaultRequestConfig(requestConfig)
                .disableAutomaticRetries()
                .evictExpiredConnections()
                .evictIdleConnections(30, TimeUnit.SECONDS)
                .build();
    }

    public static String get(String url) {
        return get(url, null);
    }

    public static String get(String url, Map<String, String> paramMap) {
        String result = null;
        String realUrl = url;
        HttpGet httpGet = null;
        CloseableHttpResponse response = null;
        try {
            if (!CollectionUtils.isEmpty(paramMap)) {
                List<NameValuePair> param = new ArrayList<>();
                for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                    param.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
                String paramStr = EntityUtils.toString(new UrlEncodedFormEntity(param, "UTF-8"));
                realUrl += "?" + paramStr;
            }
            httpGet = new HttpGet(realUrl);
            response = httpClient.execute(httpGet);
            if (response != null && response.getStatusLine().getStatusCode() == 200) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    result = EntityUtils.toString(entity, "UTF-8");
                    EntityUtils.consume(entity);
                }
            }
            logger.debug("http get url: {}, paramMap: {}, result: {}", url, JsonUtils.toString(paramMap), result);
            return result;
        } catch (Exception e) {
            logger.error("http get url: {}, paramMap: {}, result: {}", url, JsonUtils.toString(paramMap), result, e);
        } finally {
            if (httpGet != null) {
                httpGet.releaseConnection();
            }
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    logger.error("CloseableHttpResponse流关闭异常：", e);
                }
            }
        }
        return null;
    }

    public static String post(String url, Map<String, String> paramMap) {
        return post(url, paramMap, null);
    }

    public static String postHeader(String url, Map<String, String> headerMap) {
        return post(url, null, headerMap);
    }

    //  post请求仅支持application/x-www-form-urlencoded
    public static String post(String url, Map<String, String> paramMap, Map<String, String> headerMap) {
        String result = null;
        HttpPost httpPost = null;
        CloseableHttpResponse response = null;
        try {
            httpPost = new HttpPost(url);
            if (!CollectionUtils.isEmpty(paramMap)) {
                List<NameValuePair> formParam = new ArrayList<>();
                for (Map.Entry<String, String> entry : paramMap.entrySet()) {
                    formParam.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
                }
                httpPost.setEntity(new UrlEncodedFormEntity(formParam, "UTF-8"));
            }
            if (!CollectionUtils.isEmpty(headerMap)) {
                for (Map.Entry<String, String> entry : headerMap.entrySet()) {
                    httpPost.setHeader(entry.getKey(), entry.getValue());
                }
            }
            response = httpClient.execute(httpPost);
            HttpEntity entity = response.getEntity();
            if (entity != null && response.getStatusLine().getStatusCode() == 200) {
                result = EntityUtils.toString(entity, "UTF-8");
                EntityUtils.consume(entity);
            }
            logger.debug("http post url: {}, paramMap: {}, headerMap: {}, result: {}", url, JsonUtils.toString(paramMap), JsonUtils.toString(headerMap), result);
            return result;
        } catch (Exception e) {
            logger.error("http get url: {}, paramMap: {}, headerMap: {}, result: {}", url, JsonUtils.toString(paramMap), JsonUtils.toString(headerMap), result, e);
        } finally {
            if (httpPost != null) {
                httpPost.releaseConnection();
            }
            if (response != null) {
                try {
                    response.close();
                } catch (IOException e) {
                    logger.error("CloseableHttpResponse流关闭异常：", e);
                }
            }
        }
        return null;
    }

}
