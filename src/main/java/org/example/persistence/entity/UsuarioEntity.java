package org.example.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Date;

@Entity
@Setter
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
//@Table(schema = "master", name = "SEG_USUARIO")
@Table(name = "SEG_USUARIO")
public class UsuarioEntity {

    @Id
    @Column(name = "USUARIO_ID")
//    @SequenceGenerator(name = "SEG_USUARIO_SEQ", sequenceName = "SEG_USUARIO_SEQ", allocationSize = 1, schema = "FGSEGURIDAD")
//    @GeneratedValue(generator = "SEG_USUARIO_SEQ", strategy = GenerationType.SEQUENCE)
    private String usuarioId;

    @Column(name = "NOMBRE")
    private String nombre;

    @Column(name = "APELLIDO")
    private String apellido;

    @Column(name = "CEDULA")
    private BigDecimal cedula;

    @Column(name = "ACTIVO")
    private String activo;

    @Column(name = "ESTADO_REGISTRO")
    private String estadoRegistro;

    @Column(name = "FECHA_CREACION")
    private Date fechaCreacion;

    @Column(name = "USUARIO_CREACION")
    private String usuarioCreacion;

    @Column(name = "FECHA_ULTIMA_MODIFICACION")
    private Date fechaUltimaModificacion;

    @Column(name = "USUARIO_ULTIMA_MODIFICACION")
    private String usuarioUltimaModificacion;

}
