package com.right3.service;

import com.right3.common.BusinessException;
import com.right3.dto.ReplyBottleRequest;
import com.right3.entity.Bottle;
import com.right3.mapper.BottleMapper;
import com.right3.vo.BottleVO;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * 音瓶回复归属校验：只有捞到瓶子的人才能回复，未捞取的瓶子不能回复。
 */
@SpringBootTest
@Transactional
class BottleServiceTest {

    @Autowired
    private BottleService bottleService;

    @Autowired
    private BottleMapper bottleMapper;

    private Bottle insertBottle(Long ownerId) {
        Bottle bottle = new Bottle();
        bottle.setUserId(ownerId);
        bottle.setContent("测试音瓶");
        bottle.setEmotionTag("calm");
        bottle.setIsDrawn(false);
        bottleMapper.insert(bottle);
        return bottle;
    }

    @Test
    @DisplayName("只有捞到音瓶的人才能回复")
    void onlyDrawerCanReply() {
        Bottle bottle = insertBottle(1L);

        BottleVO drawn = bottleService.drawBottle(2L);
        assertThat(drawn.id()).isEqualTo(bottle.getId());

        // 没捞到的用户 3 不能回复
        assertThatThrownBy(() ->
                bottleService.replyBottle(3L, new ReplyBottleRequest(bottle.getId(), "越权回复")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("只能回复自己捞到的音瓶");

        // 捞到瓶子的用户 2 可以回复，原作者 1 能收到
        bottleService.replyBottle(2L, new ReplyBottleRequest(bottle.getId(), "抱抱你"));
        assertThat(bottleService.listMyReplies(1L)).hasSize(1);
    }

    @Test
    @DisplayName("还没有被捞取的音瓶不能回复")
    void undrawnBottleCannotBeReplied() {
        Bottle bottle = insertBottle(1L);

        assertThatThrownBy(() ->
                bottleService.replyBottle(2L, new ReplyBottleRequest(bottle.getId(), "还没捞到")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("还没有被捞取");
    }
}
