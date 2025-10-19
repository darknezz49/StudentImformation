package com.student.system;

import com.student.system.gui.StudentGUI;
import com.student.system.service.StudentService;
import com.student.system.view.StudentView;

public class Main {
    public static void main(String[] args) {
        StudentService service = new StudentService();
        service.loadData();//加载到共享 service

        new StudentGUI( service);

        //传给 view
        StudentView view = new StudentView(service);
        view.showMenu();
    }
}