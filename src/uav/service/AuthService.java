package uav.service;

import uav.dao.MissionDao;
import uav.dao.PilotDao;
import uav.entity.Pilot;
import uav.entity.enums.Role;

import java.util.List;

/**
 * 业务层：注册、登录与人员管理
 */
public class   AuthService {
    private final PilotDao pilotDao = new PilotDao();
    private final MissionDao missionDao = new MissionDao();

    /**
     * 飞手注册：校验工号与证书编号唯一，注册后角色固定为飞手
     */
    public Pilot register(Pilot pilot) {
        if (pilotDao.existsByPilotNo(pilot.getPilotNo())) {
            throw new IllegalArgumentException("工号已存在：" + pilot.getPilotNo());
        }
        if (pilotDao.existsByCertNo(pilot.getCertNo())) {
            throw new IllegalArgumentException("操作证书编号已被登记：" + pilot.getCertNo());
        }
        pilot.setRole(Role.PILOT);
        pilotDao.insert(pilot);
        return pilot;
    }

    /**
     * 登录：返回匹配的账号对象，失败抛出异常提示
     */
    public Pilot login(String pilotNo, String password) {
        Pilot pilot = pilotDao.findByPilotNo(pilotNo);
        if (pilot == null || !pilot.getPassword().equals(password)) {
            throw new IllegalArgumentException("工号或密码错误");
        }
        return pilot;
    }

    public List<Pilot> listAll() {
        return pilotDao.findAll();
    }

    /**
     * 设备管理员删除飞手：管理员账号不可删除，存在关联任务的飞手不可删除
     */
    public void deletePilot(String pilotNo) {
        Pilot pilot = pilotDao.findByPilotNo(pilotNo);
        if (pilot == null) {
            throw new IllegalArgumentException("人员不存在：" + pilotNo);
        }
        if (pilot.getRole() == Role.ADMIN) {
            throw new IllegalStateException("设备管理员账号不允许删除");
        }
        if (missionDao.existsByPilot(pilotNo)) {
            throw new IllegalStateException("该飞手存在关联任务，不能删除");
        }
        pilotDao.delete(pilotNo);
    }
}
