package com.librarymanagement.controller;
import com.librarymanagement.dto.FinePayment; import com.librarymanagement.entity.*; import com.librarymanagement.repository.*; import com.librarymanagement.service.*; import jakarta.validation.Valid; import org.springframework.security.access.prepost.PreAuthorize; import org.springframework.security.core.Authentication; import org.springframework.web.bind.annotation.*; import java.math.BigDecimal; import java.util.*;
@RestController @RequestMapping("/api/fines") public class FineController {
 private final FineRepository fines; private final FineService service; private final LibraryService library; private final AuditService audit;
 public FineController(FineRepository f,FineService s,LibraryService l,AuditService a){fines=f;service=s;library=l;audit=a;}
 @GetMapping("/my") @PreAuthorize("hasAnyRole('MEMBER','LIBRARIAN')") public List<Map<String,Object>> mine(Authentication a){service.assessOverdue();User u=library.user(a.getName());return service.mine(u.getId());}
 @GetMapping @PreAuthorize("hasRole('LIBRARIAN')") public List<Map<String,Object>> all(){service.assessOverdue();return fines.findAllByOrderByUpdatedAtDesc().stream().map(service::view).toList();}
 @PutMapping("/{id}/payment") @PreAuthorize("hasRole('LIBRARIAN')") public Map<String,Object> pay(@PathVariable Long id,@Valid @RequestBody FinePayment in,Authentication a,jakarta.servlet.http.HttpServletRequest req){return service.view(service.pay(id,in.amount(),a.getName(),req.getRemoteAddr(),false));}
 @PutMapping("/{id}/waive") @PreAuthorize("hasRole('LIBRARIAN')") public Map<String,Object> waive(@PathVariable Long id,Authentication a,jakarta.servlet.http.HttpServletRequest req){return service.view(service.pay(id,BigDecimal.ZERO,a.getName(),req.getRemoteAddr(),true));}
}

