package com.shop.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shop.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员Mapper接口
 *
 * @author claude
 * @since 2026-03-13
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

}
