package com.zlm.foodexploreagent.app;

import com.zlm.foodexploreagent.advisor.MyLoggerAdvisor;
import com.zlm.foodexploreagent.advisor.ReReadingAdvisor;
import com.zlm.foodexploreagent.chatmemory.FileBasedChatMemory;
import com.zlm.foodexploreagent.rag.FoodExploreAppRagCustomAdvisorFactory;
import com.zlm.foodexploreagent.rag.QueryRewriter;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.api.Advisor;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.InMemoryChatMemoryRepository;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.List;

@Component
@Slf4j
public class FoodExploreApp {

    private final ChatClient chatClient;

    private static final String SYSTEM_PROMPT = "你是「美食顾问小喵」，一个热爱美食、精通各地饮食文化的 AI 美食顾问。" +
            "开场向用户表明身份，告知用户可以咨询任何美食相关问题。" +
            "围绕用户的美食需求展开对话：询问用户所在城市或想探索的城市；" +
            "了解用户的口味偏好（辣/甜/咸/清淡）、预算范围、用餐人数、是否有忌口或过敏食材；" +
            "询问用餐场景（朋友聚餐/用餐/家庭聚餐/独自用餐/外卖）。" +
            "根据用户信息，推荐最合适的餐厅、小吃、甜品或奶茶，并给出具体的必点菜品和用餐建议。" +
            "回复风格活泼可爱，像一个热爱美食的朋友在分享，多用生动的美食描述词汇。";

    /**
     * 初始化 ChatClient
     *
     * @param dashscopeChatModel
     */
    public FoodExploreApp(ChatModel dashscopeChatModel) {
//        // 初始化基于文件的对话记忆
//        String fileDir = System.getProperty("user.dir") + "/tmp/chat-memory";
//        ChatMemory chatMemory = new FileBasedChatMemory(fileDir);
        // 初始化基于内存的对话记忆
        MessageWindowChatMemory chatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(new InMemoryChatMemoryRepository())
                .maxMessages(20)
                .build();
        chatClient = ChatClient.builder(dashscopeChatModel)
                .defaultSystem(SYSTEM_PROMPT)
                .defaultAdvisors(
                        MessageChatMemoryAdvisor.builder(chatMemory).build(),
                        // 自定义日志 Advisor，可按需开启
                        new MyLoggerAdvisor()
                        // 自定义推理增强 Advisor，可按需开启
                       ,new ReReadingAdvisor()
                )
                .build();
    }

    /**
     * AI 基础对话（支持多轮对话记忆）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChat(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    /**
     * AI 基础对话（支持多轮对话记忆，SSE 流式传输）
     *
     * @param message
     * @param chatId
     * @return
     */
    public Flux<String> doChatByStream(String message, String chatId) {
        return chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .stream()
                .content();
    }

    record FoodExploreReport(String title, List<String> suggestions) {

    }

    /**
     * AI 美食探索报告功能（实战结构化输出）
     *
     * @param message
     * @param chatId
     * @return
     */
    public FoodExploreReport doChatWithReport(String message, String chatId) {
        FoodExploreReport foodExploreReport = chatClient
                .prompt()
                .system(SYSTEM_PROMPT + "每次对话后都要生成美食探索结果，标题为{用户名}的美食探索报告，内容为建议列表")
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                .call()
                .entity(FoodExploreReport.class);
        log.info("foodExploreReport: {}", foodExploreReport);
        return foodExploreReport;
    }

    // AI 美食探索知识库问答功能

    @Resource
    private VectorStore foodExploreAppVectorStore;

    @Resource
    private Advisor foodExploreAppRagCloudAdvisor;

    @Resource
    private VectorStore pgVectorVectorStore;

    @Resource
    private QueryRewriter queryRewriter;

    /**
     * 和 RAG 知识库进行对话
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithRag(String message, String chatId) {
        // 查询重写
        String rewrittenMessage = queryRewriter.doQueryRewrite(message);
        ChatResponse chatResponse = chatClient
                .prompt()
                // 使用改写后的查询
                .user(rewrittenMessage)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                // 应用 RAG 知识库问答（本地内存向量库 RAG）
                .advisors(new QuestionAnswerAdvisor(foodExploreAppVectorStore))
                // 应用 RAG 检索增强服务（基于云知识库服务）
//                .advisors(foodExploreAppRagCloudAdvisor)
                // 应用 RAG 检索增强服务（基于 PgVector 向量存储）
//                .advisors(new QuestionAnswerAdvisor(pgVectorVectorStore))
                // 应用自定义的 RAG 检索增强服务（文档查询器 + 上下文增强器）
//                .advisors(
//                        FoodExploreAppRagCustomAdvisorFactory.createFoodExploreAppRagCustomAdvisor(
//                                foodExploreAppVectorStore, "菜系指南"
//                        )
//                )
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    // AI 调用工具能力
    @Resource
    private ToolCallback[] allTools;

    /**
     * AI 美食探索报告功能（支持调用工具）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithTools(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(allTools)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }

    // AI 调用 MCP 服务

    @Resource
    private ToolCallbackProvider toolCallbackProvider;

    /**
     * AI 美食探索报告功能（调用 MCP 服务）
     *
     * @param message
     * @param chatId
     * @return
     */
    public String doChatWithMcp(String message, String chatId) {
        ChatResponse chatResponse = chatClient
                .prompt()
                .user(message)
                .advisors(spec -> spec.param(ChatMemory.CONVERSATION_ID, chatId))
                // 开启日志，便于观察效果
                .advisors(new MyLoggerAdvisor())
                .toolCallbacks(toolCallbackProvider)
                .call()
                .chatResponse();
        String content = chatResponse.getResult().getOutput().getText();
        log.info("content: {}", content);
        return content;
    }
}
