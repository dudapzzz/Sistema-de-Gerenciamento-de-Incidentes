package incidentes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.hibernate.Hibernate;
import org.hibernate.annotations.UuidGenerator;

import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name= "ativo")
public class Ativo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @UuidGenerator
    @Column(name = "uuid", unique = true, updatable = false, nullable = false)
    private UUID uuid;

    @NotBlank(message= "Nome é obrigatório")
    @Column(nullable = false, length = 255)
    private String nome;

    @NotNull(message = "Tipo é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)
    private TipoAtivo tipo;

    @Column(name = "ip_ou_url", length = 255)
    private String ipOuUrl;

    @NotNull(message = "criticidade é obrigatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)
    private Criticidade criticidade;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Ativo(){
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getUuid() {return uuid;}

    public void setUuid(UUID uuid) {this.uuid = uuid;}

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public TipoAtivo getTipo() {
        return tipo;
    }

    public void setTipo(TipoAtivo tipo) {
        this.tipo = tipo;
    }

    public String getIpOuUrl() {
        return ipOuUrl;
    }

    public void setIpOuUrl(String ipOuUrl) {
        this.ipOuUrl = ipOuUrl;
    }

    public Criticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(Criticidade criticidade) {
        this.criticidade = criticidade;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || Hibernate.getClass(this) != Hibernate.getClass(o)) {
            return false;
        }

        Ativo ativo = (Ativo) o;

        return uuid != null && uuid.equals(ativo.uuid);
    }

    // Mantém o hashCode estável durante o ciclo de vida da entidade.
    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}
