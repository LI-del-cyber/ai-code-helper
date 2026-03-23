package org.example.aicodehelper.ai.guardrail;

import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.guardrail.InputGuardrail;
import dev.langchain4j.guardrail.InputGuardrailResult;

import java.util.Set;

public class SafeInputGuardrail implements InputGuardrail {
    private static final Set<String> BLACKLIST = Set.of("fuck", "shit");
    @Override
    public InputGuardrailResult validate(UserMessage userMessage) {
        //获取用户输入并转换成小写可以确保大小写不敏感
        String inputtext = userMessage.singleText().toLowerCase();
        //使用正则表达式分割输入文本为单词
        String[] words = inputtext.split("\\s+");
        for (String word : words) {
            if (BLACKLIST.contains(word)) {
                return fatal("输入包含敏感词：" + word);
            }
        }
        return success();
    }
}
