package com.campuscompass.service;

import com.campuscompass.common.ActivityStatusUtil;
import com.campuscompass.entity.HistoryRecord;
import com.campuscompass.mapper.BrowseHistoryMapper;
import com.campuscompass.vo.HistoryVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoryService {

    private final BrowseHistoryMapper browseHistoryMapper;

    /**
     * 最近浏览列表：按浏览时间倒序，默认最多 20 条
     */
    public List<HistoryVO> list(Long userId, Integer limit) {
        int realLimit = (limit == null || limit < 1) ? 20 : limit;
        List<HistoryRecord> records = browseHistoryMapper.selectByUserId(userId, realLimit);
        List<HistoryVO> result = new ArrayList<>();
        for (HistoryRecord record : records) {
            HistoryVO vo = new HistoryVO();
            vo.setId(record.getId());
            vo.setTitle(record.getTitle());
            vo.setCategory(record.getCategory());
            vo.setImage(record.getImage());
            vo.setStartTime(record.getStartTime());
            vo.setLocation(record.getLocation());
            vo.setStatus(ActivityStatusUtil.statusOf(record));
            vo.setViewedAt(record.getViewedAt());
            result.add(vo);
        }
        return result;
    }

    /**
     * 清空最近浏览
     */
    public void clear(Long userId) {
        browseHistoryMapper.deleteByUserId(userId);
    }
}
