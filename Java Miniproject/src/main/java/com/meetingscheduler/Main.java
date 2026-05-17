package com.meetingscheduler;

import com.meetingscheduler.api.ApiServer;

public class Main {
    public static void main(String[] args) throws Exception {
        ApplicationContext ctx = new ApplicationContext();
        
        ApiServer server = new ApiServer(8080, ctx);
        server.start();
        
        System.out.println("Meeting Scheduler API running on http://localhost:8080");
        System.out.println("Frontend at: file:///C:/Users/Admin/OneDrive/Desktop/MERN%20stack/java%20miniproject/frontend/index.html");
    }
}