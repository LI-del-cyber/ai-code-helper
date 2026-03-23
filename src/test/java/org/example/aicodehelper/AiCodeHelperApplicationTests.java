package org.example.aicodehelper;

import dev.langchain4j.data.message.ImageContent;
import dev.langchain4j.data.message.TextContent;
import dev.langchain4j.data.message.UserMessage;
import jakarta.annotation.Resource;
import org.example.aicodehelper.ai.AiCodeHelper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class AiCodeHelperApplicationTests {

    @Resource
    private AiCodeHelper aiCodeHelper;

    @Test
    void chat() {
        aiCodeHelper.chat("写一个java程序，求1+2+3+4+5+6+7+8+9+10");
    }


    @Test
    void chatmessage() {
        UserMessage userMessage = UserMessage.from(TextContent.from("描述图片"),
                ImageContent.from("https://www.baidu.com/img/PCtm_d9c8750bed0b3c7d089fa7d55720d6cf.png"));
        aiCodeHelper.chatmessage(userMessage);
    }
}
