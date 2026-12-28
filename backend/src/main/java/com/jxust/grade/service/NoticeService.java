package com.jxust.grade.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jxust.grade.common.BusinessException;
import com.jxust.grade.common.UserContext;
import com.jxust.grade.entity.SysNotice;
import com.jxust.grade.mapper.SysNoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 系统公告服务
 */
@Service
@RequiredArgsConstructor
public class NoticeService {

    private final SysNoticeMapper noticeMapper;

    /**
     * 分页查询公告：管理员查看全部，教师/学生查看 ALL 与面向本角色的公告
     */
    public IPage<SysNotice> page(int page, int size, String role) {
        LambdaQueryWrapper<SysNotice> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(role) && !"ADMIN".equals(role)) {
            wrapper.and(w -> w.eq(SysNotice::getTargetRole, "ALL").or().eq(SysNotice::getTargetRole, role));
        }
        wrapper.orderByDesc(SysNotice::getIsTop).orderByDesc(SysNotice::getCreateTime);
        return noticeMapper.selectPage(new Page<>(page, size), wrapper);
    }

    public void create(SysNotice notice) {
        notice.setId(null);
        notice.setPublisherName(UserContext.get() != null ? UserContext.get().getRealName() : "教务处");
        notice.setCreateTime(LocalDateTime.now());
        if (!StringUtils.hasText(notice.getTargetRole())) {
            notice.setTargetRole("ALL");
        }
        if (notice.getIsTop() == null) {
            notice.setIsTop(0);
        }
        noticeMapper.insert(notice);
    }

    public void update(Long id, SysNotice notice) {
        if (noticeMapper.selectById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        notice.setId(id);
        notice.setPublisherName(null);
        notice.setCreateTime(null);
        noticeMapper.updateById(notice);
    }

    public void delete(Long id) {
        if (noticeMapper.selectById(id) == null) {
            throw new BusinessException("公告不存在");
        }
        noticeMapper.deleteById(id);
    }
}