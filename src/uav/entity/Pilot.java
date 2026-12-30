package uav.entity;

import uav.entity.enums.Role;

/**
 * 飞手 / 设备管理员账号
 */
public class Pilot {
    private String pilotNo;   // 工号（主键）
    private String name;      // 姓名
    private String certNo;    // 操作证书编号（唯一）
    private String phone;     // 联系方式
    private String password;  // 登录密码
    private Role role;        // 角色

    public Pilot() {
    }

    public String getPilotNo() {
        return pilotNo;
    }

    public void setPilotNo(String pilotNo) {
        this.pilotNo = pilotNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCertNo() {
        return certNo;
    }

    public void setCertNo(String certNo) {
        this.certNo = certNo;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
