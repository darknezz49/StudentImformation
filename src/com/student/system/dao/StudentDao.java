package com.student.system.dao;

import com.student.system.Student;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDao {
    private List<Student> studentList = new ArrayList<>();
    private static final String FILE_PATH = "students.txt";  // 文件路径，可改成绝对路径如 "C:/data/students.txt"

    // 原方法：添加（加重复检查）
    public void addStudent(Student student) {
        if (getStudentById(student.getId()) != null) {
            System.out.println("学号 " + student.getId() + " 已存在，无法添加！");
            return;
        }
        studentList.add(student);
        System.out.println("添加成功！");
        // saveToFile();  // 可选：实时保存
    }

    // 原方法：删除
    public void deleteStudent(String id) {
        if (studentList.removeIf(student -> student.getId().equals(id))) {
            System.out.println("删除成功！");
        } else {
            System.out.println("学号 " + id + " 不存在，无法删除！");
        }
        // saveToFile();
    }

    // 原方法：更新
    public void updateStudent(Student updatedStudent) {
        for (int i = 0; i < studentList.size(); i++) {
            if (studentList.get(i).getId().equals(updatedStudent.getId())) {
                studentList.set(i, updatedStudent);
                System.out.println("更新成功！");
                // saveToFile();
                return;
            }
        }
        System.out.println("学号 " + updatedStudent.getId() + " 不存在，无法更新！");
    }

    // 原方法：查询
    public Student getStudentById(String id) {
        for (Student student : studentList) {
            if (student.getId().equals(id)) {
                return student;
            }
        }
        return null;
    }

    // 原方法：所有
    public List<Student> getAllStudents() {
        return new ArrayList<>(studentList);
    }

    // 新加：保存到文件
    public void saveToFile() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(FILE_PATH))) {
            for (Student s : studentList) {
                writer.write(s.getId() + "," + s.getName() + "," + s.getAge() + "," + s.getGender() + "," + s.getMajor());
                writer.newLine();
            }
            // System.out.println("数据已保存到文件！");  // 可选提示
        } catch (IOException e) {
            System.out.println("保存文件失败：" + e.getMessage());
            e.printStackTrace();
        }
    }

    // 新加：从文件加载
    public void loadFromFile() {
        studentList.clear();  // 清空内存旧数据
        try (BufferedReader reader = new BufferedReader(new FileReader(FILE_PATH))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;  // 跳空行
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    int age = Integer.parseInt(parts[2].trim());
                    String gender = parts[3].trim();
                    String major = parts[4].trim();
                    // 简单验证（可选跳过无效行）
                    Student s = new Student(id, name, age, gender, major);
                    studentList.add(s);
                }
            }
            // System.out.println("数据从文件加载成功！共 " + studentList.size() + " 条。");
        } catch (FileNotFoundException e) {
            System.out.println("无保存文件，启动新数据。");
        } catch (Exception e) {
            System.out.println("加载文件失败：" + e.getMessage());
        }
    }
}