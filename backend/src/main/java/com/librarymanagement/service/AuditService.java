package com.librarymanagement.service;
import com.librarymanagement.entity.AuditLog; import com.librarymanagement.repository.*; import org.springframework.data.domain.*; import org.springframework.data.jpa.domain.Specification; import org.springframework.stereotype.Service;
@Service public class AuditService {
 private static final org.slf4j.Logger logger=org.slf4j.LoggerFactory.getLogger(AuditService.class);
 private final AuditLogRepository logs; private final UserRepository users;
 public AuditService(AuditLogRepository l,UserRepository u){logs=l;users=u;}
 public void record(String email,String action,String type,Object id,String description,String ip){try{Long actorId=email==null?null:users.findByEmail(email).map(u->u.getId()).orElse(null);logs.save(new AuditLog(actorId,actorId==null?(email==null?"SYSTEM":"UNKNOWN"):"USER-"+actorId,action,type,id==null?null:String.valueOf(id),description,ip));}catch(RuntimeException ex){logger.warn("Audit event could not be stored (action={}, entityType={}).",action,type);}}
 public Page<AuditLog> search(String action,String type,Pageable page){Specification<AuditLog>s=Specification.where(null);if(action!=null&&!action.isBlank())s=s.and((r,q,b)->b.equal(r.get("action"),action));if(type!=null&&!type.isBlank())s=s.and((r,q,b)->b.equal(r.get("entityType"),type));return logs.findAll(s,page);}
}

