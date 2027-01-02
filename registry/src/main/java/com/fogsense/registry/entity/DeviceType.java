
package com.fogsense.registry.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;

@Entity
@Table(
    name = "device_types",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {
                "device_type",
                "device_version"
            }
        )
    }
)
public class DeviceType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_type", nullable = false)
    private String type;

    @Column(name = "device_version", nullable = false)
    private int version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(
        nullable = false,
        columnDefinition = "jsonb"
    )
    private Map<String, Object> specification;


    protected DeviceType() {
    }


    public DeviceType(
            String type,
            int version,
            Map<String, Object> specification) {

        this.type = type;

        this.version = version;

        this.specification = specification;
    }


    public Long getId() {

        return id;
    }

    public String getType() {

        return type;
    }

    public int getVersion() {

        return version;
    }

    public Map<String, Object> getSpecification() {

        return specification;
    }
}
