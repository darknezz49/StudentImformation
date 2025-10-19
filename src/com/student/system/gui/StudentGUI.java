package com.student.system.gui;

import com.student.system.Student;
import com.student.system.service.StudentService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.List;

public class StudentGUI {
    private StudentService service;  // 共享 Service
    private JFrame frame;
    private JTextField idField, nameField, ageField, genderField, majorField;
    private JTable table;  // 表格显示
    private DefaultTableModel tableModel;  // 表格数据模型

    // 构造函数：注入 Service
    public StudentGUI(StudentService service) {
        this.service = service;
        initGUI();  // 初始化界面
    }

    private void initGUI() {
        frame = new JFrame("学生管理系统 GUI版");
        frame.setSize(600, 700);  // 窗口大小
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());  // 布局：上输入，中按钮，下表格

        // 上部：输入面板
        JPanel inputPanel = new JPanel(new GridLayout(6, 2, 10, 10));  // 6行2列
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        inputPanel.add(new JLabel("学号 (12位数字):"));
        idField = new JTextField();
        inputPanel.add(idField);

        inputPanel.add(new JLabel("姓名:"));
        nameField = new JTextField();
        inputPanel.add(nameField);

        inputPanel.add(new JLabel("年龄 (15-50):"));
        ageField = new JTextField();
        inputPanel.add(ageField);

        inputPanel.add(new JLabel("性别 (男/女):"));
        genderField = new JTextField();
        inputPanel.add(genderField);

        inputPanel.add(new JLabel("专业:"));
        majorField = new JTextField();
        inputPanel.add(majorField);

        // 中部：按钮面板
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("添加学生");
        addButton.addActionListener(e -> addStudentAction());  // 点击调用添加
        buttonPanel.add(addButton);

        JButton listButton = new JButton("查看所有学生");
        listButton.addActionListener(e -> listAllStudentsAction());  // 点击查看
        buttonPanel.add(listButton);

        //可加更多按钮（如删除）
        JButton deleteButton = new JButton("删除学生");
        deleteButton.addActionListener(e -> deleteStudentAction());
        buttonPanel.add(deleteButton);

        // 下部：表格初始化
        String[] columnNames = {"学号", "姓名", "年龄", "性别", "专业"};
        tableModel = new DefaultTableModel(columnNames, 0);  // 初始0行
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);  // 填满高度
        JScrollPane scrollPane = new JScrollPane(table);  // 可滚动

        // 组装窗口
        frame.add(inputPanel, BorderLayout.NORTH);
        frame.add(buttonPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);

        frame.setVisible(true);  // 显示窗口
    }

    // 添加动作
    private void addStudentAction() {
        String id = idField.getText().trim();
        String name = nameField.getText().trim();
        String ageStr = ageField.getText().trim();
        String gender = genderField.getText().trim();
        String major = majorField.getText().trim();

        // 验证输入
        String error = validateInput(id, name, ageStr, gender, major);
        if (error != null) {
            JOptionPane.showMessageDialog(frame, "添加失败：" + error, "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int age = Integer.parseInt(ageStr);
        Student student = new Student(id, name, age, gender, major);
        if (service.addStudent(student)) {
            JOptionPane.showMessageDialog(frame, "添加成功！\n" + student, "成功",
                    JOptionPane.INFORMATION_MESSAGE);
            clearFields();  // 清空输入
            service.saveData();  // 实时保存到文件
            listAllStudentsAction();  // 刷新表格
        } else {
            JOptionPane.showMessageDialog(frame, "添加失败：学号已存在！", "错误",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    // 删除动作
    private void deleteStudentAction() {
        String id = idField.getText().trim();//获取输入的学号

        if (id == null || !id.matches("[0-9]{12}")){
            JOptionPane.showMessageDialog(frame, "请输入12位学号！", "错误", JOptionPane.ERROR_MESSAGE);
            return;
        }
        //加确认逻辑
        int confirm = JOptionPane.showConfirmDialog(frame, "确定要删除学号为" + id + "的记录吗？",
                "确认删除", JOptionPane.YES_NO_OPTION,
        JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            JOptionPane.showMessageDialog(frame, "取消删除！", "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        //调用Service删除
        if (service.deleteStudent(id)) {
            JOptionPane.showMessageDialog(frame, "删除成功！学号：" + id, "成功",
                    JOptionPane.INFORMATION_MESSAGE);
            service.saveData();
            listAllStudentsAction();//刷新表格
            clearFields();//清空输入
        }else  {
            JOptionPane.showMessageDialog(frame, "删除失败：学号不存在！", "错误",
                    JOptionPane.ERROR_MESSAGE);

        }
    }

    // 查看所有动作（刷新表格）
    private void listAllStudentsAction() {
        // 清空旧行
        tableModel.setRowCount(0);

        List<Student> students = service.getAllStudents();
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(frame, "无学生数据！", "提示",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // 添加新行到表格
        for (Student s : students) {
            Object[] rowData = {s.getId(), s.getName(), s.getAge(), s.getGender(), s.getMajor()};
            tableModel.addRow(rowData);
        }
    }

    // 验证输入（你的规则）
    private String validateInput(String id, String name, String ageStr, String gender, String major) {
        if (id == null || !id.matches("[0-9]{12}")) return "学号无效：必须正好12位数字！";
        if (name == null || name.trim().isEmpty()) return "姓名不能为空！";
        try {
            int age = Integer.parseInt(ageStr);
            if (age < 15 || age > 50) return "年龄必须在15-50岁之间！";
        } catch (NumberFormatException e) {
            return "年龄必须是数字！";
        }
        if (!gender.equals("男") && !gender.equals("女")) return "性别必须是'男'或'女'！";
        if (major == null || major.trim().isEmpty()) return "专业不能为空！";
        return null;  // 通过
    }

    // 清空输入框
    private void clearFields() {
        idField.setText("");
        nameField.setText("");
        ageField.setText("");
        genderField.setText("");
        majorField.setText("");
    }

    // main 方法（测试用，或在 Main.java 调用）
    public static void main(String[] args) {
        StudentService service = new StudentService();
        service.loadData();  // 从文件加载数据
        new StudentGUI(service);
    }
}