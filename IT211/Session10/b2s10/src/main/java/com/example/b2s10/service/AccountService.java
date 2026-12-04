package com.example.b2s10.service;

import com.example.b2s10.model.dto.CreateAccountRequest;
import com.example.b2s10.model.entity.User;
import com.example.b2s10.model.entity.UserAccount;
import com.example.b2s10.repository.UserAccountRepository;
import com.example.b2s10.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AccountService {

    private final UserRepository userRepository;
    private final UserAccountRepository accountRepository;

    public UserAccount createAccount(CreateAccountRequest request) {

        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> {

                    log.warn(
                            "Không tìm thấy user id={}",
                            request.getUserId()
                    );

                    return new RuntimeException("User không tồn tại");
                });

        UserAccount account = UserAccount.builder()
                .user(user)
                .balance(request.getBalance())
                .build();

        log.info(
                "Tạo tài khoản thành công cho userId={}, balance={}",
                user.getId(),
                request.getBalance()
        );

        return accountRepository.save(account);
    }
}
