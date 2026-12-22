package com.example.userlab;

import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletion;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;

class PromptSdkTest {

    @Test
    void comparePromptConstraintsWithSdk() {
        Assumptions.assumeTrue("1".equals(System.getenv("RUN_LLM_TEST")), "Skip when RUN_LLM_TEST != 1");

        String apiKey = System.getenv("OPENAI_API_KEY");
        String baseUrl = System.getenv("OPENAI_BASE_URL");
        String model = System.getenv("LLM_MODEL");
        Assumptions.assumeTrue(apiKey != null && !apiKey.isBlank(), "OPENAI_API_KEY is required");
        if (baseUrl == null || baseUrl.isBlank()) {
            baseUrl = "https://api.deepseek.com/v1";
        }
        if (model == null || model.isBlank()) {
            model = "deepseek-chat";
        }

        OpenAIClient client = OpenAIOkHttpClient.builder()
                .apiKey(apiKey)
                .baseUrl(baseUrl)
                .build();

        String question = "REST 接口中 HTTP 401 和 403 有什么区别？";

        ChatCompletion basic = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model(model)
                        .temperature(0.0)
                        .addUserMessage(question)
                        .build()
        );
        String basicAns = basic.choices().get(0).message().content().orElse("").trim();
        assertFalse(basicAns.isBlank());

        ChatCompletion constrained = client.chat().completions().create(
                ChatCompletionCreateParams.builder()
                        .model(model)
                        .temperature(0.0)
                        .addSystemMessage("你是软件工程课程助教。请用不超过 80 字的两条编号要点作答，仅解释概念并各举 1 个接口示例。")
                        .addUserMessage(question)
                        .build()
        );
        String constrainedAns = constrained.choices().get(0).message().content().orElse("").trim();
        assertFalse(constrainedAns.isBlank());

        System.out.println("=== [SDK 练习1: 无系统提示词] ===");
        System.out.println(basicAns);
        System.out.println("=== [SDK 练习2: 有角色与长度约束系统提示词] ===");
        System.out.println(constrainedAns);
    }
}
