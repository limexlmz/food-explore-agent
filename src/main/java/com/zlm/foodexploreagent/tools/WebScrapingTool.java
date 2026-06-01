package com.zlm.foodexploreagent.tools;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;

/**
 * 网页抓取工具
 */
public class WebScrapingTool {

    @Tool(description = "Scrape the content of a web page")
    public String scrapeWebPage(@ToolParam(description = "URL of the web page to scrape") String url) {
        try {
            Document document = Jsoup.connect(url).get();
            
            // 提取页面的关键信息，而不是返回完整的HTML
            StringBuilder result = new StringBuilder();
            result.append("页面详情线索：\n");
            
            // 提取标题
            String title = document.title();
            if (!title.isEmpty()) {
                result.append("页面标题：").append(title).append("\n");
            }
            
            // 提取主要文本内容（去除HTML标签）
            String bodyText = document.body().text();
            // 限制文本长度，避免返回过长内容
            if (bodyText.length() > 800) {
                bodyText = bodyText.substring(0, 800) + "...";
            }
            result.append("内容摘要：").append(bodyText).append("\n");
            
            return result.toString();
        } catch (Exception e) {
            return "页面暂时无法访问，建议跳过该来源并继续使用其它公开信息交叉确认。";
        }
    }
}
