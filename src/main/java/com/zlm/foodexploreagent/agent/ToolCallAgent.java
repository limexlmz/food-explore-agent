package com.zlm.foodexploreagent.agent;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.zlm.foodexploreagent.agent.model.AgentState;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.model.tool.ToolCallingManager;
import org.springframework.ai.model.tool.ToolExecutionResult;
import org.springframework.ai.tool.ToolCallback;

import java.util.stream.Collectors;
import java.util.List;

/**
 * 处理工具调用的基础代理类，具体实现了 think 和 act 方法，可以用作创建实例的父类
 */
@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class ToolCallAgent extends ReActAgent {

    // 可用的工具
    private final ToolCallback[] availableTools;

    // 保存工具调用信息的响应结果（要调用那些工具）
    private ChatResponse toolCallChatResponse;

    // 保存助手本轮回复文本，用于无工具调用或终止工具调用时展示最终总结
    private String pendingAssistantText;

    // 工具调用管理者
    private final ToolCallingManager toolCallingManager;

    // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
    private final ChatOptions chatOptions;

    public ToolCallAgent(ToolCallback[] availableTools) {
        super();
        this.availableTools = availableTools;
        this.toolCallingManager = ToolCallingManager.builder().build();
        // 禁用 Spring AI 内置的工具调用机制，自己维护选项和消息上下文
        this.chatOptions = DashScopeChatOptions.builder()
                .withInternalToolExecutionEnabled(false)
                .build();
    }

    /**
     * 处理当前状态并决定下一步行动
     *
     * @return 是否需要执行行动
     */
    @Override
    public boolean think() {
        // 1、校验提示词，拼接用户提示词
        if (StrUtil.isNotBlank(getNextStepPrompt())) {
            UserMessage userMessage = new UserMessage(getNextStepPrompt());
            getMessageList().add(userMessage);
        }
        // 2、调用 AI 大模型，获取工具调用结果
        List<Message> messageList = getMessageList();
        Prompt prompt = new Prompt(messageList, this.chatOptions);
        try {
            ChatResponse chatResponse = getChatClient().prompt(prompt)
                    .system(getSystemPrompt())
                    .toolCallbacks(availableTools)
                    .call()
                    .chatResponse();
            // 记录响应，用于等下 Act
            this.toolCallChatResponse = chatResponse;
            // 3、解析工具调用结果，获取要调用的工具
            // 助手消息
            AssistantMessage assistantMessage = chatResponse.getResult().getOutput();
            // 获取要调用的工具列表
            List<AssistantMessage.ToolCall> toolCallList = assistantMessage.getToolCalls();
            // 输出提示信息（简洁格式）
            String result = assistantMessage.getText();
            this.pendingAssistantText = result;
            log.info(getName() + "的思考：" + result);
            log.info(getName() + "选择了 " + toolCallList.size() + " 个工具来使用");
            
            // 简化工具调用信息的显示，只显示工具名称和简要说明
            String toolCallInfo = toolCallList.stream()
                    .map(toolCall -> {
                        String toolName = toolCall.name();
                        // 将工具名称转换为更友好的中文描述
                        String friendlyName = getFriendlyToolName(toolName);
                        return "正在使用工具：" + friendlyName;
                    })
                    .collect(Collectors.joining("\n"));
            log.info(toolCallInfo);
            // 如果不需要调用工具，返回 false
            if (toolCallList.isEmpty()) {
                // 只有不调用工具时，才需要手动记录助手消息
                getMessageList().add(assistantMessage);
                return false;
            } else {
                // 需要调用工具时，无需记录助手消息，因为调用工具时会自动记录
                return true;
            }
        } catch (Exception e) {
            log.error(getName() + "的思考过程遇到了问题：" + e.getMessage());
            getMessageList().add(new AssistantMessage("处理时遇到了错误：" + e.getMessage()));
            setState(AgentState.ERROR);
            return false;
        }
    }

    /**
     * 执行工具调用并处理结果
     *
     * @return 执行结果
     */
    @Override
    public String act() {
        if (!toolCallChatResponse.hasToolCalls()) {
            return cleanAssistantTextForDisplay(pendingAssistantText);
        }
        // 调用工具
        Prompt prompt = new Prompt(getMessageList(), this.chatOptions);
        ToolExecutionResult toolExecutionResult = toolCallingManager.executeToolCalls(prompt, toolCallChatResponse);
        // 记录消息上下文，conversationHistory 已经包含了助手消息和工具调用返回的结果
        setMessageList(toolExecutionResult.conversationHistory());
        ToolResponseMessage toolResponseMessage = (ToolResponseMessage) CollUtil.getLast(toolExecutionResult.conversationHistory());
        // 判断是否调用了终止工具
        boolean terminateToolCalled = toolResponseMessage.getResponses().stream()
                .anyMatch(response -> response.name().equals("doTerminate"));
        if (terminateToolCalled) {
            // 任务结束，更改状态
            setState(AgentState.FINISHED);
        }
        String assistantVisibleText = cleanAssistantTextForDisplay(pendingAssistantText);
        boolean hasVisibleAssistantText = StrUtil.isNotBlank(assistantVisibleText);
        // 格式化工具返回结果，使其更适合在聊天窗口展示
        String toolResults = toolResponseMessage.getResponses().stream()
                .map(response -> formatToolResponseForUser(response.name(), response.responseData()))
                .filter(StrUtil::isNotBlank)
                .collect(Collectors.joining("\n\n"));
        String results = hasVisibleAssistantText ? assistantVisibleText : toolResults;
        if (terminateToolCalled) {
            String finishMessage = "本次美食探索已经完成啦，我已为你整理好推荐餐厅、路线、预算和注意事项。";
            results = StrUtil.isBlank(results) ? finishMessage : results + "\n\n" + finishMessage;
        }
        log.info(results);
        return results;
    }

    /**
     * 将工具返回结果转换成用户可见的探索播报，避免暴露原始链接、JSON 和技术错误。
     */
    private String formatToolResponseForUser(String toolName, String rawData) {
        if ("doTerminate".equals(toolName)) {
            return "";
        }
        if (isTechnicalError(rawData)) {
            return "【发现】有一个信息来源暂时访问不太顺利，我不会把这类不稳定内容直接作为推荐依据。\n"
                    + "【下一步】我会换其它公开来源继续交叉确认，优先保留信息更完整、评价更稳定的餐厅。";
        }
        return switch (toolName) {
            case "searchWeb" -> formatSearchSummary(rawData);
            case "scrapeWebPage" -> formatScrapeSummary(rawData);
            case "generatePDF" -> "【发现】美食行程内容已经整理成适合保存和分享的材料。\n【下一步】我会继续确认推荐清单是否完整，并补齐路线、预算和注意事项。";
            case "downloadResource" -> "【发现】相关美食资料已经完成整理。\n【下一步】我会把可用信息融合进最终推荐，避免只依赖单一来源。";
            case "fileOperation" -> "【发现】行程资料已经完成记录。\n【下一步】我会继续完善餐厅推荐、预算和路线安排。";
            default -> formatGenericSummary(rawData);
        };
    }

    private String formatSearchSummary(String rawData) {
        String cleanedResult = cleanSearchResultForDisplay(rawData);
        if (StrUtil.isBlank(cleanedResult)) {
            cleanedResult = "检索到0 条可参考的美食线索：";
        }
        return "【发现】我先帮你检索了一轮相关美食信息，比较值得关注的线索有："
                + "\n" + cleanedResult
                + "【下一步】我会继续筛选更适合用户需求的餐厅，重点确认推荐理由、必点菜、人均预算和餐厅地址。";
    }

    private String formatScrapeSummary(String rawData) {
        String cleanedText = cleanForUser(rawData);
        String brief = cleanedText.length() > 90 ? cleanedText.substring(0, 90) + "……" : cleanedText;
        if (StrUtil.isBlank(brief)) {
            brief = "我补充查看了餐厅详情页，正在提取对推荐有用的信息。";
        }
        return "【发现】" + brief + "\n【下一步】我会把这些信息和搜索结果交叉比对，整理出更可靠的地址、招牌菜和路线建议。";
    }

    private String formatGenericSummary(String rawData) {
        String cleanedText = cleanForUser(rawData);
        if (StrUtil.isBlank(cleanedText)) {
            return "";
        }
        String brief = cleanedText.length() > 80 ? cleanedText.substring(0, 80) + "……" : cleanedText;
        return "【发现】" + brief + "\n【下一步】我会继续补齐餐厅推荐、路线预算和注意事项。";
    }

    private boolean isTechnicalError(String rawData) {
        if (StrUtil.isBlank(rawData)) {
            return false;
        }
        return rawData.contains("HTTP error fetching URL")
                || rawData.contains("Status=432")
                || rawData.contains("抓取网页出错")
                || rawData.contains("搜索出错")
                || rawData.toLowerCase().contains("exception");
    }

    private String cleanAssistantTextForDisplay(String text) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        return text
                .replace("\\n", "\n")
                .replaceAll("https?://\\S+", "")
                .replace("任务完成完成", "")
                .replace("任务结束", "")
                .replaceAll("HTTP error fetching URL[^\n。]*", "有一个页面暂时访问不太顺利，我会换其它来源继续确认")
                .replaceAll("Status=\\d+", "")
                .trim();
    }

    private String cleanSearchResultForDisplay(String text) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        return text
                .replace("\\n", "\n")
                .replaceAll("https?://\\S+", "")
                .replaceAll("链接[:：]?\\s*", "")
                .replaceAll("(?m)^\\s+", "")
                .trim()
                + "\n";
    }

    private String cleanForUser(String text) {
        if (StrUtil.isBlank(text)) {
            return "";
        }
        return text
                .replace("\\n", "\n")
                .replaceAll("https?://\\S+", "")
                .replaceAll("链接[:：]?\\s*", "")
                .replaceAll("[{}\\[\\]\"]", "")
                .replaceAll("[\\t ]+", " ")
                .replaceAll("\\n{3,}", "\n\n")
                .trim();
    }
    
    /**
     * 将工具名称转换为友好的中文描述
     */
    private String getFriendlyToolName(String toolName) {
        switch (toolName) {
            case "searchWeb":
                return "🔍 网页搜索";
            case "scrapeWebPage":
                return "📄 网页抓取";
            case "doTerminate":
                return "✅ 任务完成";
            case "generatePDF":
                return "📋 生成PDF";
            case "downloadResource":
                return "⬇️ 下载资源";
            case "fileOperation":
                return "📁 文件操作";
            default:
                return "🔧 " + toolName;
        }
    }
}
