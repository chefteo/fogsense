package com.fogsense.registry.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.Set;
import java.util.HashSet;

@Entity
@Table(name = "sites")
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 1000)
    private String description;

    @Column(nullable = false)
    private Instant createdAt;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
        name = "site_devices",

        joinColumns = @JoinColumn(
            name = "site_id"
        ),

        inverseJoinColumns = @JoinColumn(
            name = "device_id"
        ),

        uniqueConstraints = @UniqueConstraint(
            columnNames = {"site_id", "device_id"}
        ),

        indexes = @Index(
            name = "idx_site_devices_device",
            columnList = "device_id"
        )
    )
    private Set<Device> devices = new HashSet<>();


    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
        name = "site_members",

        joinColumns = @JoinColumn(
            name = "site_id"
        ),

        uniqueConstraints = @UniqueConstraint(
            columnNames = {"site_id", "user_id"}
        ),

        indexes = @Index(
            name = "idx_site_members_user",
            columnList = "user_id"
        )
    )
    @Column(
        name = "user_id",
        nullable = false,
        length = 255
    )
    private Set<String> members = new HashSet<>();


    protected Site() {
    }


    public Site(String name, String description) {

        this.name = name;
        this.description = description;
        this.createdAt = Instant.now();
    }


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Set<Device> getDevices() {
        return Set.copyOf(devices);
    }

    public Set<String> getMembers() {
        return Set.copyOf(members);
    }


    public void update(
            String name,
            String description) {

        this.name = name;
        this.description = description;
    }


    public boolean addDevice(Device device) {

        return devices.add(device);
    }

    public boolean removeDevice(Device device) {

        return devices.remove(device);
    }

    public boolean addMember(String userId) {

        return members.add(userId);
    }

    public boolean removeMember(String userId) {

        return members.remove(userId);
    }
}

