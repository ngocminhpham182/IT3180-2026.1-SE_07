package com.example.bluemoon.repository;

import com.example.bluemoon.model.PaymentReceiptDetail;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PaymentReceiptDetailRepository extends JpaRepository<PaymentReceiptDetail, Long> {

    List<PaymentReceiptDetail> findByReceipt_IdIn(List<Long> receiptIds);
}
