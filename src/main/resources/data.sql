INSERT IGNORE INTO sys_user
    (id, username, password_hash, nickname, phone, email, avatar_url, gender, bio,
     role, status, status_remark, last_login_at, created_at, updated_at, deleted)
VALUES
    (1839200012345678901, 'petlover', '$2a$10$Zuixrf5WTRWI5vYrdvCXAuvBj7976V8lTEeHAD9rIxJs/uUVEjmwS', '小爱', '13800138000',
     'petlover@example.com', NULL, 'FEMALE', '有稳定住所和养宠经验', 'USER', 'ACTIVE',
     NULL, '2026-12-07 09:30:00', '2026-10-01 10:00:00', '2026-12-07 09:30:00', 0),
    (1839200012345678902, 'lindaxiao', '$2a$10$.K7yMKc0pvUKM3110zGEDeM6yWkqW3/DFrJ9DPJWIYY6/TVIfxm4m', '林晓', '13900139000',
     'linda@example.com', NULL, 'FEMALE', '喜欢猫，希望给它稳定的家。', 'USER', 'ACTIVE',
     NULL, '2026-12-06 19:20:00', '2026-11-02 14:30:00', '2026-12-06 19:20:00', 0),
    (1839200012345678903, 'wangxm', '$2a$10$bGWQfHCukHCtMC7Ja9We/.pXhgY2mfyXs0w7grmJ/hO2jzrv9SOXW', '王小满', '13700137000',
     'wangxm@example.com', NULL, 'MALE', '周末喜欢带狗散步。', 'USER', 'ACTIVE',
     NULL, '2026-12-05 08:50:00', '2026-11-08 11:10:00', '2026-12-05 08:50:00', 0),
    (1839200012345678904, 'disabled_user', '$2a$10$qEFbhs3uKCSQ8Rm0xvrW0OLmbRIP.fFGukkFd.cGGWajll.nW0y7O', '已停用用户', '13600136000',
     'disabled@example.com', NULL, 'UNKNOWN', NULL, 'USER', 'DISABLED',
     '联调停用账号', NULL, '2026-11-10 16:40:00', '2026-12-01 10:00:00', 0),
    (1839200012345678999, 'admin', '$2a$10$/VsTY.UFW4fguuVbbQWmWOL7GbgRTDjQVm0WldRVmkhhlgaZa/WT.', '平台管理员', '13500135000',
     'admin@symcats.local', NULL, 'UNKNOWN', '平台运营与审核账号', 'ADMIN', 'ACTIVE',
     NULL, '2026-12-07 08:00:00', '2026-09-01 09:00:00', '2026-12-07 08:00:00', 0);

UPDATE sys_user
SET password_hash = '$2a$10$Zuixrf5WTRWI5vYrdvCXAuvBj7976V8lTEeHAD9rIxJs/uUVEjmwS'
WHERE username = 'petlover' AND password_hash = 'Pet@123456';

UPDATE sys_user
SET password_hash = '$2a$10$.K7yMKc0pvUKM3110zGEDeM6yWkqW3/DFrJ9DPJWIYY6/TVIfxm4m'
WHERE username = 'lindaxiao' AND password_hash = 'Pet@123456';

UPDATE sys_user
SET password_hash = '$2a$10$bGWQfHCukHCtMC7Ja9We/.pXhgY2mfyXs0w7grmJ/hO2jzrv9SOXW'
WHERE username = 'wangxm' AND password_hash = 'Pet@123456';

UPDATE sys_user
SET password_hash = '$2a$10$qEFbhs3uKCSQ8Rm0xvrW0OLmbRIP.fFGukkFd.cGGWajll.nW0y7O'
WHERE username = 'disabled_user' AND password_hash = 'Pet@123456';

UPDATE sys_user
SET password_hash = '$2a$10$/VsTY.UFW4fguuVbbQWmWOL7GbgRTDjQVm0WldRVmkhhlgaZa/WT.'
WHERE username = 'admin' AND password_hash = 'Admin@123456';

INSERT IGNORE INTO pet_category
    (id, name, description, icon_url, sort_order, enabled, created_at, updated_at, deleted)
VALUES
    (1839200012345679001, '猫咪', '适合家庭饲养的猫科宠物', '/uploads/2026/12/cat.png',
     1, 1, '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679002, '狗狗', '需要陪伴与规律户外活动的犬类宠物', '/uploads/2026/12/dog.png',
     2, 1, '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679003, '兔子', '安静、适合室内固定区域活动的小宠', '/uploads/2026/12/rabbit.png',
     3, 1, '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679004, '历史分类', '仅供管理端联调使用的停用分类', NULL,
     4, 0, '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0);

INSERT IGNORE INTO pet
    (id, category_id, name, breed, gender, age_months, weight_kg, color, health_status,
     vaccinated, sterilized, description, adoption_requirements, cover_url, status,
     version, created_at, updated_at, deleted)
VALUES
    (1839200012345679101, 1839200012345679001, '团子', '中华田园猫', 'FEMALE', 10, 3.60,
     '橘白', 'HEALTHY', 1, 0, '亲人、活泼，已经适应室内生活。喜欢晒太阳，也愿意主动靠近人。',
     '有稳定住所，全家同意领养；接受首次家访和后续线上回访，不散养、不弃养。',
     '/uploads/2026/12/tuanzi-cover.jpg', 'AVAILABLE', 0,
     '2026-12-05 10:30:00', '2026-12-06 09:20:00', 0),
    (1839200012345679102, 1839200012345679002, '豆包', '柯基', 'MALE', 24, 10.20,
     '黄白', 'HEALTHY', 1, 1, '性格热情，喜欢散步和玩球，对陌生人也很友好。',
     '每天至少两次户外活动，有稳定时间陪伴，不接受长期笼养。',
     '/uploads/2026/12/doubao-cover.jpg', 'AVAILABLE', 0,
     '2026-12-04 15:20:00', '2026-12-06 10:00:00', 0),
    (1839200012345679103, 1839200012345679001, '奶昔', '布偶猫', 'FEMALE', 8, 2.80,
     '海双', 'OBSERVATION', 1, 0, '安静慢热，熟悉环境后会主动撒娇，适合有耐心的领养人。',
     '环境安静，有独立生活空间；需继续跟进皮肤观察情况。',
     '/uploads/2026/12/naixi-cover.jpg', 'AVAILABLE', 0,
     '2026-12-03 11:10:00', '2026-12-05 14:00:00', 0),
    (1839200012345679104, 1839200012345679003, '雪球', '垂耳兔', 'MALE', 12, 1.90,
     '奶油白', 'HEALTHY', 0, 1, '安静亲人，饮食规律，喜欢在固定区域活动。',
     '需要安全围栏和每日新鲜牧草，不接受散放于无人看管区域。',
     '/uploads/2026/12/xueqiu-cover.jpg', 'AVAILABLE', 0,
     '2026-12-02 16:30:00', '2026-12-05 09:00:00', 0),
    (1839200012345679105, 1839200012345679001, '米粒', '中华田园猫', 'MALE', 18, 4.20,
     '狸花', 'HEALTHY', 1, 1, '已完成领养，用于展示已领养状态。',
     '室内饲养，封窗，科学喂养。', '/uploads/2026/11/mili-cover.jpg', 'ADOPTED', 0,
     '2026-11-20 10:00:00', '2026-11-28 14:20:00', 0),
    (1839200012345679106, 1839200012345679003, '灰灰', '侏儒兔', 'UNKNOWN', 6, 1.10,
     '灰色', 'TREATMENT', 0, 0, '草稿数据，正在补充健康记录。', NULL, NULL, 'DRAFT', 0,
     '2026-12-07 08:40:00', '2026-12-07 08:40:00', 0);

INSERT IGNORE INTO pet_image
    (id, pet_id, image_url, sort_order, created_at, updated_at, deleted)
VALUES
    (1839200012345679501, 1839200012345679101, '/uploads/2026/12/tuanzi-1.jpg', 0,
     '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679502, 1839200012345679101, '/uploads/2026/12/tuanzi-2.jpg', 1,
     '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679503, 1839200012345679102, '/uploads/2026/12/doubao-1.jpg', 0,
     '2026-12-04 15:20:00', '2026-12-04 15:20:00', 0),
    (1839200012345679504, 1839200012345679103, '/uploads/2026/12/naixi-1.jpg', 0,
     '2026-12-03 11:10:00', '2026-12-03 11:10:00', 0),
    (1839200012345679505, 1839200012345679104, '/uploads/2026/12/xueqiu-1.jpg', 0,
     '2026-12-02 16:30:00', '2026-12-02 16:30:00', 0),
    (1839200012345679506, 1839200012345679105, '/uploads/2026/11/mili-1.jpg', 0,
     '2026-11-20 10:00:00', '2026-11-20 10:00:00', 0);

INSERT IGNORE INTO adoption_application
    (id, pet_id, applicant_id, contact_phone, occupation, housing_type, family_agreed,
     has_pet_experience, current_pet_description, daily_care_plan, emergency_plan,
     accept_home_visit, accept_follow_up, status, review_remark, reviewer_id, reviewed_at,
     version, created_at, updated_at, deleted)
VALUES
    (1839200012345679201, 1839200012345679102, 1839200012345678901, '13800138000',
     '软件工程师', 'RENTED', 1, 1, '目前没有其他宠物', '工作日早晚喂食和互动，周末定期清洁。',
     '出差时由同住家人照顾，紧急情况联系附近宠物医院。', 1, 1, 'PENDING',
     NULL, NULL, NULL, 0, '2026-12-05 10:30:00', '2026-12-05 10:30:00', 0),
    (1839200012345679202, 1839200012345679105, 1839200012345678901, '13800138000',
     '软件工程师', 'RENTED', 1, 1, '无', '室内科学喂养，每日互动并定期体检。',
     '同住家人可提供照护，附近医院已确认。', 1, 1, 'APPROVED',
     '资料完整，符合领养条件', 1839200012345678999, '2026-11-28 14:20:00', 0,
     '2026-11-25 09:00:00', '2026-11-28 14:20:00', 0),
    (1839200012345679203, 1839200012345679104, 1839200012345678901, '13800138000',
     '软件工程师', 'RENTED', 1, 0, NULL, '固定区域活动，每日补充牧草。',
     '联系同住家人并前往异宠医院。', 1, 1, 'CANCELLED', NULL, NULL, NULL, 0,
     '2026-11-19 09:10:00', '2026-11-19 09:30:00', 0),
    (1839200012345679204, 1839200012345679101, 1839200012345678902, '13900139000',
     '设计师', 'OWNED', 1, 1, '无', '居家办公，可全天观察饮食和精神状态。',
     '家人共同照护，已联系附近宠物医院。', 1, 1, 'PENDING', NULL, NULL, NULL, 0,
     '2026-12-06 10:30:00', '2026-12-06 10:30:00', 0);

INSERT IGNORE INTO announcement
    (id, title, summary, content, cover_url, pinned, status, published_at,
     created_by, updated_by, created_at, updated_at, deleted)
VALUES
    (1839200012345679301, '冬季宠物照护提示', '降温期间请留意宠物保暖、饮水和室内通风。',
     '气温下降时，请为宠物准备温暖、干燥的休息区域，并保持清洁饮水。使用取暖设备时注意防烫与通风。',
     '/uploads/2026/12/notice-cover.jpg', 1, 'PUBLISHED', '2026-12-05 10:30:00',
     1839200012345678999, NULL, '2026-12-05 09:00:00', '2026-12-05 10:30:00', 0),
    (1839200012345679302, '周末线下领养见面会报名', '本周六 14:00 在市民中心举办，可提前预约。',
     '本次见面会将展示待领养宠物。请提前预约，并携带有效身份证件。现场请遵守工作人员引导。',
     '/uploads/2026/12/event-cover.jpg', 0, 'PUBLISHED', '2026-12-04 16:00:00',
     1839200012345678999, NULL, '2026-12-04 14:00:00', '2026-12-04 16:00:00', 0),
    (1839200012345679303, '领养申请材料填写指南', '居住情况、家庭成员意见和照护计划需要真实填写。',
     '申请前请确认家庭所有成员同意领养，并根据实际照护安排填写计划。平台会核对关键材料。',
     NULL, 0, 'PUBLISHED', '2026-12-02 09:30:00', 1839200012345678999, NULL,
     '2026-12-01 17:00:00', '2026-12-02 09:30:00', 0),
    (1839200012345679304, '待发布：平台志愿者招募', '管理端草稿数据。',
     '志愿者招募公告草稿，用于联调后台编辑、发布和下线流程。', NULL, 0, 'DRAFT', NULL,
     1839200012345678999, NULL, '2026-12-07 08:00:00', '2026-12-07 08:00:00', 0);

INSERT IGNORE INTO consultation
    (id, user_id, category, subject, content, visibility, status, last_reply_at,
     created_at, updated_at, deleted)
VALUES
    (1839200012345679401, 1839200012345678901, 'ADOPTION', '领养后需要准备什么？',
     '第一次领养猫咪，需要提前准备哪些用品？', 'PUBLIC', 'ANSWERED',
     '2026-12-05 11:00:00', '2026-12-05 10:30:00', '2026-12-05 11:00:00', 0),
    (1839200012345679402, 1839200012345678903, 'PET_CARE', '换粮期间软便怎么办？',
     '狗狗换粮第五天出现轻微软便，需要立刻停止换粮吗？', 'PUBLIC', 'PENDING',
     NULL, '2026-12-06 18:20:00', '2026-12-06 18:20:00', 0),
    (1839200012345679403, 1839200012345678901, 'ACCOUNT', '如何修改绑定手机号？',
     '我的手机号发生变化，想更新账号绑定信息。', 'PRIVATE', 'ANSWERED',
     '2026-12-04 15:20:00', '2026-12-04 14:40:00', '2026-12-04 15:20:00', 0),
    (1839200012345679404, 1839200012345678902, 'OTHER', '已经解决，申请关闭',
     '该咨询仅用于展示关闭状态。', 'PRIVATE', 'CLOSED', NULL,
     '2026-12-03 13:10:00', '2026-12-03 14:00:00', 0);

INSERT IGNORE INTO consultation_reply
    (id, consultation_id, sender_id, sender_role, content, created_at, updated_at, deleted)
VALUES
    (1839200012345679411, 1839200012345679401, 1839200012345678999, 'ADMIN',
     '建议先准备猫砂盆、猫粮、饮水碗和航空箱。刚到家的前三天尽量保持环境安静。',
     '2026-12-05 11:00:00', '2026-12-05 11:00:00', 0),
    (1839200012345679413, 1839200012345679403, 1839200012345678999, 'ADMIN',
     '可在个人资料页修改手机号，系统会校验新号码是否已被占用。',
     '2026-12-04 15:20:00', '2026-12-04 15:20:00', 0);
