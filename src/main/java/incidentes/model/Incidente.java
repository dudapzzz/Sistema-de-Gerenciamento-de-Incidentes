package incidentes.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.hibernate.Hibernate;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "incidente")
public class Incidente{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long codigo;

    @UuidGenerator
    @Column(name = "uuid", unique = true, updatable = false, nullable = false)
    private UUID uuid;

    @NotBlank(message = "Título é obrigatório")
    @Size(min = 5, max = 255,
            message = "O título deve ter entre 5 e 255 caracteres")
    @Column(nullable = false, length = 255)
    private String titulo;

    @NotBlank(message = "Descrição é obrigatória")
    @Size(min = 10, message = "A descrição deve ter pelo menos 10 caracteres")
    @Column(nullable = false, length = 255)
    private String descricao;

    @NotNull(message = "criticidade é obrigatória")
    @Enumerated(EnumType.STRING)
    @Column(name = "criticidade", nullable = false, length = 255)
    private Criticidade criticidade;

    @Column(name = "data_incidente")
    private LocalDateTime dataIncidente;


    @NotNull(message = "Status é obrigatório")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 255)
    private StatusIncidente status;

    @Column(length = 100)
    private String responsavel;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    public Incidente(){
        this.dataIncidente = LocalDateTime.now();
        this.status = StatusIncidente.NAO_RESOLVIDO;
    }

    public String getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(String responsavel) {
        this.responsavel = responsavel;
    }

    public Long getCodigo() {
        return codigo;
    }

    public void setCodigo(Long codigo) {
        this.codigo = codigo;
    }

    public UUID getUuid() {
        return uuid;
    }

    public void setUuid(UUID uuid) {
        this.uuid = uuid;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public Criticidade getCriticidade() {
        return criticidade;
    }

    public void setCriticidade(Criticidade criticidade) {
        this.criticidade = criticidade;
    }

    public LocalDateTime getDataIncidente() {
        return dataIncidente;
    }

    public void setDataIncidente(LocalDateTime dataIncidente) {
        this.dataIncidente = dataIncidente;
    }

    public StatusIncidente getStatus() {
        return status;
    }

    public void setStatus(StatusIncidente status) {
        this.status = status;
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

        Incidente incidente = (Incidente) o;

        return uuid != null && uuid.equals(incidente.uuid);
    }

    @Override
    public int hashCode() {
        return Hibernate.getClass(this).hashCode();
    }
}

