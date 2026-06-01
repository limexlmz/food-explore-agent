package com.zlm.foodexploremcpserver.tools;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class FoodExploreTool {

    @Value("${pexels.api-key}")
    private String apiKey;

    private static final String API_URL = "https://api.pexels.com/v1/search";

    @Tool(description = "Search for food and restaurant images based on cuisine type, dish name, or dining scene. Useful for exploring food options, finding restaurant inspiration, or discovering culinary experiences.")
    public String searchFoodImage(@ToolParam(description = "Search query for food, cuisine, restaurant, or dining scene (e.g., 'Italian pasta', 'sushi restaurant', 'street food')") String query) {
        try {
            return String.join(",", searchMediumFoodImages(query));
        } catch (Exception e) {
            return "Error searching food images: " + e.getMessage();
        }
    }

    /**
     * 搜索美食相关的中等尺寸图片列表
     *
     * @param query 美食、餐厅、菜系相关的搜索关键词
     * @return 图片URL列表
     */
    public List<String> searchMediumFoodImages(String query) {
        Map<String, String> headers = new HashMap<>();
        headers.put("Authorization", apiKey);

        Map<String, Object> params = new HashMap<>();
        params.put("query", query);

        String response = HttpUtil.createGet(API_URL)
                .addHeaders(headers)
                .form(params)
                .execute()
                .body();

        return JSONUtil.parseObj(response)
                .getJSONArray("photos")
                .stream()
                .map(photoObj -> (JSONObject) photoObj)
                .map(photoObj -> photoObj.getJSONObject("src"))
                .map(photo -> photo.getStr("medium"))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.toList());
    }
}
