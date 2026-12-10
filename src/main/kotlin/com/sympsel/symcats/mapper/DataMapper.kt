package com.sympsel.symcats.mapper

import com.baomidou.mybatisplus.core.mapper.BaseMapper
import com.sympsel.symcats.model.entity.AdoptionApplicationEntity
import com.sympsel.symcats.model.entity.AnnouncementEntity
import com.sympsel.symcats.model.entity.ConsultationEntity
import com.sympsel.symcats.model.entity.ConsultationReplyEntity
import com.sympsel.symcats.model.entity.FileRecordEntity
import com.sympsel.symcats.model.entity.PetCategoryEntity
import com.sympsel.symcats.model.entity.PetEntity
import com.sympsel.symcats.model.entity.PetImageEntity
import com.sympsel.symcats.model.entity.UserEntity
import org.apache.ibatis.annotations.Mapper
import org.apache.ibatis.annotations.Param
import org.apache.ibatis.annotations.Select

/**
 * 用户表的数据访问接口。
 */
@Mapper
interface UserMapper : BaseMapper<UserEntity> {
    /**
     * 按用户名、手机号或邮箱查找未删除用户。
     */
    @Select(
        """
        SELECT *
        FROM sys_user
        WHERE deleted = 0
          AND (
            username = #{account}
            OR phone = #{account}
            OR email = #{account}
          )
        LIMIT 1
        """
    )
    fun findByAccount(@Param("account") account: String): UserEntity?
}

/**
 * 宠物分类表的数据访问接口。
 */
@Mapper
interface PetCategoryMapper : BaseMapper<PetCategoryEntity>

/**
 * 宠物表的数据访问接口。
 */
@Mapper
interface PetMapper : BaseMapper<PetEntity>

/**
 * 宠物图片表的数据访问接口。
 */
@Mapper
interface PetImageMapper : BaseMapper<PetImageEntity>

/**
 * 领养申请表的数据访问接口。
 */
@Mapper
interface AdoptionApplicationMapper : BaseMapper<AdoptionApplicationEntity>

/**
 * 公告表的数据访问接口。
 */
@Mapper
interface AnnouncementMapper : BaseMapper<AnnouncementEntity>

/**
 * 咨询表的数据访问接口。
 */
@Mapper
interface ConsultationMapper : BaseMapper<ConsultationEntity>

/**
 * 咨询回复表的数据访问接口。
 */
@Mapper
interface ConsultationReplyMapper : BaseMapper<ConsultationReplyEntity>

/**
 * 上传文件记录表的数据访问接口。
 */
@Mapper
interface FileRecordMapper : BaseMapper<FileRecordEntity>
