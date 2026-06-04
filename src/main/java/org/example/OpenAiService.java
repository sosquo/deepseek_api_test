package org.example;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * OpenAiService接口测试
 * API文档：https://api-docs.deepseek.com/zh-cn/api/create-chat-completion
 */
public class OpenAiService {
    private static final String DEEPSEEK_API_URL = "https://api.deepseek.com/v1/chat/completions";
    private static final String API_KEY = System.getenv("DEEPSEEK_API_KEY");; // 替换为你的真实KEY
    private static final String MODEL = "deepseek-v4-flash";

    public String getTravelAdvice() throws Exception {
        // 构造 Prompt，向 AI 提问
        String city = "厦门";
        String temperature = "26";
        String weather = "晴天";
        String prompt = String.format(
                "你是一个出行规划助手。根据以下%s的天气信息，给出简洁的出行建议（3-4句话）。 " +
                        "- 温度：%s°C " +
                        "- 天气情况：%s " +
                        "- 湿度：84%%" +
                        "请回答结构包含：穿着建议、是否适合户外活动、特殊注意事项等。",
                city, temperature, weather);

        // 构造请求体
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", MODEL);
//        requestBody.set("temperature", 0.7);

        JSONArray messages = new JSONArray();
        JSONObject userMessage = new JSONObject();
        userMessage.set("role", "user");
        userMessage.set("content", prompt);
        messages.add(userMessage);

        requestBody.set("messages", messages);

        // 发送HTTP请求
        String responseBody = HttpRequest.post(DEEPSEEK_API_URL)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .timeout(30000) // 30秒超时
                .body(requestBody.toString())
                .execute()
                .body();

        // 解析响应
        JSONObject responseJson = JSONUtil.parseObj(responseBody);
        return responseJson.getJSONArray("choices")
                .getJSONObject(0)
                .getJSONObject("message")
                .getStr("content");
    }


    public static void main(String[] args) {
        OpenAiService service = new OpenAiService();

        try {
            System.out.println("正在向DeepSeek API请求出行建议...");
            System.out.println("========================================");

            String advice = service.getTravelAdvice();

            System.out.println("出行建议：");
            System.out.println(advice);
            System.out.println("========================================");
            System.out.println("请求成功完成！");

        } catch (Exception e) {
            System.err.println("请求失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

}