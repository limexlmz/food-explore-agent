package com.zlm.foodexploreagent.agent;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class FoodRecommendationAgentTest {

    @Resource
    private FoodRecommendationAgent foodRecommendationAgent;

    @Test
    public void run() {
        String userPrompt = """
                我的用餐伙伴居住在上海静安区，请帮我找到 5 公里内合适的用餐地点，
                并结合一些网络图片，制定一份详细的美食路线计划，
                并以 PDF 格式输出""";
        String answer = foodRecommendationAgent.run(userPrompt);
        Assertions.assertNotNull(answer);
    }
}