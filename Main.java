import java.time.LocalDate;
import java.util.*;

// --- PADRÃO STRATEGY ---
interface XpStrategy {
    double calcular(Conteudo conteudo);
}

class XpCursoStrategy implements XpStrategy {
    @Override
    public double calcular(Conteudo conteudo) {
        return ((Curso) conteudo).getCargaHoraria() * 10d;
    }
}

class XpMentoriaStrategy implements XpStrategy {
    @Override
    public double calcular(Conteudo conteudo) {
        return 30d + 20d; 
    }
}

// --- PADRÃO SINGLETON ---
class BootcampManager {
    private static BootcampManager instancia;
    private Bootcamp bootcamp;

    private BootcampManager() {}

    public static synchronized BootcampManager getInstancia() {
        if (instancia == null) {
            instancia = new BootcampManager();
        }
        return instancia;
    }

    public void configurarBootcamp(Bootcamp bootcamp) {
        this.bootcamp = bootcamp;
    }

    public Bootcamp getBootcamp() {
        return bootcamp;
    }
}

// --- PADRÃO FACADE ---
class BootcampFacade {
    private BootcampManager manager = BootcampManager.getInstancia();

    public void matricularDev(Dev dev) {
        dev.inscreverBootcamp(manager.getBootcamp());
        System.out.println("Dev " + dev.getNome() + " matriculado com sucesso!");
    }

    public void realizarProgressao(Dev dev) {
        dev.progredir();
    }

    public void mostrarStatus(Dev dev) {
        System.out.println("\n--- STATUS DE " + dev.getNome().toUpperCase() + " ---");
        System.out.println("XP Total: " + dev.calcularTotalXp());
        System.out.println("Conteúdos Concluídos: " + dev.getConteudosConcluidos().size());
        System.out.println("------------------------------");
    }
}

// --- CLASSES DE DOMÍNIO ---
abstract class Conteudo {
    protected String titulo;
    protected XpStrategy strategy;
    public abstract double calcularXp();
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
}

class Curso extends Conteudo {
    private int cargaHoraria;
    public Curso() { this.strategy = new XpCursoStrategy(); }
    @Override
    public double calcularXp() { return strategy.calcular(this); }
    public int getCargaHoraria() { return cargaHoraria; }
    public void setCargaHoraria(int cargaHoraria) { this.cargaHoraria = cargaHoraria; }
}

class Mentoria extends Conteudo {
    public Mentoria() { this.strategy = new XpMentoriaStrategy(); }
    @Override
    public double calcularXp() { return strategy.calcular(this); }
}

class Bootcamp {
    private String nome;
    private Set<Conteudo> conteudos = new LinkedHashSet<>();
    private Set<Dev> devsInscritos = new HashSet<>();
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Set<Conteudo> getConteudos() { return conteudos; }
    public Set<Dev> getDevsInscritos() { return devsInscritos; }
}

class Dev {
    private String nome;
    private Set<Conteudo> conteudosInscritos = new LinkedHashSet<>();
    private Set<Conteudo> conteudosConcluidos = new LinkedHashSet<>();

    public void inscreverBootcamp(Bootcamp bootcamp) {
        this.conteudosInscritos.addAll(bootcamp.getConteudos());
        bootcamp.getDevsInscritos().add(this);
    }

    public void progredir() {
        var proximo = this.conteudosInscritos.stream().findFirst();
        if (proximo.isPresent()) {
            this.conteudosConcluidos.add(proximo.get());
            this.conteudosInscritos.remove(proximo.get());
        }
    }

    public double calcularTotalXp() {
        return this.conteudosConcluidos.stream()
                .mapToDouble(Conteudo::calcularXp)
                .sum();
    }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public Set<Conteudo> getConteudosConcluidos() { return conteudosConcluidos; }
}

// --- CLASSE PRINCIPAL ---
public class Main {
    public static void main(String[] args) {
        var curso = new Curso();
        curso.setTitulo("Java Design Patterns");
        curso.setCargaHoraria(8);

        var bootcamp = new Bootcamp();
        bootcamp.setNome("Bootcamp Java Developer");
        bootcamp.getConteudos().add(curso);

        BootcampManager.getInstancia().configurarBootcamp(bootcamp);

        var facade = new BootcampFacade();
        var dev = new Dev();
        dev.setNome("Seu Nome");

        facade.matricularDev(dev);
        facade.realizarProgressao(dev);
        facade.mostrarStatus(dev);
    }
}
