package com.right3.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.common.BusinessException;
import com.right3.common.ResultCode;
import com.right3.dto.CheckInRequest;
import com.right3.dto.DropBottleRequest;
import com.right3.dto.ReplyBottleRequest;
import com.right3.entity.Bottle;
import com.right3.entity.BottleReply;
import com.right3.entity.CheckIn;
import com.right3.mapper.BottleMapper;
import com.right3.mapper.BottleReplyMapper;
import com.right3.mapper.CheckInMapper;
import com.right3.vo.BottleReplyVO;
import com.right3.vo.BottleVO;
import com.right3.vo.CheckInVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡与音瓶业务。
 * <p>打卡防重：先查重给出友好提示，再由 {@code (user_id, check_date)} 唯一索引兜底并发。
 * <p>捞瓶防并发：随机查询候选瓶后，用条件原子更新抢占，只有把 {@code is_drawn=false}
 * 改成 {@code true} 的那个请求才算捞到，避免并发重复捞到同一瓶。
 */
@Service
public class EmotionService {

    /** 捞瓶最大抢占重试次数：多次失败说明竞争激烈，直接让用户稍后再试 */
    private static final int MAX_DRAW_ATTEMPTS = 3;

    private final CheckInMapper checkInMapper;
    private final BottleMapper bottleMapper;
    private final BottleReplyMapper bottleReplyMapper;

    public EmotionService(CheckInMapper checkInMapper, BottleMapper bottleMapper,
                          BottleReplyMapper bottleReplyMapper) {
        this.checkInMapper = checkInMapper;
        this.bottleMapper = bottleMapper;
        this.bottleReplyMapper = bottleReplyMapper;
    }

    /** 提交当天打卡，一天只允许一条 */
    public void submitCheckIn(Long userId, CheckInRequest request) {
        LocalDate today = LocalDate.now();

        Long count = checkInMapper.selectCount(Wrappers.<CheckIn>lambdaQuery()
                .eq(CheckIn::getUserId, userId)
                .eq(CheckIn::getCheckDate, today));
        if (count > 0) {
            throw new BusinessException("今天已经打过卡啦，明天再来吧～");
        }

        CheckIn checkIn = new CheckIn();
        checkIn.setUserId(userId);
        checkIn.setEmotionTag(request.emotionTag());
        checkIn.setContent(request.content());
        checkIn.setCheckDate(today);

        try {
            checkInMapper.insert(checkIn);
        } catch (DataIntegrityViolationException e) {
            // 两个请求并发通过上面的查重时，唯一索引是最后一道防线
            throw new BusinessException("今天已经打过卡啦，明天再来吧～");
        }
    }

    /** 查询自己的打卡记录，按日期倒序 */
    public List<CheckInVO> listCheckIns(Long userId) {
        return checkInMapper.selectList(Wrappers.<CheckIn>lambdaQuery()
                        .eq(CheckIn::getUserId, userId)
                        .orderByDesc(CheckIn::getCheckDate))
                .stream()
                .map(CheckInVO::from)
                .toList();
    }

    /** 投递一个匿名音瓶 */
    public void dropBottle(Long userId, DropBottleRequest request) {
        Bottle bottle = new Bottle();
        bottle.setUserId(userId);
        bottle.setContent(request.content());
        bottle.setEmotionTag(request.emotionTag());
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
            // 原子抢占：并发下只有一个请求能把 is_drawn=false 改成 true
            if (bottleMapper.markDrawnIfUndrawn(bottle.getId()) == 1) {
                return BottleVO.from(bottle);
            }
        }
        throw new BusinessException("捞瓶的人太多了，请稍后再试～");
    }

    /** 回复一条捞到的音瓶，写回原瓶作者 */
    public void replyBottle(Long userId, ReplyBottleRequest request) {
        if (bottleMapper.selectById(request.bottleId()) == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "这条音瓶不存在或已被删除");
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
