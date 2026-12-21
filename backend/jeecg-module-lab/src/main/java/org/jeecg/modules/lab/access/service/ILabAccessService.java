package org.jeecg.modules.lab.access.service;

import com.baomidou.mybatisplus.extension.service.IService;
import org.jeecg.modules.lab.access.entity.LabAccess;

import java.util.List;

/**
 * @Description: 实验室安全准入资格 Service
 * @Author: 毕业设计（基于 JeecgBoot 3.9.5 开发）
 * @Date: 2026-03-01
 * @Version: V1.0
 */
public interface ILabAccessService extends IService<LabAccess> {

    /**
     * 新增或编辑准入资格（服务端统一做字段校验与冗余字段回填）
     *
     * @param access 准入资格实体
     * @return 保存后的主键ID
     */
    String saveMain(LabAccess access);

    /**
     * 准入校验：判断用户是否具备指定实验室的准入资格
     *
     * @param userId 用户ID
     * @param roomId 实验室ID
     * @return true=具备准入资格
     */
    boolean checkAccess(String userId, String roomId);

    /**
     * 查询 30 天内即将到期的有效资格
     *
     * @return 准入资格列表
     */
    List<LabAccess> listExpiring();

    /**
     * 刷新失效资格：把 expire_time < 当前时间 且 access_status='1' 的记录置为 "0"
     *
     * @return 被置为失效的记录数
     */
    int refreshExpired();
}
