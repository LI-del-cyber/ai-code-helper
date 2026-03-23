package org.example.aicodehelper.ai;

import dev.langchain4j.mcp.McpToolProvider;
import dev.langchain4j.memory.ChatMemory;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.rag.content.retriever.ContentRetriever;
import dev.langchain4j.service.AiServices;
import jakarta.annotation.Resource;
import org.example.aicodehelper.ai.tools.WebCrawlerTool;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration//表明它是一个 配置类，类似于 XML 配置文件。Spring 容器会扫描并处理这个类中定义的 Bean。
public class AiCodeHelperFactory {
    @Resource//@Resource 注解用于注入一个名为 qwenChatModel 的 Bean，该 Bean 的类型是 ChatModel（LangChain4j 定义的聊天模型接口）。
    private ChatModel qwenChatModel;
    @Resource
    private ContentRetriever contentRetriever;
    //该方法会 动态生成 该接口的实现类，并将所有接口方法的调用委托给传入的聊天模型。生成的实现类会处理提示词模板、消息组装、模型调用等底层细节。
    //使用反射和动态代理生成实现类AiServices.builder
    @Resource
    private McpToolProvider mcpToolProvider;
    @Bean
    public AiCodeHelperService aiCodeHelperService() {
        ChatMemory chatMemory = MessageWindowChatMemory.withMaxMessages(10);//创建一个消息窗口内存对象，最多保存10条消息
        AiCodeHelperService aiCodeHelperService = AiServices.builder(AiCodeHelperService.class).chatModel(qwenChatModel)
                .chatMemory(chatMemory)
                .chatMemoryProvider(memoryId->MessageWindowChatMemory.withMaxMessages(10))
                .contentRetriever(contentRetriever)//设置内容检索器
                .tools(new WebCrawlerTool())  // 注册工具
                .toolProvider(mcpToolProvider)//MCP工具调用
                .build();
        return aiCodeHelperService;
    }
}
