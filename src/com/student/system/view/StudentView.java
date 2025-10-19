package com.student.system.view;

import com.student.system.service.StudentService;
import com.student.system.Student;

import java.util.InputMismatchException;
import java.util.Scanner;

public class StudentView {
    //private StudentService studentService = new StudentService();

    private StudentService studentService;
    private Scanner scanner = new Scanner(System.in);

    public StudentView(StudentService service){

        this.studentService = service;
    }
    public StudentView() {
        this.studentService = new StudentService();
    }


    public void showMenu() {
        while (true) {
            System.out.println("1. 添加学生");
            System.out.println("2. 删除学生");
            System.out.println("3. 修改学生");
            System.out.println("4. 查询学生");
            System.out.println("5. 查看所有学生");
            System.out.println("6. 退出");
            System.out.print("请选择操作：");

            int choice = 0;
            try {
                choice = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("输入必须是数字！");
                scanner.nextLine();
                continue;
            }
            scanner.nextLine(); // 消耗换行

            switch (choice) {
                case 1:
                    addStudent();
                    break;
                case 2:
                    deleteStudent();
                    break;
                case 3:
                    updateStudent();
                    break;
                case 4:
                    queryStudent();
                    break;
                case 5:
                    studentService.listAllStudents();
                    break;
                case 6:
                    studentService.saveData();
                    System.out.println("退出系统");
                    scanner.close();
                    return;
                default:
                    System.out.println("无效选择，请重新输入");
            }
        }
    }

    private void addStudent() {
        System.out.print("输入学号：");
        String id = scanner.nextLine();
        System.out.print("输入姓名：");
        String name = scanner.nextLine();
        System.out.print("输入年龄：");
        int age = getIntInput("年龄");
        System.out.print("输入性别：");
        String gender = scanner.nextLine();
        System.out.print("输入专业：");
        String major = scanner.nextLine();

        String validationError = validateStudentInput(id, name, age, gender, major);
        if (validationError != null) {
            System.out.println("添加失败" + validationError);
            return;  //无效输入，跳过处理
        }

        Student student = new Student(id, name, age, gender, major);
        if (studentService.addStudent(student)) {
            System.out.println("添加成功！");
        } else {
            System.out.println("添加失败：学号已存在！");
        }
    }

    private void deleteStudent() {
        System.out.print("输入学号：");
        String id = scanner.nextLine();
        Student student = studentService.getStudentById(id);
        if (student == null) {
            System.out.println("学号不存在！");
            return;
        }
        System.out.println("确定删除" + student.getName() +"?(y/n):");
        String confirm = scanner.nextLine();
        if (!confirm.equalsIgnoreCase("y")){
            System.out.println("取消删除！");
            return;
        }
        if (studentService.deleteStudent(id)) {
            System.out.println("删除成功！");
        } else {
            System.out.println("删除失败！");
        }
    }

    private void updateStudent() {
        System.out.print("输入学号：");
        String id = scanner.nextLine();
        Student original = studentService.getStudentById(id);
        if (original == null) {
            System.out.println("学号不存在，无法修改！");
            return;
        }
        System.out.print("输入新姓名（原：" + original.getName() + "）：");
        String name = scanner.nextLine();
        System.out.print("输入新年龄（原：" + original.getAge() + "）：");
        int age = getIntInput("年龄");
        System.out.print("输入新性别（原：" + original.getGender() + "）：");
        String gender = scanner.nextLine();
        System.out.print("输入新专业（原：" + original.getMajor() + "）：");
        String major = scanner.nextLine();

        String validationError = validateStudentInput(id, name, age, gender, major);
        if (validationError != null) {
            System.out.println("修改失败" + validationError);
            return;  //无效输入，跳过处理
        }

        Student updated = new Student(id, name, age, gender, major);
        if (studentService.updateStudent(updated)) {
            System.out.println("修改成功！");
        } else {
            System.out.println("修改失败！");
        }
    }

    private void queryStudent() {
        System.out.print("输入学号：");
        String id = scanner.nextLine();
        Student student = studentService.getStudentById(id);
        if (student != null) {
            System.out.println("查询结果：" + student);
        } else {
            System.out.println("学号 " + id + " 不存在！");
        }
    }

    private int getIntInput(String fieldName) {
        try {
            int value = scanner.nextInt();
            scanner.nextLine(); // 消耗
            return value;
        } catch (InputMismatchException e) {
            System.out.println(fieldName + "必须是数字！");
            scanner.nextLine();
            return 0;//无效值
        }
    }

    private String validateStudentInput(String id, String name, int age, String gender, String major) {
        if (id == null || !id.matches("[0-9]{12}")){
            return "学号无效！必须是12位数字！";
        }
        if (name == null || name.isEmpty()) {
            return "姓名不能为空！";
        }
        if (age <= 15 || age > 50) {
            return "年龄无效！必须是15~50的数字！";
        }
        if (!gender.equals("男") && !gender.equals("女")){
            return "性别无效！必须是“男”或“女”！";
        }
        if (major == null || major.isEmpty()) {
            return "专业不能为空！";
        }
        return null;
    }
}