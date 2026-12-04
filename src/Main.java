import config.ApplicationContext;
import ui.ConsoleApplication;

void main() {
    ApplicationContext context = new ApplicationContext();
    new ConsoleApplication(context).start();
}