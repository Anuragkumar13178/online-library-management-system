package com.librarymanagement.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name="fines", uniqueConstraints=@UniqueConstraint(columnNames="loan_id"), indexes=@Index(columnList="member_id"))
public class Fine {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="loan_id", nullable=false) private Loan loan;
    @ManyToOne(optional=false, fetch=FetchType.EAGER) @JoinColumn(name="member_id", nullable=false) private User member;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal amount=BigDecimal.ZERO;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal amountPaid=BigDecimal.ZERO;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal outstandingAmount=BigDecimal.ZERO;
    @Enumerated(EnumType.STRING) @Column(nullable=false, length=20) private FineStatus status=FineStatus.UNPAID;
    @Column(nullable=false) private LocalDate assessedThrough;
    @Column(nullable=false, updatable=false) private Instant createdAt=Instant.now();
    @Column(nullable=false) private Instant updatedAt=Instant.now();
    public Long getId(){return id;} public Loan getLoan(){return loan;} public void setLoan(Loan v){loan=v;}
    public User getMember(){return member;} public void setMember(User v){member=v;}
    public BigDecimal getAmount(){return amount;} public BigDecimal getAmountPaid(){return amountPaid;} public BigDecimal getOutstandingAmount(){return outstandingAmount;}
    public FineStatus getStatus(){return status;} public LocalDate getAssessedThrough(){return assessedThrough;}
    public void assess(BigDecimal total, LocalDate through){amount=total;assessedThrough=through;recalculate();}
    public void pay(BigDecimal payment){if(status==FineStatus.WAIVED||status==FineStatus.PAID)throw new IllegalStateException("This fine is already settled.");if(payment==null||payment.signum()<=0||payment.compareTo(outstandingAmount)>0)throw new IllegalArgumentException("Payment must be greater than zero and no more than the outstanding amount.");amountPaid=amountPaid.add(payment);recalculate();}
    public void waive(){if(status==FineStatus.PAID||status==FineStatus.WAIVED)throw new IllegalStateException("This fine is already settled.");outstandingAmount=BigDecimal.ZERO.setScale(2);status=FineStatus.WAIVED;updatedAt=Instant.now();}
    private void recalculate(){outstandingAmount=amount.subtract(amountPaid).max(BigDecimal.ZERO);status=outstandingAmount.signum()==0?FineStatus.PAID:amountPaid.signum()>0?FineStatus.PARTIALLY_PAID:FineStatus.UNPAID;updatedAt=Instant.now();}
}

