package uav.ui;

import uav.entity.Drone;
import uav.entity.enums.DeviceStatus;
import uav.service.DroneService;
import uav.util.ConsoleUtil;

import java.util.List;

/**
 * 界面层：无人机档案
 */
public class DroneUI {
    private final DroneService droneService = new DroneService();

    /** 设备管理员：增删改查 + 状态维护 */
    public void showForAdmin() {
        while (true) {
            System.out.println();
            System.out.println("---------- 无人机档案管理 ----------");
            System.out.println("  1. 查看档案列表");
            System.out.println("  2. 添加档案");
            System.out.println("  3. 修改档案");
            System.out.println("  4. 删除档案");
            System.out.println("  5. 设置设备状态（启停）");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    printList(droneService.listAll());
                    break;
                case "2":
                    add();
                    break;
                case "3":
                    update();
                    break;
                case "4":
                    delete();
                    break;
                case "5":
                    changeStatus();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    /** 飞手：只读查询 */
    public void showForPilot() {
        while (true) {
            System.out.println();
            System.out.println("---------- 无人机档案查询 ----------");
            System.out.println("  1. 查看全部");
            System.out.println("  2. 按编号查询");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    printList(droneService.listAll());
                    break;
                case "2":
                    search();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    private void add() {
        Drone drone = new Drone();
        drone.setDroneNo(ConsoleUtil.readRequired("请输入无人机编号："));
        drone.setModel(ConsoleUtil.readRequired("请输入型号："));
        drone.setPayloadKg(ConsoleUtil.readDouble("请输入载重（kg）："));
        drone.setEnduranceMin(ConsoleUtil.readInt("请输入续航（分钟）："));
        drone.setDepartment(ConsoleUtil.readRequired("请输入所属部门："));
        drone.setStatus(DeviceStatus.AVAILABLE);
        try {
            droneService.add(drone);
            System.out.println("  添加成功，初始状态：可用");
        } catch (RuntimeException e) {
            System.out.println("  添加失败：" + e.getMessage());
        }
    }

    private void update() {
        String droneNo = ConsoleUtil.readRequired("请输入要修改的无人机编号：");
        try {
            Drone drone = droneService.find(droneNo);
            drone.setModel(ConsoleUtil.readRequired("请输入新型号："));
            drone.setPayloadKg(ConsoleUtil.readDouble("请输入新载重（kg）："));
            drone.setEnduranceMin(ConsoleUtil.readInt("请输入新续航（分钟）："));
            drone.setDepartment(ConsoleUtil.readRequired("请输入新所属部门："));
            droneService.update(drone);
            System.out.println("  修改成功！");
        } catch (RuntimeException e) {
            System.out.println("  修改失败：" + e.getMessage());
        }
    }

    private void delete() {
        String droneNo = ConsoleUtil.readRequired("请输入要删除的无人机编号：");
        if (!ConsoleUtil.confirm("确认删除编号为 " + droneNo + " 的无人机？")) {
            System.out.println("  已取消删除。");
            return;
        }
        try {
            droneService.delete(droneNo);
            System.out.println("  删除成功！");
        } catch (RuntimeException e) {
            System.out.println("  删除失败：" + e.getMessage());
        }
    }

    private void changeStatus() {
        String droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
        System.out.println("  1. 可用   2. 维修中   3. 停用");
        String choice = ConsoleUtil.read("请选择状态：");
        DeviceStatus status;
        switch (choice) {
            case "1":
                status = DeviceStatus.AVAILABLE;
                break;
            case "2":
                status = DeviceStatus.MAINTENANCE;
                break;
            case "3":
                status = DeviceStatus.DISABLED;
                break;
            default:
                System.out.println("  无效选项！");
                return;
        }
        try {
            droneService.changeStatus(droneNo, status);
            System.out.println("  状态已更新为：" + status.getLabel());
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void search() {
        String droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
        try {
            printOne(droneService.find(droneNo));
        } catch (RuntimeException e) {
            System.out.println("  查询失败：" + e.getMessage());
        }
    }

    private void printList(List<Drone> list) {
        if (list.isEmpty()) {
            System.out.println("  暂无无人机档案。");
            return;
        }
        for (Drone drone : list) {
            printOne(drone);
        }
    }

    private void printOne(Drone drone) {
        System.out.println("  " + drone.getDroneNo() + " | " + drone.getModel()
                + " | 载重 " + drone.getPayloadKg() + "kg | 续航 " + drone.getEnduranceMin() + "分钟"
                + " | " + drone.getStatus().getLabel() + " | " + drone.getDepartment());
    }
}
