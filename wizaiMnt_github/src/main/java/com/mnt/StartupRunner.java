package com.mnt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import com.mnt.controller.MonitorController;

@Component
public class StartupRunner implements ApplicationRunner {

    @Autowired
    private MonitorController monitorController;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        System.out.println("###초기 스타트 실행!!");
//        monitorController.createCheckList();
//        monitorController.createFoldersAndFiles();
    }
}