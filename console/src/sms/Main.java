package sms;

import sms.ui.ConsoleApp;

/** Entry point for the Student Management System. */
public class Main {
    public static void main(String[] args) {
        ConsoleApp app = new ConsoleApp();
        if (args.length > 0 && "--demo".equalsIgnoreCase(args[0])) {
            app.loadDemoData();
            System.out.println("Demo data loaded.");
        }
        app.run();
    }
}
