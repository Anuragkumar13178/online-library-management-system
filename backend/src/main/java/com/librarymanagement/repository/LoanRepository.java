package com.librarymanagement.repository;
import com.librarymanagement.entity.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.LocalDate; import java.util.*;
import jakarta.persistence.LockModeType;
public interface LoanRepository extends JpaRepository<Loan,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select l from Loan l where l.id=:id") Optional<Loan> lockById(@Param("id") Long id);
 List<Loan> findByMemberIdOrderByBorrowDateDesc(Long id); List<Loan> findAllByOrderByBorrowDateDesc(); long countByMemberIdAndStatus(Long id,LoanStatus status); long countByStatus(LoanStatus status);
 @Query("select l from Loan l where l.member.id=:member and l.status=:status and l.id=:id") Optional<Loan> findOwned(@Param("member")Long member,@Param("status")LoanStatus status,@Param("id")Long id);
 @Query("select l from Loan l where l.returnDate is null and l.dueDate<:today") List<Loan> overdue(@Param("today")LocalDate today);
 @Query("select l from Loan l where l.returnDate is null and l.dueDate<=:throughDate order by l.dueDate") List<Loan> dueForReminder(@Param("throughDate") LocalDate throughDate);
 @Query("select count(l) from Loan l where l.returnDate is null and l.dueDate<:today") long countOverdue(@Param("today")LocalDate today);
 @Query("select function('month', l.borrowDate), count(l) from Loan l where function('year', l.borrowDate)=:year group by function('month', l.borrowDate)") List<Object[]> borrowingByYear(@Param("year")int year);
 @Query("select function('month', l.returnDate), count(l) from Loan l where l.returnDate is not null and function('year', l.returnDate)=:year group by function('month', l.returnDate)") List<Object[]> returnsByYear(@Param("year")int year);
 @Query("select l.book.id, l.book.title, l.book.author, count(l) from Loan l group by l.book.id, l.book.title, l.book.author order by count(l) desc") List<Object[]> mostBorrowed(org.springframework.data.domain.Pageable pageable);
 @Query(value="select l.member.id, l.member.name, l.member.email, count(l) from Loan l group by l.member.id, l.member.name, l.member.email order by count(l) desc",countQuery="select count(distinct l.member.id) from Loan l") org.springframework.data.domain.Page<Object[]> memberActivity(org.springframework.data.domain.Pageable pageable);
}

