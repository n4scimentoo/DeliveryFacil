package deliveryfacil.audit;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ============================================================
 *  PADRÃO: SINGLETON  (criacional)
 * ============================================================
 * ONDE: log de auditoria usado por fábricas, estoque, pagamentos, observadores,
 *       fachada e proxy.
 *
 * POR QUÊ: todas as partes do sistema precisam escrever na MESMA lista de
 *       eventos. Se cada classe criasse o seu próprio log, o administrador não
 *       teria uma visão única do que aconteceu. O Singleton garante que existe
 *       exatamente uma instância e dá a todos um ponto global de acesso.
 *
 * COMO: construtor privado + atributo estático + {@link #getInstancia()}.
 *       O método é {@code synchronized} para continuar correto com várias threads.
 */
public final class AuditLog {

    // [SINGLETON] a única instância, criada sob demanda (lazy)
    private static AuditLog instancia;

    private final List<AuditRecord> registros = new ArrayList<>();

    // [SINGLETON] construtor privado: ninguém de fora consegue fazer "new AuditLog()"
    private AuditLog() {
    }

    // [SINGLETON] ponto de acesso global à instância única
    public static synchronized AuditLog getInstancia() {
        if (instancia == null) {
            instancia = new AuditLog();
        }
        return instancia;
    }

    /** Registra um evento informando quem o gerou (ex.: "Pagamento", "Proxy"). */
    public synchronized void registrar(String origem, String mensagem) {
        registros.add(new AuditRecord(origem, mensagem));
    }

    /** Sobrecarga: registra um evento do próprio sistema, sem informar a origem. */
    public void registrar(String mensagem) {
        registrar("Sistema", mensagem);
    }

    /** Cópia somente leitura: o log só cresce, ninguém apaga ou edita registros. */
    public synchronized List<AuditRecord> getRegistros() {
        return Collections.unmodifiableList(new ArrayList<>(registros));
    }

    public synchronized int quantidade() {
        return registros.size();
    }
}
