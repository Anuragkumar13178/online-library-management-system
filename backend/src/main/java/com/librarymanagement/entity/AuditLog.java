package com.librarymanagement.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="audit_logs", indexes={@Index(columnList="created_at"),@Index(columnList="actor_id")})
public class AuditLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="actor_id") private Long actorId;
    @Column(nullable=false,length=80) private String actor;
    @Column(nullable=false,length=80) private String action;
    @Column(nullable=false,length=80) private String entityType;
    @Column(length=80) private String entityId;
    @Column(length=1000) private String description;
    @Column(length=45) private String ipAddress;
    @Column(nullable=false,updatable=false) private Instant createdAt=Instant.now();
    protected AuditLog(){}
    public AuditLog(Long actorId,String actor,String action,String entityType,String entityId,String description,String ipAddress){this.actorId=actorId;this.actor=actor;this.action=action;this.entityType=entityType;this.entityId=entityId;this.description=description;this.ipAddress=ipAddress;}
    public Long getId(){return id;} public Long getActorId(){return actorId;} public String getActor(){return actor;} public String getAction(){return action;} public String getEntityType(){return entityType;} public String getEntityId(){return entityId;} public String getDescription(){return description;} public String getIpAddress(){return ipAddress;} public Instant getCreatedAt(){return createdAt;}
}

