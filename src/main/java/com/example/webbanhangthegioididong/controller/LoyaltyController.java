package com.example.webbanhangthegioididong.controller;

import com.example.webbanhangthegioididong.model.User;
import com.example.webbanhangthegioididong.model.Voucher;
import com.example.webbanhangthegioididong.model.UserVoucher;
import com.example.webbanhangthegioididong.model.Order;
import com.example.webbanhangthegioididong.repository.VoucherRepository;
import com.example.webbanhangthegioididong.repository.UserVoucherRepository;
import com.example.webbanhangthegioididong.service.UserService;
import com.example.webbanhangthegioididong.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/loyalty")
public class LoyaltyController {

    @Autowired
    private VoucherRepository voucherRepository;
    @Autowired
    private UserVoucherRepository userVoucherRepository;
    @Autowired
    private UserService userService;

    @GetMapping
    public String index(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }
        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        model.addAttribute("user", user);

        // Ensure some vouchers exist for demo
        if (voucherRepository.count() == 0) {
            voucherRepository.save(new Voucher(null, "GIAM10K", "Giảm 10,000đ", 10000.0, 10)); // Cost 10 points
            voucherRepository.save(new Voucher(null, "GIAM20K", "Giảm 20,000đ", 20000.0, 20)); // Cost 20 points
            voucherRepository.save(new Voucher(null, "GIAM50K", "Giảm 50,000đ", 50000.0, 50)); // Cost 50 points
        }

        List<Voucher> vouchers = voucherRepository.findAll();
        model.addAttribute("vouchers", vouchers);

        List<UserVoucher> myVouchers = userVoucherRepository.findByUserAndIsUsedFalse(user);
        model.addAttribute("myVouchers", myVouchers);

        return "loyalty/index";
    }

    @PostMapping("/redeem/{voucherId}")
    public String redeem(@PathVariable Long voucherId, @AuthenticationPrincipal UserDetails userDetails, RedirectAttributes redirectAttributes) {
        if (userDetails == null) return "redirect:/login";

        User user = userService.findByUsername(userDetails.getUsername()).orElseThrow();
        Voucher voucher = voucherRepository.findById(voucherId).orElseThrow();

        // Use saved user points
        int currentBalance = user.getLoyaltyPoints() == null ? 0 : user.getLoyaltyPoints();

        if (currentBalance >= voucher.getPointCost()) {
            // Deduct points from user
            user.setLoyaltyPoints(currentBalance - voucher.getPointCost());
            userService.save(user);

            // Add voucher to user
            UserVoucher uv = new UserVoucher();
            uv.setUser(user);
            uv.setVoucher(voucher);
            uv.setUsed(false);
            userVoucherRepository.save(uv);

            redirectAttributes.addFlashAttribute("successMessage", "Đổi voucher thành công!");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Bạn không đủ điểm để đổi voucher này.");
        }
        return "redirect:/loyalty";
    }
}

