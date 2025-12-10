public class App {
    public static void main(String[] args) throws Exception {
        // Sử dụng SwingUI cho giao diện đồ họa (hoặc ConsoleUI nếu muốn console)
        if (args.length > 0 && args[0].equals("console")) {
            ConsoleUI ui = new ConsoleUI();
            ui.start();
        } else {
            SwingUI.main(args);
        }
    }
}
