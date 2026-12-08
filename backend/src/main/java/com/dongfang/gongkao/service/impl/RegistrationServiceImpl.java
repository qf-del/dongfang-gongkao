package com.dongfang.gongkao.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.dongfang.gongkao.dto.RegistrationDTO;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.mapper.RegistrationMapper;
import com.dongfang.gongkao.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    private final RegistrationMapper registrationMapper;

    @Override
    @Transactional
    public Registration submit(RegistrationDTO dto) {
        // 获取当前 seq 最大，+1
        Long maxSeq = registrationMapper.selectOne(
                new LambdaQueryWrapper<Registration>()
                        .orderByDesc(Registration::getSeq)
                        .last("LIMIT 1")) == null ? 0L :
                registrationMapper.selectOne(
                        new LambdaQueryWrapper<Registration>()
                                .orderByDesc(Registration::getSeq)
                                .last("LIMIT 1")).getSeq().longValue();
        int seq = (int) (maxSeq == null ? 0 : maxSeq) + 1;

        Registration r = new Registration();
        r.setRegCode("R" + String.format("%04d", seq));
        r.setSeq(seq);
        r.setName(dto.getName());
        r.setPhone(dto.getPhone());
        r.setSchoolGrade(dto.getSchoolGrade());
        r.setExamDirection(dto.getExamDirection());
        r.setClassType(dto.getClassType());
        r.setContactTime(dto.getContactTime());
        r.setRemark(dto.getRemark());
        r.setStatus("待联系");
        r.setSubmittedAt(LocalDateTime.now());
        registrationMapper.insert(r);
        return r;
    }

    @Override
    public List<Registration> list(String keyword, String classType, String examDirection, int page, int pageSize) {
        LambdaQueryWrapper<Registration> w = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isBlank()) {
            w.and(q -> q.like(Registration::getName, keyword)
                    .or().like(Registration::getPhone, keyword)
                    .or().like(Registration::getSchoolGrade, keyword)
                    .or().like(Registration::getRemark, keyword));
        }
        if (classType != null && !classType.isBlank()) {
            w.eq(Registration::getClassType, classType);
        }
        if (examDirection != null && !examDirection.isBlank()) {
            w.eq(Registration::getExamDirection, examDirection);
        }
        w.orderByDesc(Registration::getSubmittedAt);
        IPage<Registration> p = registrationMapper.selectPage(new Page<>(page, pageSize), w);
        return p.getRecords();
    }

    @Override
    public long count() {
        return registrationMapper.selectCount(null);
    }

    @Override
    public Map<String, Object> stats() {
        List<Registration> all = registrationMapper.selectList(null);
        Map<String, Object> data = new HashMap<>();
        data.put("total", all.size());

        LocalDate today = LocalDate.now();
        data.put("today", all.stream().filter(r -> r.getSubmittedAt() != null
                && r.getSubmittedAt().toLocalDate().equals(today)).count());

        Map<String, Long> byClass = new LinkedHashMap<>();
        Map<String, Long> byDir = new LinkedHashMap<>();
        for (Registration r : all) {
            byClass.merge(r.getClassType() == null ? "" : r.getClassType(), 1L, Long::sum);
            byDir.merge(r.getExamDirection() == null ? "" : r.getExamDirection(), 1L, Long::sum);
        }
        data.put("byClass", byClass);
        data.put("byDirection", byDir);
        return data;
    }

    @Override
    public Registration updateStatus(String id, String status) {
        Registration r = registrationMapper.selectById(Long.parseLong(id));
        if (r == null) return null;
        r.setStatus(status == null ? r.getStatus() : status);
        registrationMapper.updateById(r);
        return r;
    }
}
