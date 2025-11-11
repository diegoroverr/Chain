import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

class LogMessage {
    String nivel;
    String mensagem;
    LocalDateTime timestamp;

    public LogMessage(String nivel, String mensagem) {
        this.nivel = nivel;
        this.mensagem = mensagem;
        this.timestamp = LocalDateTime.now();
    }
}

interface LogHandler {
    void setProximo(LogHandler proximo);
    void processarLog(LogMessage log);
}

abstract class BaseHandler implements LogHandler {
    protected LogHandler proximo;

    public void setProximo(LogHandler proximo) {
        this.proximo = proximo;
    }
}

class DebugHandler extends BaseHandler {
    public void processarLog(LogMessage log) {
        if (log.nivel.equalsIgnoreCase("DEBUG")) {
            System.out.println("[DEBUG] " + log.timestamp + " - " + log.mensagem);
        } else if (proximo != null) proximo.processarLog(log);
    }
}

class InfoHandler extends BaseHandler {
    private List<LogMessage> logsInfo = new ArrayList<>();

    public void processarLog(LogMessage log) {
        if (log.nivel.equalsIgnoreCase("INFO")) {
            logsInfo.add(log);
        } else if (proximo != null) proximo.processarLog(log);
    }

    public void mostrarLogs() {
        for (LogMessage l : logsInfo) {
            System.out.println("[INFO] " + l.timestamp + " - " + l.mensagem);
        }
    }
}

class WarningHandler extends BaseHandler {
    public void processarLog(LogMessage log) {
        if (log.nivel.equalsIgnoreCase("WARNING")) {
            try (FileWriter fw = new FileWriter("warnings.txt", true)) {
                fw.write("[WARNING] " + log.timestamp + " - " + log.mensagem + "\n");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else if (proximo != null) proximo.processarLog(log);
    }
}

class ErrorHandler extends BaseHandler {
    public void processarLog(LogMessage log) {
        if (log.nivel.equalsIgnoreCase("ERROR")) {
            System.out.println("[EMAIL ENVIADO] Erro crítico: " + log.mensagem);
        } else if (proximo != null) proximo.processarLog(log);
    }
}

public class Main {
    public static void main(String[] args) {
        DebugHandler debug = new DebugHandler();
        InfoHandler info = new InfoHandler();
        WarningHandler warning = new WarningHandler();
        ErrorHandler error = new ErrorHandler();

        debug.setProximo(info);
        info.setProximo(warning);
        warning.setProximo(error);

        debug.processarLog(new LogMessage("DEBUG", "Variável x = 10"));
        debug.processarLog(new LogMessage("INFO", "Sistema iniciado"));
        debug.processarLog(new LogMessage("WARNING", "Uso alto de memória"));
        debug.processarLog(new LogMessage("ERROR", "Falha ao conectar ao servidor"));

        System.out.println("\nLogs armazenados (INFO):");
        info.mostrarLogs();
    }
}
