package com.ckq.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ckq.entity.User;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * User Mapper
 */
public interface UserMapper extends BaseMapper<User> {

    /**
     * 按账号查询用户
     */
    @Select("SELECT * FROM ck_user WHERE username = #{username}")
    User selectByUsername(@Param("username") String username);
}
