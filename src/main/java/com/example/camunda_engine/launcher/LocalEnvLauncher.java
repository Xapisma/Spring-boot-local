package com.example.camunda_engine.launcher;

import com.example.camunda_engine.CamundaEngineApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.context.ConfigurableApplicationContext;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.UIManager;
import javax.swing.border.TitledBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.FlowLayout;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;

public class LocalEnvLauncher {

    private static final String BASE_URL = "http://localhost:8080";
    private static final String TASKLIST_URL = BASE_URL + "/camunda/app/tasklist/default/#/?filter=9bc89fc6-5f1e-11f1-9b7f-fc4cea6dba2a&sorting=%5B%7B%22sortBy%22:%22created%22,%22sortOrder%22:%22desc%22%7D%5D";
    private static final String COCKPIT_URL = BASE_URL + "/camunda/app/cockpit";
    private static final String H2_URL = BASE_URL + "/h2-console";
    private static final String TEST_URL = BASE_URL + "/api/mock/scenario/S1_OK_FIXED";
    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private volatile ConfigurableApplicationContext context;
    private final AtomicBoolean starting = new AtomicBoolean(false);
    private final Path logFile = initLogFile();

    private JLabel statusLabel;
    private JTextArea logs;
    private JButton startButton;
    private JButton stopButton;
    private JButton taskButton;
    private JButton cockpitButton;
    private JButton h2Button;

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing look and feel.
        }

        LocalEnvLauncher launcher = new LocalEnvLauncher();
        if (hasArg(args, "--self-test")) {
            launcher.runSelfTest();
            return;
        }
        SwingUtilities.invokeLater(launcher::createUi);
    }

    private static boolean hasArg(String[] args, String expected) {
        if (args == null) {
            return false;
        }
        for (String arg : args) {
            if (expected.equalsIgnoreCase(arg)) {
                return true;
            }
        }
        return false;
    }

    private void createUi() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) ->
            appendLog("Crash non capture sur thread " + thread.getName(), throwable));

        JFrame frame = new JFrame("Camunda Local Environment");
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(900, 560);
        frame.setLocationRelativeTo(null);

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(new EmptyBorder(12, 12, 8, 12));
        statusLabel = new JLabel("Status: stopped");
        statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        top.add(statusLabel, BorderLayout.WEST);

        JLabel title = new JLabel("Camunda Local Environment");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(new Color(32, 54, 92));
        top.add(title, BorderLayout.NORTH);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        startButton = new JButton("Demarrer");
        taskButton = new JButton("Ouvrir Tasklist");
        cockpitButton = new JButton("Ouvrir Cockpit");
        h2Button = new JButton("Ouvrir H2");
        stopButton = new JButton("Arreter");

        startButton.setBackground(new Color(198, 239, 206));
        taskButton.setBackground(new Color(221, 235, 247));
        cockpitButton.setBackground(new Color(221, 235, 247));
        h2Button.setBackground(new Color(221, 235, 247));
        stopButton.setBackground(new Color(255, 199, 206));

        taskButton.setEnabled(false);
        cockpitButton.setEnabled(false);
        h2Button.setEnabled(false);
        stopButton.setEnabled(false);

        startButton.addActionListener(e -> startEnvironment());
        stopButton.addActionListener(e -> stopEnvironment());
        taskButton.addActionListener(e -> openBrowser(TASKLIST_URL));
        cockpitButton.addActionListener(e -> openBrowser(COCKPIT_URL));
        h2Button.addActionListener(e -> openBrowser(H2_URL));

        buttons.add(startButton);
        buttons.add(taskButton);
        buttons.add(stopButton);
        buttons.add(cockpitButton);
        buttons.add(h2Button);
        top.add(buttons, BorderLayout.SOUTH);

        logs = new JTextArea();
        logs.setEditable(false);
        logs.setFont(new Font("Consolas", Font.PLAIN, 12));
        logs.setBorder(new TitledBorder("Logs runtime (diagnostic crash)"));

        frame.getContentPane().setLayout(new BorderLayout());
        frame.getContentPane().add(top, BorderLayout.NORTH);
        frame.getContentPane().add(new JScrollPane(logs), BorderLayout.CENTER);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                stopEnvironment();
            }
        });

        frame.setVisible(true);
        appendLog("Pret. Cliquez sur 'Demarrer'.");
        appendLog("Fichier log: " + logFile.toAbsolutePath());
        startEnvironment();
    }

    private void startEnvironment() {
        if (context != null || starting.get()) {
            appendLog("L'environnement est deja en cours de demarrage ou actif.");
            return;
        }
        starting.set(true);
        setStatus("starting");
        startButton.setEnabled(false);

        CompletableFuture.runAsync(() -> {
            try {
                appendLog("Demarrage Spring Boot/Camunda...");
                context = new SpringApplicationBuilder(CamundaEngineApplication.class)
                        .headless(false)
                        .run();

                waitForHttp(BASE_URL, 120);
                appendLog("Application en ligne sur " + BASE_URL);
                openBrowser(TASKLIST_URL);
                openBrowser(H2_URL);

                SwingUtilities.invokeLater(() -> {
                    setStatus("running");
                    taskButton.setEnabled(true);
                    cockpitButton.setEnabled(true);
                    h2Button.setEnabled(true);
                    stopButton.setEnabled(true);
                });
            } catch (Exception ex) {
                appendLog("Erreur au demarrage", ex);
                SwingUtilities.invokeLater(() -> {
                    setStatus("error");
                    startButton.setEnabled(true);
                    taskButton.setEnabled(false);
                    cockpitButton.setEnabled(false);
                    h2Button.setEnabled(false);
                    stopButton.setEnabled(false);
                });
            } finally {
                starting.set(false);
            }
        });
    }

    private void runSelfTest() {
        try {
            appendLog("SELF-TEST: demarrage environnement...");
            context = new SpringApplicationBuilder(CamundaEngineApplication.class)
                    .headless(true)
                    .run();

            waitForHttp(BASE_URL, 120);
            appendLog("SELF-TEST: application joignable sur " + BASE_URL);

            HttpClient client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(TEST_URL))
                    .timeout(Duration.ofSeconds(20))
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                appendLog("SELF-TEST KO: HTTP " + response.statusCode() + " -> " + response.body());
                System.exit(1);
                return;
            }

            appendLog("SELF-TEST OK: HTTP " + response.statusCode());
            appendLog("SELF-TEST OK: endpoint test repond correctement.");
            System.exit(0);
        } catch (Exception ex) {
            appendLog("SELF-TEST KO", ex);
            System.exit(1);
        } finally {
            try {
                if (context != null) {
                    context.close();
                    context = null;
                }
            } catch (Exception ex) {
                appendLog("SELF-TEST: erreur fermeture contexte", ex);
            }
        }
    }

    private synchronized void stopEnvironment() {
        if (context == null && !starting.get()) {
            return;
        }

        try {
            appendLog("Arret en cours...");
            if (context != null) {
                context.close();
                context = null;
            }
            setStatus("stopped");
            startButton.setEnabled(true);
            taskButton.setEnabled(false);
            cockpitButton.setEnabled(false);
            h2Button.setEnabled(false);
            stopButton.setEnabled(false);
            appendLog("Arret termine.");
        } catch (Exception ex) {
            appendLog("Erreur a l'arret", ex);
        }
    }

    private void waitForHttp(String url, int maxSeconds) throws Exception {
        long deadline = System.currentTimeMillis() + (maxSeconds * 1000L);
        while (System.currentTimeMillis() < deadline) {
            try {
                HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
                c.setConnectTimeout(1000);
                c.setReadTimeout(1000);
                c.setRequestMethod("GET");
                int code = c.getResponseCode();
                if (code >= 200 && code < 500) {
                    return;
                }
            } catch (Exception ignored) {
                // Retry until timeout.
            }
            Thread.sleep(1000);
        }
        throw new IllegalStateException("Timeout: application non disponible sur " + url);
    }

    private void openBrowser(String url) {
        try {
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(URI.create(url));
            }
        } catch (Exception ex) {
            appendLog("Impossible d'ouvrir le navigateur: " + ex.getMessage());
        }
    }

    private void setStatus(String status) {
        if (statusLabel != null) {
            statusLabel.setText("Status: " + status);
        }
    }

    private void appendLog(String msg) {
        String line = "[" + TS.format(LocalDateTime.now()) + "] " + msg;
        writeToFile(line);

        if (logs == null) {
            System.out.println(line);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            logs.append(line + System.lineSeparator());
            logs.setCaretPosition(logs.getDocument().getLength());
        });
    }

    private void appendLog(String msg, Throwable throwable) {
        appendLog(msg + ": " + throwable.getMessage());
        StringWriter sw = new StringWriter();
        throwable.printStackTrace(new PrintWriter(sw));
        String stack = sw.toString();
        for (String line : stack.split("\\R")) {
            if (!line.isBlank()) {
                appendLog("  " + line);
            }
        }
    }

    private Path initLogFile() {
        try {
            Path dir = Path.of(System.getProperty("user.home"), "CamundaLocalEnv", "logs");
            Files.createDirectories(dir);
            Path file = dir.resolve("launcher.log");
            if (!Files.exists(file)) {
                Files.createFile(file);
            }
            return file;
        } catch (Exception ex) {
            // Fallback in current working directory.
            return Path.of("launcher.log");
        }
    }

    private void writeToFile(String line) {
        try {
            Files.writeString(
                    logFile,
                    line + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (Exception ignored) {
            // Keep UI responsive even if file write fails.
        }
    }
}
