package com.zlm.foodexploreagent.app;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

@SpringBootTest
class FoodExploreAppTest {

    @Resource
    private FoodExploreApp foodExploreApp;

    @Test
    void testChat() {
        String chatId = UUID.randomUUID().toString();
        // 第一轮
        String message = "你好，我是程序员用户";
        String answer = foodExploreApp.doChat(message, chatId);
        // 第二轮
        message = "我想让用餐伙伴（编程导航）更了解我的口味";
        answer = foodExploreApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
        // 第三轮
        message = "我的用餐伙伴叫什么来着？刚跟你说过，帮我回忆一下";
        answer = foodExploreApp.doChat(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithReport() {
        String chatId = UUID.randomUUID().toString();
        String message = "你好，我是程序员用户，我想让用餐伙伴（编程导航）更了解我的口味，但我不知道该怎么做";
        FoodExploreApp.FoodExploreReport foodExploreReport = foodExploreApp.doChatWithReport(message, chatId);
        Assertions.assertNotNull(foodExploreReport);
    }

    @Test
    void doChatWithRag() {
        String chatId = UUID.randomUUID().toString();
        //String message = "我已经结婚了，但是婚后关系不太亲密，怎么办？";
        String message = "我在上海松江大学城，请给我推荐这里有什么好吃的本帮菜餐厅。";
        String answer = foodExploreApp.doChatWithRag(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithTools() {
        // 测试联网搜索问题的答案
        testMessage("周末想带朋友去上海用餐，推荐几个适合同行好友的小众打卡地？");

        // 测试网页抓取：美食场景分析
        testMessage("最近和用餐伙伴吵架了，看看编程导航网站（codefather.cn）的其他同行好友是怎么解决矛盾的？");

        // 测试资源下载：图片下载
        testMessage("直接下载一张适合做手机壁纸的星空同行好友图片为文件");

        // 测试终端操作：执行代码
        testMessage("执行 Python3 脚本来生成数据分析报告");

        // 测试文件操作：保存用户档案
        testMessage("保存我的美食偏好档案为文件");

        // 测试 PDF 生成
        testMessage("生成一份‘七夕美食路线计划’PDF，包含餐厅预订、活动流程和礼物清单");
    }

    private void testMessage(String message) {
        String chatId = UUID.randomUUID().toString();
        String answer = foodExploreApp.doChatWithTools(message, chatId);
        Assertions.assertNotNull(answer);
    }

    @Test
    void doChatWithMcp() {
        String chatId = UUID.randomUUID().toString();
        // 测试地图 MCP
        String message = "我的用餐伙伴居住在上海静安区，请帮我找到 5 公里内合适的用餐地点";
        String answer =  foodExploreApp.doChatWithMcp(message, chatId);
        Assertions.assertNotNull(answer);
        // 测试图片搜索 MCP
//        String message = "帮我搜索一些哄用餐伙伴开心的图片";
//        String answer =  foodExploreApp.doChatWithMcp(message, chatId);
//        Assertions.assertNotNull(answer);
    }
}
