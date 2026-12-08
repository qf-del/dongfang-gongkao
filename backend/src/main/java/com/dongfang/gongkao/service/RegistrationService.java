package com.dongfang.gongkao.service;

import com.dongfang.gongkao.dto.RegistrationDTO;
import com.dongfang.gongkao.entity.Registration;

import java.util.List;
import java.util.Map;

/**
 * 报名服务
 */
public interface RegistrationService {
    Registration submit(RegistrationDTO dto);
    List<Registration> list(String keyword, String classType, String examDirection, int page, int pageSize);
    long count();
    Map<String, Object> stats();
    Registration updateStatus(String id, String status);
}
