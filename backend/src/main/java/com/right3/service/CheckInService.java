package com.right3.service;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.right3.common.BusinessException;
import com.right3.dto.CheckInRequest;
import com.right3.entity.CheckIn;
import com.right3.mapper.CheckInMapper;
import com.right3.vo.CheckInVO;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

/**
 * 打卡业务。
 * <p>防重：先查重给出友好提示，再由 {@code (user_id, check_date)} 唯一索引兜底并发。
 */
@Service
public class CheckInService {

    private final CheckInMapper checkInMapper;

    public CheckInService(CheckInMapper checkInMapper) {
        this.checkInMapper = checkInMapper;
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
        checkIn.setEmotionTag(request.emotion());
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
}
