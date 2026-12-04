package com.example.b4s9.controller;

import com.example.b4s9.dto.SellerForm;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.support.SessionStatus;

@Controller
@RequestMapping("/register")
@SessionAttributes("sellerForm")

public class SellerController {

    @ModelAttribute("sellerForm")
    public SellerForm initForm() {
        return new SellerForm();
    }

    @GetMapping("/step1")
    public String step1() {
        return "step1";
    }

    @PostMapping("/step1")
    public String step1Submit(@ModelAttribute("sellerForm") SellerForm form) {
        return "redirect:/register/step2";
    }


    @GetMapping("/step2")
    public String step2() {
        return "step2";
    }

    @PostMapping("/step2")
    public String step2Submit(@ModelAttribute("sellerForm") SellerForm form) {
        return "redirect:/register/step3";
    }


    @GetMapping("/step3")
    public String step3() {
        return "step3";
    }


    @PostMapping("/finish")
    public String finish(
            @ModelAttribute("sellerForm") SellerForm form,
            SessionStatus status
    ) {

        System.out.println("===== LƯU DB =====");
        System.out.println(form.getName());
        System.out.println(form.getEmail());
        System.out.println(form.getShopName());
        System.out.println(form.getAddress());

        status.setComplete();

        return "redirect:/register/success";
    }

    @GetMapping("/success")
    public String success() {
        return "success";
    }
}

//Phần 1 – Giải thích (ngắn gọn để nộp)
//
//Để truyền dữ liệu qua nhiều bước (Step 1 → Step 2 → Step 3), có 2 cách:
//
//Cách 1: Dùng <input type="hidden"> để gửi dữ liệu qua lại giữa các form. Mỗi lần submit, dữ liệu của bước trước sẽ được đính kèm vào request tiếp theo.
//Cách 2: Dùng @SessionAttributes để lưu dữ liệu tạm thời trên server. Mỗi bước chỉ cập nhật thêm dữ liệu vào object đã lưu trong session.
//Phần 2 – So sánh & lựa chọn
//Hidden input:
//Dễ làm nhưng không an toàn vì người dùng có thể F12 sửa dữ liệu
//Không tốn RAM server
//Session:
//An toàn hơn vì dữ liệu nằm trên server
//Nhưng có nguy cơ tốn RAM nếu không dọn dẹp
//
//Kết luận: Nên dùng SessionAttributes vì đảm bảo bảo mật tốt hơn.