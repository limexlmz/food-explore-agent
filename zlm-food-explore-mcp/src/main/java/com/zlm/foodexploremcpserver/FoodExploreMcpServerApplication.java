package com.zlm.foodexploremcpserver;

import com.zlm.foodexploremcpserver.tools.FoodExploreTool;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class FoodExploreMcpServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(FoodExploreMcpServerApplication.class, args);
    }

    @Bean
    public ToolCallbackProvider foodExploreTools(FoodExploreTool foodExploreTool) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(foodExploreTool)
                .build();
    }

}
