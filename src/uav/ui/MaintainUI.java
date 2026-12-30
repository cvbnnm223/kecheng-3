package uav.ui;

import uav.entity.MaintainRecord;
import uav.entity.enums.MaintainType;
import uav.service.MaintainService;
import uav.util.ConsoleUtil;

import java.time.LocalDate;
import java.util.List;

/**
 * 界面层：维护保养
 */
public class MaintainUI {
    private final MaintainService maintainService = new MaintainService();

    /** 设备管理员：登记、完成维修、到期提醒、查看全部 */
    public void showForAdmin() {
        while (true) {
            System.out.println();
            System.out.println("---------- 维护保养管理 ----------");
            System.out.println("  1. 登记保养/维修");
            System.out.println("  2. 完成维修");
            System.out.println("  3. 到期提醒");
            System.out.println("  4. 查看全部记录");
            System.out.println("  0. 返回");
            String choice = ConsoleUtil.read("请选择：");
            switch (choice) {
                case "1":
                    add();
                    break;
                case "2":
                    finishRepair();
                    break;
                case "3":
                    listReminders();
                    break;
                case "4":
                    listAll();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("  无效选项，请重新输入！");
            }
        }
    }

    /** 到期提醒：飞手与管理员均可查看 */
    public void listReminders() {
        System.out.println("---------- 维护到期提醒（7 天内）----------");
        List<MaintainRecord> list = maintainService.listReminders();
        if (list.isEmpty()) {
            System.out.println("  暂无即将到期或已超期的保养记录。");
            return;
        }
        LocalDate today = LocalDate.now();
        for (MaintainRecord record : list) {
            String tag = record.getNextDate().isBefore(today) ? "已超期" : "即将到期";
            System.out.println("  [" + tag + "] " + record.getDroneNo() + " | " + record.getType().getLabel()
                    + " | 上次日期:" + ConsoleUtil.format(record.getMaintainDate())
                    + " | 下次到期:" + ConsoleUtil.format(record.getNextDate())
                    + " | 费用:" + record.getCost());
        }
    }

    private void add() {
        System.out.println("---------- 登记保养/维修 ----------");
        String droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
        System.out.println("  1. 保养   2. 维修");
        String choice = ConsoleUtil.read("请选择类型：");
        MaintainType type;
        if ("1".equals(choice)) {
            type = MaintainType.MAINTAIN;
        } else if ("2".equals(choice)) {
            type = MaintainType.REPAIR;
        } else {
            System.out.println("  无效选项！");
            return;
        }
        LocalDate date = ConsoleUtil.readDate("请输入维护日期");
        double cost = ConsoleUtil.readDouble("请输入费用（元）：");
        LocalDate nextDate = ConsoleUtil.readDateOptional("请输入下次到期日");
        try {
            MaintainRecord record = maintainService.add(droneNo, type, date, cost, nextDate);
            System.out.println("  登记成功，记录编号：" + record.getRecordNo()
                    + "，下次到期日：" + ConsoleUtil.format(record.getNextDate()));
            if (type == MaintainType.REPAIR) {
                System.out.println("  设备状态已置为“维修中”，维修完成后请执行“完成维修”。");
            }
        } catch (RuntimeException e) {
            System.out.println("  登记失败：" + e.getMessage());
        }
    }

    private void finishRepair() {
        String droneNo = ConsoleUtil.readRequired("请输入无人机编号：");
        try {
            maintainService.finishRepair(droneNo);
            System.out.println("  维修已完成，设备状态恢复为“可用”。");
        } catch (RuntimeException e) {
            System.out.println("  操作失败：" + e.getMessage());
        }
    }

    private void listAll() {
        List<MaintainRecord> list = maintainService.listAll();
        if (list.isEmpty()) {
            System.out.println("  暂无维护记录。");
            return;
        }
        for (MaintainRecord record : list) {
            System.out.println("  " + record.getRecordNo() + " | " + record.getDroneNo()
                    + " | " + record.getType().getLabel()
                    + " | " + ConsoleUtil.format(record.getMaintainDate())
                    + " | 费用:" + record.getCost()
                    + " | 下次到期:" + ConsoleUtil.format(record.getNextDate()));
        }
    }
}
