package com.librarymanagement.repository;
import com.librarymanagement.entity.*; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
public interface FineRepository extends JpaRepository<Fine,Long>{List<Fine> findByMemberIdOrderByUpdatedAtDesc(Long memberId); Optional<Fine> findByLoanId(Long loanId); long countByStatus(FineStatus status); List<Fine> findAllByOrderByUpdatedAtDesc(); @org.springframework.data.jpa.repository.Query("select coalesce(sum(f.outstandingAmount),0) from Fine f") java.math.BigDecimal totalOutstanding(); @org.springframework.data.jpa.repository.Query("select coalesce(sum(f.amountPaid),0) from Fine f") java.math.BigDecimal totalPaid();}

