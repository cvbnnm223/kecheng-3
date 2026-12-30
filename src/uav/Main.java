package uav;

import uav.entity.Pilot;
import uav.ui.LoginUI;
import uav.ui.MainMenuUI;

/**
 * 程序入口：登录 → 按角色进入主菜单 → 退出登录后回到登录界面
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("        无人机管理系统的设计与实现");
        System.out.println("==========================================");
        LoginUI loginUI = new LoginUI();
        while (true) {
            Pilot pilot = loginUI.show();
            if (pilot == null) {
                System.out.println("已退出系统，再见！hhhhhhhhhh");
                break;
            }
            new MainMenuUI(pilot).show();
        }
    }
}
