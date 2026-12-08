package com.dongfang.gongkao.service;

import com.dongfang.gongkao.entity.Question;

import java.util.List;

/**
 * 题库服务
 */
public interface QuestionService {
    List<Question> list(String module);
    Question getById(Long id);
    /** 从 JSON 文件批量导入（迁移脚本用） */
    int importFromJsonFile(String jsonFilePath);
}
