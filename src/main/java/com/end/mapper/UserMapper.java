package com.end.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.end.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

/**
 * 用户Mapper接口
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
    
    /**
     * 根据手机号查询用户
     */
    @Select("SELECT * FROM user WHERE phone = #{phone} AND deleted = 0")
    User selectByPhone(String phone);
    
    /**
     * 根据微信openid查询用户
     */
    @Select("SELECT * FROM user WHERE wechat_openid = #{openid} AND deleted = 0")
    User selectByWechatOpenid(String openid);
}
