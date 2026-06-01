package com.zlm.foodexploreagent.tools;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 网页搜索工具
 */
public class WebSearchTool {

    // SearchAPI 的搜索接口地址
    private static final String SEARCH_API_URL = "https://www.searchapi.io/api/v1/search";

    private final String apiKey;

    public WebSearchTool(String apiKey) {
        this.apiKey = apiKey;
    }

    @Tool(description = "Search for information from Baidu Search Engine")
    public String searchWeb(
            @ToolParam(description = "Search query keyword") String query) {
        Map<String, Object> paramMap = new HashMap<>();
        paramMap.put("q", query);
        paramMap.put("api_key", apiKey);
        paramMap.put("engine", "baidu");
        try {
            String response = HttpUtil.get(SEARCH_API_URL, paramMap);
            // 取出返回结果的前 5 条
            JSONObject jsonObject = JSONUtil.parseObj(response);
            // 提取 organic_results 部分
            JSONArray organicResults = jsonObject.getJSONArray("organic_results");
            List<Object> objects = organicResults.subList(0, Math.min(5, organicResults.size()));
            
            // 格式化搜索结果为适合 Agent 推理的简洁格式，避免把链接直接暴露到聊天窗口
            StringBuilder formattedResult = new StringBuilder();
            formattedResult.append("检索到").append(objects.size()).append(" 条可参考的美食线索：\n");
            
            int index = 1;
            for (Object obj : objects) {
                JSONObject item = (JSONObject) obj;
                String title = item.getStr("title", "未命名线索");
                String snippet = item.getStr("snippet", "");
                formattedResult.append(index).append(".线索标题：").append(title).append("\n");
                if (!snippet.isEmpty()) {
                    formattedResult.append("线索摘要：").append(snippet).append("\n");
                }
                index++;
            }
            
            return formattedResult.toString();
        } catch (Exception e) {
            return "搜索暂时不可用，建议换一个关键词或稍后继续确认。";
        }
    }
}
