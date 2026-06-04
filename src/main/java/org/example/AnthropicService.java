package org.example;

import cn.hutool.http.HttpRequest;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

/**
 * Anthropic接口测试
 * API文档：https://api-docs.deepseek.com/zh-cn/guides/anthropic_api
 */
public class AnthropicService {

    // Anthropic 兼容端点（注意路径不同）
    private static final String ANTHROPIC_API_URL = "https://api.deepseek.com/anthropic/v1/messages";
    private static final String API_KEY = System.getenv("DEEPSEEK_API_KEY"); // 替换为你的真实KEY; // 替换为你的真实KEY
    private static final String MODEL = "claude-sonnet-4-20250514"; // 会被映射到 DeepSeek 模型

    public String getTravelAdvice() throws Exception {
        // 构造 Prompt
        String city = "厦门";
        String temperature = "26";
        String weather = "晴天";
        String prompt = String.format(
                "你是一个出行规划助手。根据以下%s的天气信息，给出简洁的出行建议（3-4句话）。\n" +
                        "- 温度：%s°C\n" +
                        "- 天气情况：%s\n" +
                        "- 湿度：84%%\n\n" +
                        "请回答结构包含：穿着建议、是否适合户外活动、特殊注意事项等。",
                city, temperature, weather);

        // 构造 Anthropic 格式的请求体
        JSONObject requestBody = new JSONObject();
        requestBody.set("model", MODEL);
        requestBody.set("max_tokens", 1024);  // Anthropic 要求必填
        requestBody.set("temperature", 0.7);

        // 构造 messages 数组
        JSONArray messages = new JSONArray();
        JSONObject userMessage = new JSONObject();
        userMessage.set("role", "user");
        userMessage.set("content", prompt);
        messages.add(userMessage);
        requestBody.set("messages", messages);

        // 发送 HTTP 请求
        String responseBody = HttpRequest.post(ANTHROPIC_API_URL)
                .header("Authorization", "Bearer " + API_KEY)
                .header("Content-Type", "application/json")
                .header("anthropic-version", "2023-06-01")  // Anthropic API 版本要求
                .timeout(30000)
                .body(requestBody.toString())
                .execute()
                .body();

        // 解析 Anthropic 格式的响应
        JSONObject responseJson = JSONUtil.parseObj(responseBody);

        // Anthropic 的响应结构：content 数组，每个元素有 type 和 text
        JSONArray contentArray = responseJson.getJSONArray("content");
        StringBuilder fullText = new StringBuilder();

        for (int i = 0; i < contentArray.size(); i++) {
            JSONObject block = contentArray.getJSONObject(i);
            String type = block.getStr("type");

            if ("text".equals(type)) {
                fullText.append(block.getStr("text"));
            } else if ("tool_use".equals(type)) {
                // 工具调用场景（可选处理）
                String toolName = block.getStr("name");
                fullText.append("[工具调用: ").append(toolName).append("]");
            }
        }

        return fullText.toString();
    }

    public static void main(String[] args) {
        AnthropicService service = new AnthropicService();

        try {
            System.out.println("正在通过 Anthropic 兼容端点请求 DeepSeek...");
            System.out.println("接口地址: " + ANTHROPIC_API_URL);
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