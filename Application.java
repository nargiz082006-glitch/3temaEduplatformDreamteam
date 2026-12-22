package eduplatform.infrastructure.config;

import eduplatform.application.usecase.*;
import eduplatform.domain.strategy.PointGrading;
import eduplatform.infrastructure.repository.*;
import eduplatform.infrastructure.security.Pbkdf2Hasher;
import eduplatform.presentation.controller.*;
import eduplatform.presentation.ui.*;
import javax.swing.*;
import java.awt.*;
public final class Application {
    private Application(){}
    public static void start(){
        SwingUtilities.invokeLater(()->{
            Theme.install();
            AuthController auth=new AuthController(new AuthService(new JdbcAccountRepository(),new Pbkdf2Hasher()));
            LearningService learning=new LearningService(new JdbcCourseRepository(),new JdbcAssignmentRepository(),new JdbcSubmissionRepository(),new PointGrading());
            JFrame frame=new JFrame("EduPlatform");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1220,800);frame.setMinimumSize(new Dimension(1020,690));frame.setLocationRelativeTo(null);
            Runnable[] showLogin=new Runnable[1];
            showLogin[0]=()->{frame.setContentPane(new LoginPanel(auth,user->{DashboardPanel dashboard=new DashboardPanel(new LearningController(learning,user),showLogin[0]);frame.setContentPane(dashboard);frame.revalidate();frame.repaint();dashboard.start();}));frame.revalidate();frame.repaint();};
            showLogin[0].run();frame.setVisible(true);
        });
    }
}
