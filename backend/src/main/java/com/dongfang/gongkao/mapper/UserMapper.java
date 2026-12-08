package com.dongfang.gongkao.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.dongfang.gongkao.entity.User;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserMapper extends BaseMapper<User> {
}
