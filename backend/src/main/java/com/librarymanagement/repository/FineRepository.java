package com.librarymanagement.repository;
import com.librarymanagement.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FineRepository extends JpaRepository<Fine,Long>{
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE) @org.springframework.data.jpa.repository.Query("select f from Fine f where f.id=:id") Optional<Fine> lockById(@org.springframework.data.repository.query.Param("id") Long id);
 @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE) @org.springframework.data.jpa.repository.Query("select f from Fine f where f.loan.id=:loanId") Optional<Fine> lockByLoanId(@org.springframework.data.repository.query.Param("loanId") Long loanId);
 List<Fine> findByMemberIdOrderByUpdatedAtDesc(Long memberId); Optional<Fine> findByLoanId(Long loanId); long countByStatus(FineStatus status); List<Fine> findAllByOrderByUpdatedAtDesc(); @org.springframework.data.jpa.repository.Query("select coalesce(sum(f.outstandingAmount),0) from Fine f") java.math.BigDecimal totalOutstanding(); @org.springframework.data.jpa.repository.Query("select coalesce(sum(f.amountPaid),0) from Fine f") java.math.BigDecimal totalPaid();}

