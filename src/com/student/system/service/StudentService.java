package com.student.system.service;

import com.student.system.dao.StudentDao;
import com.student.system.Student;

import java.util.List;

public class StudentService {
    private StudentDao studentDao = new StudentDao();

    public boolean addStudent(Student student) {
        if (studentDao.getStudentById(student.getId()) != null) {
            return false;
        }
        studentDao.addStudent(student);
        saveData();
        return true;
    }

    public boolean deleteStudent(String id) {
        if (studentDao.getStudentById(id) == null) {
            return false;
        }
        studentDao.deleteStudent(id);
        saveData();
        return true;
    }

    public boolean updateStudent(Student student) {
        if (studentDao.getStudentById(student.getId()) == null) {
            return false;
        }
        studentDao.updateStudent(student);
        saveData();
        return true;
    }

    public Student getStudentById(String id) {
        return studentDao.getStudentById(id);
    }

    // 改成返回 List，与 Dao 一致
    public List<Student> getAllStudents() {
        return studentDao.getAllStudents();
    }

    public void saveData() {
        System.out.println("正在保存数据到文件...");
        studentDao.saveToFile();
        System.out.println("数据已保存到文件！");
    }
    public void loadData() {
        System.out.println("正在从文件中加载数据...");
        studentDao.loadFromFile();
    }

    // 加打印方法，供 View 调用
    public void listAllStudents() {
        List<Student> list = getAllStudents();
        if (list.isEmpty()) {
            System.out.println("暂无学生信息！");
            return;
        }
        System.out.println("所有学生信息：");
        for (Student s : list) {
            System.out.println(s);
        }
    }
}
