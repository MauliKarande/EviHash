package com.evihash.controller;

import com.evihash.config.CustomUserDetails;
import com.evihash.entity.*;
import com.evihash.service.*;
import com.evihash.validator.PasswordConstraintValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private AdminService adminService;
    
    @Autowired
    private CaseHandlerService caseHandlerService;
    
    @Autowired
    private FIRService firService;
    
    @Autowired
    private EvidenceService evidenceService;
    
    @Autowired
    private FAQService faqService;
    
    @GetMapping("/dashboard")
    public String dashboard(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("totalHandlers", caseHandlerService.count());
        model.addAttribute("totalFIRs", firService.count());
        model.addAttribute("totalEvidence", evidenceService.count());
        model.addAttribute("totalVerifications", evidenceService.getTotalVerificationCount());
        model.addAttribute("openCases", firService.countByStatus(FIR.CaseStatus.Open));
        model.addAttribute("closedCases", firService.countByStatus(FIR.CaseStatus.Closed));
        model.addAttribute("authenticCount", evidenceService.countAuthentic());
        model.addAttribute("tamperedCount", evidenceService.countTampered());
        return "admin/dashboard";
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        Admin admin = adminService.findById(userDetails.getId()).orElse(null);
        model.addAttribute("admin", admin);
        model.addAttribute("user", userDetails);
        return "admin/profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @Valid @ModelAttribute Admin admin,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/profile";
        }
        
        try {
            admin.setId(userDetails.getId());
            adminService.update(admin);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/profile";
    }
    
    @GetMapping("/change-password")
    public String changePasswordForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("passwordRequirements", PasswordConstraintValidator.validatePassword(""));
        return "admin/change-password";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match!");
            return "redirect:/admin/change-password";
        }
        
        try {
            adminService.updatePassword(userDetails.getId(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/change-password";
    }
    
    // Case Handler Management
    @GetMapping("/handlers")
    public String listHandlers(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("handlers", caseHandlerService.findAll());
        return "admin/handlers";
    }
    
    @GetMapping("/handlers/create")
    public String createHandlerForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("handler", new CaseHandler());
        return "admin/handler-form";
    }
    
    @PostMapping("/handlers/create")
    public String createHandler(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @Valid @ModelAttribute("handler") CaseHandler handler,
                                BindingResult result,
                                RedirectAttributes redirectAttributes,
                                Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            return "admin/handler-form";
        }
        
        try {
            Admin admin = adminService.findById(userDetails.getId()).orElseThrow();
            caseHandlerService.save(handler, admin);
            redirectAttributes.addFlashAttribute("success", "Case Handler created successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/handlers/create";
        }
        
        return "redirect:/admin/handlers";
    }
    
    @GetMapping("/handlers/{id}")
    public String viewHandler(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long id, Model model) {
        CaseHandler handler = caseHandlerService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("handler", handler);
        return "admin/handler-view";
    }
    
    @GetMapping("/handlers/{id}/edit")
    public String editHandlerForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                  @PathVariable Long id, Model model) {
        CaseHandler handler = caseHandlerService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("handler", handler);
        model.addAttribute("isEdit", true);
        return "admin/handler-form";
    }
    
    @PostMapping("/handlers/{id}/edit")
    public String editHandler(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long id,
                              @Valid @ModelAttribute("handler") CaseHandler handler,
                              BindingResult result,
                              RedirectAttributes redirectAttributes,
                              Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            model.addAttribute("isEdit", true);
            return "admin/handler-form";
        }
        
        try {
            handler.setId(id);
            caseHandlerService.update(handler);
            redirectAttributes.addFlashAttribute("success", "Case Handler updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/handlers";
    }
    
    @PostMapping("/handlers/{id}/delete")
    public String deleteHandler(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            caseHandlerService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Case Handler deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/handlers";
    }
    
    // FAQ Management
    @GetMapping("/faqs")
    public String listFAQs(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("faqs", faqService.findAll());
        return "admin/faqs";
    }
    
    @GetMapping("/faqs/create")
    public String createFAQForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("faq", new FAQ());
        return "admin/faq-form";
    }
    
    @PostMapping("/faqs/create")
    public String createFAQ(@AuthenticationPrincipal CustomUserDetails userDetails,
                            @Valid @ModelAttribute FAQ faq,
                            BindingResult result,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            return "admin/faq-form";
        }
        
        Admin admin = adminService.findById(userDetails.getId()).orElseThrow();
        faqService.save(faq, admin);
        redirectAttributes.addFlashAttribute("success", "FAQ created successfully!");
        return "redirect:/admin/faqs";
    }
    
    @GetMapping("/faqs/{id}/edit")
    public String editFAQForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long id, Model model) {
        FAQ faq = faqService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("faq", faq);
        model.addAttribute("isEdit", true);
        return "admin/faq-form";
    }
    
    @PostMapping("/faqs/{id}/edit")
    public String editFAQ(@AuthenticationPrincipal CustomUserDetails userDetails,
                          @PathVariable Long id,
                          @Valid @ModelAttribute FAQ faq,
                          BindingResult result,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            model.addAttribute("isEdit", true);
            return "admin/faq-form";
        }
        
        try {
            faq.setId(id);
            faqService.update(faq);
            redirectAttributes.addFlashAttribute("success", "FAQ updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/admin/faqs";
    }
    
    @PostMapping("/faqs/{id}/delete")
    public String deleteFAQ(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        faqService.delete(id);
        redirectAttributes.addFlashAttribute("success", "FAQ deleted successfully!");
        return "redirect:/admin/faqs";
    }
    
    // View All FIRs
    @GetMapping("/firs")
    public String listAllFIRs(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("firs", firService.findAll());
        return "admin/firs";
    }
    
    // View All Evidence
    @GetMapping("/evidence")
    public String listAllEvidence(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("evidences", evidenceService.findAll());
        return "admin/evidence";
    }
    
    // View All Verifications
    @GetMapping("/verifications")
    public String listAllVerifications(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("logs", evidenceService.getAllVerificationLogs());
        return "admin/verifications";
    }
}
