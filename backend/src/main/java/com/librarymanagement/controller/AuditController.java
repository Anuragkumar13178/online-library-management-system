package com.librarymanagement.controller;
import com.librarymanagement.service.AuditService; import org.springframework.data.domain.PageRequest; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/api/audit-logs") @PreAuthorize("hasRole('LIBRARIAN')") public class AuditController {
 private final AuditService audit; public AuditController(AuditService a){audit=a;}
 @GetMapping public Map<String,Object> list(@RequestParam(defaultValue="0")int page,@RequestParam(defaultValue="25")int size,@RequestParam(required=false)String action,@RequestParam(required=false)String entityType){var result=audit.search(action,entityType,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(100,size)),org.springframework.data.domain.Sort.by("createdAt").descending()));return Map.of("content",result.getContent().stream().map(x->Map.of("id",x.getId(),"actorId",x.getActorId()==null?0:x.getActorId(),"actor",x.getActor(),"action",x.getAction(),"entityType",x.getEntityType(),"entityId",x.getEntityId()==null?"":x.getEntityId(),"description",x.getDescription()==null?"":x.getDescription(),"ipAddress",x.getIpAddress()==null?"":x.getIpAddress(),"createdAt",x.getCreatedAt())).toList(),"page",result.getNumber(),"totalPages",result.getTotalPages(),"totalElements",result.getTotalElements());}
}

