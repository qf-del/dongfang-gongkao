package com.dongfang.gongkao.service;

import com.dongfang.gongkao.common.BusinessException;
import com.dongfang.gongkao.common.PageResult;
import com.dongfang.gongkao.dto.RegistrationRequest;
import com.dongfang.gongkao.entity.Registration;
import com.dongfang.gongkao.mapper.RegistrationMapper;
import com.dongfang.gongkao.security.AuthUser;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * 报名业务：提交 → 待审核 → 通过/驳回 的状态机流转，含审核留痕与 Excel 导出。
 */
@Service
public class RegistrationService {

    /** 允许的状态流转：待审核 → 通过/驳回；驳回后允许重新提交（回到待审核） */
    private static final Map<String, Set<String>> ALLOWED = Map.of(
            "PENDING", Set.of("APPROVED", "REJECTED"),
            "REJECTED", Set.of("PENDING")
    );

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final RegistrationMapper registrationMapper;

    public RegistrationService(RegistrationMapper registrationMapper) {
        this.registrationMapper = registrationMapper;
    }

    @Transactional
    public Registration submit(AuthUser user, RegistrationRequest req) {
        return doSubmit(user.id(), user.nickname(), req);
    }

    /**
     * 公开报名页提交：无需登录，user_id 记为 NULL，审核人显示“访客自助报名”。
     */
    @Transactional
    public Registration submitPublic(RegistrationRequest req) {
        return doSubmit(null, "访客自助报名", req);
    }

    private Registration doSubmit(Long userId, String operator, RegistrationRequest req) {
        String studentNo = req.getStudentNo().trim();
        Registration exist = registrationMapper.findByStudentNo(studentNo);
        if (exist != null) {
            if ("APPROVED".equals(exist.getStatus())) {
                throw new BusinessException("该学号已报名成功，无需重复提交");
            }
            if ("PENDING".equals(exist.getStatus())) {
                throw new BusinessException("该学号已提交报名，正在审核中");
            }
            // 已驳回：本人（已登录且是提交人）可重新提交，其他人需联系管理员
            if (userId == null || !userId.equals(exist.getUserId())) {
                throw new BusinessException("该学号已有报名记录，如有疑问请联系管理员");
            }
        }
        Registration entity = new Registration();
        entity.setUserId(userId);
        entity.setRealName(req.getRealName().trim());
        entity.setStudentNo(studentNo);
        entity.setCollege(req.getCollege().trim());
        entity.setMajor(req.getMajor().trim());
        entity.setGrade(req.getGrade().trim());
        entity.setClassName(req.getClassName().trim());
        entity.setPhone(req.getPhone().trim());
        entity.setTargetPost(req.getTargetPost().trim());
        entity.setRemark(req.getRemark());
        registrationMapper.insert(entity);
        registrationMapper.insertAudit(entity.getId(), "NONE", "PENDING", operator, "提交报名");
        return registrationMapper.findById(entity.getId());
    }

    public List<Registration> myRegistrations(AuthUser user) {
        return registrationMapper.findByUserId(user.id());
    }

    public List<Map<String, Object>> auditTrail(Long id) {
        return registrationMapper.findAudit(id);
    }

    public PageResult<Registration> page(String keyword, String status, String college,
                                         String targetPost, int pageNum, int pageSize) {
        int offset = Math.max(0, (pageNum - 1) * pageSize);
        long total = registrationMapper.countPage(keyword, status, college, targetPost);
        List<Registration> list = registrationMapper.page(keyword, status, college, targetPost, offset, pageSize);
        return new PageResult<>(total, pageNum, pageSize, list);
    }

    @Transactional
    public Registration review(Long id, String toStatus, String remark, AuthUser operator) {
        Registration reg = registrationMapper.findById(id);
        if (reg == null) {
            throw new BusinessException("报名记录不存在");
        }
        if (!"APPROVED".equals(toStatus) && !"REJECTED".equals(toStatus)) {
            throw new BusinessException("审核结果只能是 APPROVED 或 REJECTED");
        }
        Set<String> allowed = ALLOWED.getOrDefault(reg.getStatus(), Set.of());
        if (!allowed.contains(toStatus)) {
            throw new BusinessException("当前状态（" + reg.getStatus() + "）不允许流转到 " + toStatus);
        }
        int rows = registrationMapper.updateStatus(id, reg.getStatus(), toStatus, remark, operator.nickname());
        if (rows == 0) {
            throw new BusinessException("审核失败：记录状态已被其他管理员修改，请刷新后重试");
        }
        registrationMapper.insertAudit(id, reg.getStatus(), toStatus, operator.nickname(), remark);
        return registrationMapper.findById(id);
    }

    public List<String> colleges() {
        return registrationMapper.listColleges();
    }

    /** 导出 Excel（Apache POI），按当前筛选条件导出全量 */
    public byte[] exportExcel(String keyword, String status, String college, String targetPost) {
        List<Registration> list = registrationMapper.listForExport(keyword, status, college, targetPost);
        try (Workbook wb = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = wb.createSheet("报名名单");
            String[] headers = {"序号", "姓名", "学号", "学院", "专业", "年级", "班级",
                    "手机号", "意向岗位", "状态", "审核意见", "审核人", "提交时间"};
            CellStyle headStyle = wb.createCellStyle();
            Font font = wb.createFont();
            font.setBold(true);
            headStyle.setFont(font);
            headStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headStyle.setAlignment(HorizontalAlignment.CENTER);

            Row head = sheet.createRow(0);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = head.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headStyle);
                sheet.setColumnWidth(i, 18 * 256);
            }
            int rowIdx = 1;
            for (Registration r : list) {
                Row row = sheet.createRow(rowIdx);
                row.createCell(0).setCellValue(rowIdx);
                row.createCell(1).setCellValue(r.getRealName());
                row.createCell(2).setCellValue(r.getStudentNo());
                row.createCell(3).setCellValue(r.getCollege());
                row.createCell(4).setCellValue(r.getMajor());
                row.createCell(5).setCellValue(r.getGrade());
                row.createCell(6).setCellValue(r.getClassName());
                row.createCell(7).setCellValue(r.getPhone());
                row.createCell(8).setCellValue(r.getTargetPost());
                row.createCell(9).setCellValue(statusText(r.getStatus()));
                row.createCell(10).setCellValue(r.getReviewRemark() == null ? "" : r.getReviewRemark());
                row.createCell(11).setCellValue(r.getReviewer() == null ? "" : r.getReviewer());
                row.createCell(12).setCellValue(r.getCreatedAt() == null ? "" : r.getCreatedAt().format(FMT));
                rowIdx++;
            }
            wb.write(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new BusinessException(500, "Excel 导出失败：" + e.getMessage());
        }
    }

    public static String statusText(String status) {
        return switch (status == null ? "" : status) {
            case "PENDING" -> "待审核";
            case "APPROVED" -> "已通过";
            case "REJECTED" -> "已驳回";
            default -> status;
        };
    }

    public Map<String, Object> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("byStatus", registrationMapper.countByStatus());
        data.put("byCollege", registrationMapper.countByCollege());
        data.put("trend7Days", registrationMapper.countTrend7Days());
        return data;
    }
}
