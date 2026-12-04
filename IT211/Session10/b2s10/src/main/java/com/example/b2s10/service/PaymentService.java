package com.example.b2s10.service;

import com.example.b2s10.model.dto.PaymentRequest;
import com.example.b2s10.model.entity.Order;
import com.example.b2s10.model.entity.UserAccount;
import com.example.b2s10.repository.OrderRepository;
import com.example.b2s10.repository.UserAccountRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final OrderRepository orderRepository;
    private final UserAccountRepository accountRepository;

    @Transactional
    public String pay(PaymentRequest request) {

        try {

            log.info(
                    "Bắt đầu thanh toán orderId={}, userId={}, amount={}",
                    request.getOrderId(),
                    request.getUserId(),
                    request.getAmount()
            );

            if (request.getAmount() == 9999) {

                throw new RuntimeException("Đứt kết nối DB");
            }

            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> {

                        log.warn(
                                "Không tìm thấy order id={}",
                                request.getOrderId()
                        );

                        return new RuntimeException("Order không tồn tại");
                    });

            if (!order.getUser().getId().equals(request.getUserId())) {

                log.warn(
                        "User {} cố thanh toán order không thuộc sở hữu",
                        request.getUserId()
                );

                throw new RuntimeException(
                        "Không được thanh toán order của người khác"
                );
            }

            if ("PAID".equals(order.getStatus())) {

                log.warn(
                        "Order id={} đã được thanh toán trước đó",
                        order.getId()
                );

                throw new RuntimeException("Order đã được thanh toán");
            }

            UserAccount account = accountRepository
                    .findByUserId(request.getUserId())
                    .orElseThrow(() -> {

                        log.warn(
                                "Không tìm thấy tài khoản userId={}",
                                request.getUserId()
                        );

                        return new RuntimeException(
                                "Tài khoản không tồn tại"
                        );
                    });

            if (account.getBalance() < request.getAmount()) {

                log.warn(
                        "Số dư không đủ userId={}, balance={}, payment={}",
                        request.getUserId(),
                        account.getBalance(),
                        request.getAmount()
                );

                throw new RuntimeException("Số dư không đủ");
            }

            account.setBalance(
                    account.getBalance() - request.getAmount()
            );

            order.setStatus("PAID");

            accountRepository.save(account);
            orderRepository.save(order);

            log.info(
                    "Thanh toán thành công orderId={}, userId={}, remainBalance={}",
                    order.getId(),
                    request.getUserId(),
                    account.getBalance()
            );

            return "Thanh toán thành công";

        } catch (RuntimeException e) {

            log.error(
                    "Lỗi hệ thống khi thanh toán orderId={}, message={}",
                    request.getOrderId(),
                    e.getMessage(),
                    e
            );

            throw e;
        }
    }
}
