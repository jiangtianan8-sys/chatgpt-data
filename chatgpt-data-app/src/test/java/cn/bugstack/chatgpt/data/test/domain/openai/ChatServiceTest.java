package cn.bugstack.chatgpt.data.test.domain.openai;

import cn.bugstack.chatgpt.common.Constants;
import cn.bugstack.chatgpt.data.domain.openai.model.aggregates.ChatProcessAggregate;
import cn.bugstack.chatgpt.data.domain.openai.model.entity.MessageEntity;
import cn.bugstack.chatgpt.data.domain.openai.service.IChatService;
import cn.bugstack.chatgpt.domain.chat.ChatCompletionRequest;
import lombok.extern.slf4j.Slf4j;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyEmitter;

import javax.annotation.Resource;
import java.util.Collections;
import java.util.concurrent.CountDownLatch;

/**
 * @Title: ChatServiceTest
 * @Description:
 * @author: jiangta
 * @date: 2026/5/9 21:32
 * @Version: 1.0
 */
@Slf4j
@RunWith(SpringRunner.class)
@SpringBootTest
public class ChatServiceTest {
    @Resource
    private IChatService chatService;

    @Test
    public void test_completions() throws InterruptedException {
        ResponseBodyEmitter emitter = new ResponseBodyEmitter();

        ChatProcessAggregate chatProcess = ChatProcessAggregate.builder()
                .model("qwen-plus")
                .openid("xfg")
                .messages(Collections.singletonList(MessageEntity.builder().role(Constants.Role.USER.getCode())
                        .content("java冒泡排序").build()))
                .build();

        ResponseBodyEmitter completions = chatService.completions(emitter, chatProcess);
        //等待
        new CountDownLatch(1).await();
    }
}