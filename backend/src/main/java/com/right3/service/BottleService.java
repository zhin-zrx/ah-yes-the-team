package com.right3.service;

import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import com.right3.dto.DropBottleRequest;
import com.right3.dto.ReplyBottleRequest;
import com.right3.entity.Bottle;
import com.right3.entity.BottleReply;
import com.right3.mapper.BottleMapper;
import com.right3.mapper.BottleReplyMapper;
import com.right3.vo.BottleReplyVO;
import com.right3.vo.BottleVO;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 音瓶业务。
 * <p>捞瓶防并发：随机查询候选瓶后，用条件原子更新抢占，只有把 {@code is_drawn=false}
 * 改成 {@code true} 的那个请求才算捞到，避免并发重复捞到同一瓶。
 */
@Service
public class BottleService {

    /** 捞瓶最大抢占重试次数：多次失败说明竞争激烈，直接让用户稍后再试 */
    private static final int MAX_DRAW_ATTEMPTS = 3;

    private final BottleMapper bottleMapper;
    private final BottleReplyMapper bottleReplyMapper;

    public BottleService(BottleMapper bottleMapper, BottleReplyMapper bottleReplyMapper) {
        this.bottleMapper = bottleMapper;
        this.bottleReplyMapper = bottleReplyMapper;
    }

    /** 投递一个匿名音瓶 */
    public void dropBottle(Long userId, DropBottleRequest request) {
        Bottle bottle = new Bottle();
        bottle.setUserId(userId);
        bottle.setContent(request.content());
        bottle.setEmotionTag(request.emotion());
        bottle.setIsDrawn(false);
        bottleMapper.insert(bottle);
    }

    /** 随机捞一个不属于自己的未捞音瓶，返回匿名视图 */
    public BottleVO drawBottle(Long userId) {
        for (int i = 0; i < MAX_DRAW_ATTEMPTS; i++) {
            Bottle bottle = bottleMapper.selectRandomUndrawn(userId);
            if (bottle == null) {
                throw new BusinessException("暂时没有可以捞的音瓶啦～");
            }
            // 原子抢占：并发下只有一个请求能把 is_drawn=false 改成 true，
            // 同时记录捞取者，后续回复时校验归属
            if (bottleMapper.markDrawnIfUndrawn(bottle.getId(), userId) == 1) {
                return BottleVO.from(bottle);
            }
        }
        throw new BusinessException("捞瓶的人太多了，请稍后再试～");
    }

    /** 回复一条自己捞到的音瓶，写回原瓶作者 */
    public void replyBottle(Long userId, ReplyBottleRequest request) {
        Bottle bottle = bottleMapper.selectById(request.bottleId());
        if (bottle == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "这条音瓶不存在或已被删除");
        }
        // 没被捞取的瓶子不允许回复；只有捞到它的人才能回复，防止越权
        if (!Boolean.TRUE.equals(bottle.getIsDrawn())) {
            throw new BusinessException(ResultCode.BAD_REQUEST, "这个音瓶还没有被捞取，不能回复");
        }
        if (!userId.equals(bottle.getDrawnBy())) {
            throw new BusinessException(ResultCode.FORBIDDEN, "只能回复自己捞到的音瓶");
        }

        BottleReply reply = new BottleReply();
        reply.setBottleId(request.bottleId());
        reply.setReplierId(userId);
        reply.setContent(request.content());
        bottleReplyMapper.insert(reply);
    }

    /** 查看自己投递的音瓶收到的回复，按时间倒序 */
    public List<BottleReplyVO> listMyReplies(Long userId) {
        return bottleReplyMapper.selectRepliesForOwner(userId).stream()
                .map(BottleReplyVO::from)
                .toList();
    }
}
