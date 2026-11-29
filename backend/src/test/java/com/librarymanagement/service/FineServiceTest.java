package com.librarymanagement.service;

import org.junit.jupiter.api.Test;
import com.librarymanagement.entity.Fine;
import com.librarymanagement.entity.FineStatus;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FineServiceTest {
    private FineService service(BigDecimal perDay,int grace){return new FineService(null,null,perDay,grace,null,null);}
    @Test void noFineBeforeDueOrOnDueDate(){var s=service(new BigDecimal("2.50"),0);var due=LocalDate.of(2026,1,10);assertEquals(new BigDecimal("0.00"),s.calculate(due,due.minusDays(1)));assertEquals(new BigDecimal("0.00"),s.calculate(due,due));}
    @Test void chargesEachDayAfterDueDate(){var s=service(new BigDecimal("2.50"),0);assertEquals(new BigDecimal("7.50"),s.calculate(LocalDate.of(2026,1,10),LocalDate.of(2026,1,13)));}
    @Test void gracePeriodDoesNotChargeWithinConfiguredDays(){var s=service(new BigDecimal("1.00"),2);var due=LocalDate.of(2026,1,10);assertEquals(new BigDecimal("0.00"),s.calculate(due,due.plusDays(2)));assertEquals(new BigDecimal("1.00"),s.calculate(due,due.plusDays(3)));}
    @Test void paymentsUpdateOutstandingBalanceAndStatus(){Fine fine=new Fine();fine.assess(new BigDecimal("5.00"),LocalDate.of(2026,1,13));fine.pay(new BigDecimal("2.00"));assertEquals(FineStatus.PARTIALLY_PAID,fine.getStatus());assertEquals(new BigDecimal("3.00"),fine.getOutstandingAmount());fine.pay(new BigDecimal("3.00"));assertEquals(FineStatus.PAID,fine.getStatus());assertEquals(new BigDecimal("0.00"),fine.getOutstandingAmount());}
    @Test void waiverClearsBalanceAndPreventsFurtherPayment(){Fine fine=new Fine();fine.assess(new BigDecimal("5.00"),LocalDate.of(2026,1,13));fine.waive();assertEquals(FineStatus.WAIVED,fine.getStatus());assertEquals(new BigDecimal("0.00"),fine.getOutstandingAmount());org.junit.jupiter.api.Assertions.assertThrows(IllegalStateException.class,()->fine.pay(new BigDecimal("1.00")));}
}

