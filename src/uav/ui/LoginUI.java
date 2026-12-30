package uav.ui;

import uav.entity.Pilot;
import uav.service.AuthService;
import uav.util.ConsoleUtil;

/**
 * 界面层：登录与注册
 */
public class LoginUI {
    private final AuthService authService = new AuthService();

    /**
     * 显示登录/注册界面；返回 null 表示退出系统
     */
    public Pilot show() {
        while (true) {
            System.out.println();
            System.out.println("========== 无人机管理系统 ==========");
            System.out.println("  1. 登录");
            System.out.println("  2. 飞手注册");
            System.out.println("  0. 退出系统");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    Pilot pilot = login();
                    if (pilot != null) {
                        return pilot;
                    }
                    break;
                case "2":
                    register();
                    break;
                case "0":
                    return null;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private Pilot login() {
        String pilotNo = ConsoleUtil.readRequired("请输入工号：");
        String password = ConsoleUtil.readRequired("请输入密码：");
        try {
            Pilot pilot = authService.login(pilotNo, password);
            System.out.println("  登录成功，欢迎 " + pilot.getName() + "（" + pilot.getRole().getLabel() + "）");
            return pilot;
        } catch (RuntimeException e) {
            System.out.println("  登录失败：" + e.getMessage());
            return null;
        }
    }

    private void register() {
        System.out.println("---------- 飞手注册 ----------");
        Pilot pilot = new Pilot();
        pilot.setPilotNo(ConsoleUtil.readRequired("请输入工号："));
        pilot.setName(ConsoleUtil.readRequired("请输入姓名："));
        pilot.setCertNo(ConsoleUtil.readRequired("请输入操作证书编号："));
        pilot.setPhone(ConsoleUtil.readRequired("请输入联系方式："));
        pilot.setPassword(ConsoleUtil.readRequired("请输入密码："));
        try {
            authService.register(pilot);
            System.out.println("  注册成功！角色：" + pilot.getRole().getLabel() + "，请返回登录。");
        } catch (RuntimeException e) {
            System.out.println("  注册失败：" + e.getMessage());
        }
    }
}
