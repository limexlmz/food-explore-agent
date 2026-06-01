package com.zlm.foodexploremcpserver.tools;

import jakarta.annotation.Resource;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class FoodExploreToolTest {

    @Resource
    private FoodExploreTool foodExploreTool;

    @Test
    void searchFoodImage() {
        String result = foodExploreTool.searchFoodImage("sushi");
        Assertions.assertNotNull(result);
    }
}
