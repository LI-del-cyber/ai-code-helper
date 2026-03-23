package org.example.aicodehelper.ai;

import dev.langchain4j.community.model.dashscope.QwenChatModel;
import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.SystemMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.response.ChatResponse;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j// 日志
public class AiCodeHelper {
    @Resource//表示注入
    private ChatModel qwenChatModel;
    //编写系统提示词
    private static final String SYSTEM_PROMPT = "你是一个小助手";
    //简单内容-文本类
    public String chat(String message){
        SystemMessage systemMessage=SystemMessage.from(SYSTEM_PROMPT);
        UserMessage userMessage = UserMessage.from(message);
        ChatResponse chatResponse = qwenChatModel.chat(systemMessage,userMessage);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI输出："+aiMessage.toString());
        return aiMessage.text();
    }
    //简单对话-自定义用户消息（多模态）
    public String chatmessage(UserMessage message){
        ChatResponse chatResponse = qwenChatModel.chat(message);
        AiMessage aiMessage = chatResponse.aiMessage();
        log.info("AI输出："+aiMessage.toString());
        return aiMessage.text();
    }
}
