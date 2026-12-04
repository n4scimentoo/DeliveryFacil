package deliveryfacil.audit;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Uma linha do log de auditoria. Imutável: depois de criada, não pode ser alterada. */
public final class AuditRecord {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final LocalDateTime momento;
    private final String origem;
    private final String mensagem;

    AuditRecord(String origem, String mensagem) {
        this.momento = LocalDateTime.now();
        this.origem = origem;
        this.mensagem = mensagem;
    }

    public LocalDateTime getMomento() {
        return momento;
    }

    public String getOrigem() {
        return origem;
    }

    public String getMensagem() {
        return mensagem;
    }

    @Override
    public String toString() {
        return String.format("%s | %-19s | %s", momento.format(FORMATO), origem, mensagem);
    }
}
