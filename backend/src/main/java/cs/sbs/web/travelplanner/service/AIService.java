package cs.sbs.web.travelplanner.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIService {

    private final ChatModel chatModel;
    private final ObjectMapper objectMapper;

    private static final String SYSTEM_PROMPT = """
            你是一个专业旅游规划专家。根据用户需求生成详细行程，输出严格 JSON。

            规则：
            1. 只输出 JSON，不要任何 Markdown 标记、解释文字
            2. 每个景点必须包含精确经纬度
            3. 费用估算要合理（含门票、交通、餐饮）
            4. 尊重用户偏好（预算、节奏、兴趣）
            5. 每天 3-5 个活动，时间分布合理

            期望 JSON 格式：
            {
              "destination": "城市名",
              "days": 天数,
              "totalBudget": 总预算,
              "title": "行程标题",
              "schedule": [
                {
                  "day": 1,
                  "theme": "当日主题",
                  "items": [
                    {
                      "timeSlot": "上午/下午/晚上",
                      "activity": "活动描述",
                      "location": "地点名称",
                      "latitude": 纬度,
                      "longitude": 经度,
                      "estimatedCost": 费用,
                      "notes": "建议提示"
                    }
                  ]
                }
              ]
            }
            """;

    public JsonNode generatePlan(String userInput) {
        String userPrompt = "旅行需求：" + userInput + "\n请生成行程计划。";

        Prompt prompt = new Prompt(List.of(
                new SystemMessage(SYSTEM_PROMPT),
                new UserMessage(userPrompt)
        ));

        log.info("Sending AI request for input: {}", userInput);
        ChatResponse response = chatModel.call(prompt);
        String content = response.getResult().getOutput().getContent();
        log.debug("AI response: {}", content);

        try {
            // Clean potential markdown code fences
            String cleaned = content.replaceAll("```json\\s*", "").replaceAll("```\\s*", "").trim();
            return objectMapper.readTree(cleaned);
        } catch (Exception e) {
            log.error("Failed to parse AI response as JSON", e);
            throw new RuntimeException("AI response parsing failed: " + e.getMessage());
        }
    }
}
