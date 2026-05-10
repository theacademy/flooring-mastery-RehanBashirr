package com.wileyedge.flooringmastery;

import com.wileyedge.flooringmastery.controller.FlooringController;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.ClassPathXmlApplicationContext;

public class App {

    public static void main(String[] args) {

        // Create Spring application context
        // Spring reads configuration from applicationContext.xml
        ApplicationContext ctx =
                new ClassPathXmlApplicationContext(
                        "applicationContext.xml");

        // Ask Spring for the controller object (bean)
        // Spring automatically creates and injects all dependencies
        // needed by the controller
        FlooringController controller =
                ctx.getBean(
                        "controller",
                        FlooringController.class);

        // Start the application
        controller.run();
    }
}