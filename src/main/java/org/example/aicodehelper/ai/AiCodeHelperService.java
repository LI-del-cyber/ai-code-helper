package org.example.aicodehelper.ai;

import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.guardrail.InputGuardrails;
import org.example.aicodehelper.ai.guardrail.SafeInputGuardrail;

import java.util.List;
@InputGuardrails({SafeInputGuardrail.class})
public interface AiCodeHelperService {
    @SystemMessage(fromResource = "system-prompt.txt")
    String chat(@MemoryId int memoryId, String usermessage);

    @SystemMessage(fromResource = "system-prompt.txt")
    Report chatforReport(@MemoryId int memoryId, String usermessage);
    record Report(String name, List< String> suggestionList){};

}
