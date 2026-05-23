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
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.util.List;

@Controller
@RequestMapping("/handler")
public class HandlerController {
    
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
        List<FIR> myFirs = firService.findByHandlerId(userDetails.getId());
        model.addAttribute("totalFIRs", myFirs.size());
        model.addAttribute("totalEvidence", evidenceService.findByHandlerId(userDetails.getId()).size());
        model.addAttribute("recentFIRs", myFirs.stream().limit(5).toList());
        model.addAttribute("openCases", myFirs.stream().filter(f -> f.getCaseStatus() == FIR.CaseStatus.Open).count());
        return "handler/dashboard";
    }
    
    @GetMapping("/profile")
    public String profile(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        CaseHandler handler = caseHandlerService.findById(userDetails.getId()).orElse(null);
        model.addAttribute("handler", handler);
        model.addAttribute("user", userDetails);
        return "handler/profile";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@AuthenticationPrincipal CustomUserDetails userDetails,
                                @Valid @ModelAttribute CaseHandler handler,
                                BindingResult result,
                                RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "handler/profile";
        }
        
        try {
            handler.setId(userDetails.getId());
            caseHandlerService.update(handler);
            redirectAttributes.addFlashAttribute("success", "Profile updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/handler/profile";
    }
    
    @GetMapping("/change-password")
    public String changePasswordForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        return "handler/change-password";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match!");
            return "redirect:/handler/change-password";
        }
        
        try {
            caseHandlerService.updatePassword(userDetails.getId(), currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password changed successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/handler/change-password";
    }
    
    // FIR Management
    @GetMapping("/firs")
    public String listFIRs(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("firs", firService.findByHandlerId(userDetails.getId()));
        return "handler/firs";
    }
    
    @GetMapping("/firs/create")
    public String createFIRForm(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("fir", new FIR());
        model.addAttribute("suspect", new Suspect());
        model.addAttribute("victim", new Victim());
        return "handler/fir-form";
    }
    
    @PostMapping("/firs/create")
    public String createFIR(@AuthenticationPrincipal CustomUserDetails userDetails,
                            @Valid @ModelAttribute("fir") FIR fir,
                            BindingResult result,
                            @ModelAttribute("suspect") Suspect suspect,
                            @ModelAttribute("victim") Victim victim,
                            RedirectAttributes redirectAttributes,
                            Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            return "handler/fir-form";
        }
        
        try {
            CaseHandler handler = caseHandlerService.findById(userDetails.getId()).orElseThrow();
            fir.setCreatedBy(handler);
            
            // Generate FIR number if not provided
            if (fir.getFirNumber() == null || fir.getFirNumber().isEmpty()) {
                fir.setFirNumber(firService.generateFirNumber(fir.getPoliceStation()));
            }
            
            FIR savedFir = firService.save(fir);
            
            // Add suspect if provided
            if (suspect.getFullName() != null && !suspect.getFullName().isEmpty()) {
                firService.addSuspect(savedFir.getId(), suspect);
            }
            
            // Add victim if provided
            if (victim.getFullName() != null && !victim.getFullName().isEmpty()) {
                firService.addVictim(savedFir.getId(), victim);
            }
            
            redirectAttributes.addFlashAttribute("success", "FIR created successfully! FIR Number: " + savedFir.getFirNumber());
            return "redirect:/handler/firs/" + savedFir.getId();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/handler/firs/create";
        }
    }
    
    @GetMapping("/firs/{id}")
    public String viewFIR(@AuthenticationPrincipal CustomUserDetails userDetails,
                          @PathVariable Long id, Model model) {
        FIR fir = firService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("fir", fir);
        model.addAttribute("suspects", firService.getSuspects(id));
        model.addAttribute("victims", firService.getVictims(id));
        model.addAttribute("evidences", evidenceService.findByFirId(id));
        return "handler/fir-view";
    }
    
    @GetMapping("/firs/{id}/edit")
    public String editFIRForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                              @PathVariable Long id, Model model) {
        FIR fir = firService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("fir", fir);
        model.addAttribute("isEdit", true);
        return "handler/fir-edit";
    }
    
    @PostMapping("/firs/{id}/edit")
    public String editFIR(@AuthenticationPrincipal CustomUserDetails userDetails,
                          @PathVariable Long id,
                          @Valid @ModelAttribute("fir") FIR fir,
                          BindingResult result,
                          RedirectAttributes redirectAttributes,
                          Model model) {
        if (result.hasErrors()) {
            model.addAttribute("user", userDetails);
            model.addAttribute("isEdit", true);
            return "handler/fir-edit";
        }
        
        try {
            fir.setId(id);
            firService.update(fir);
            redirectAttributes.addFlashAttribute("success", "FIR updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        
        return "redirect:/handler/firs/" + id;
    }
    
    @PostMapping("/firs/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam FIR.CaseStatus status,
                               RedirectAttributes redirectAttributes) {
        try {
            firService.updateStatus(id, status);
            redirectAttributes.addFlashAttribute("success", "Case status updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/handler/firs/" + id;
    }
    
    // Add Suspect/Victim
    @PostMapping("/firs/{id}/suspect")
    public String addSuspect(@PathVariable Long id,
                             @Valid @ModelAttribute Suspect suspect,
                             RedirectAttributes redirectAttributes) {
        try {
            firService.addSuspect(id, suspect);
            redirectAttributes.addFlashAttribute("success", "Suspect added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/handler/firs/" + id;
    }
    
    @PostMapping("/firs/{id}/victim")
    public String addVictim(@PathVariable Long id,
                            @Valid @ModelAttribute Victim victim,
                            RedirectAttributes redirectAttributes) {
        try {
            firService.addVictim(id, victim);
            redirectAttributes.addFlashAttribute("success", "Victim added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/handler/firs/" + id;
    }
    
    // Evidence Management
    @GetMapping("/firs/{firId}/evidence/upload")
    public String uploadEvidenceForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                     @PathVariable Long firId, Model model) {
        FIR fir = firService.findById(firId).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("fir", fir);
        return "handler/evidence-upload";
    }
    
    @PostMapping("/firs/{firId}/evidence/upload")
    public String uploadEvidence(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @PathVariable Long firId,
                                 @RequestParam("file") MultipartFile file,
                                 RedirectAttributes redirectAttributes) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to upload!");
            return "redirect:/handler/firs/" + firId + "/evidence/upload";
        }
        
        try {
            Evidence evidence = evidenceService.uploadEvidence(file, firId, userDetails.getId());
            redirectAttributes.addFlashAttribute("success", 
                "Evidence uploaded successfully! SHA-256 Hash: " + evidence.getSha256Hash());
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Upload failed: " + e.getMessage());
        }
        
        return "redirect:/handler/firs/" + firId;
    }
    
    @GetMapping("/evidence")
    public String listEvidence(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("evidences", evidenceService.findByHandlerId(userDetails.getId()));
        return "handler/evidence";
    }
    
    @GetMapping("/evidence/{id}")
    public String viewEvidence(@AuthenticationPrincipal CustomUserDetails userDetails,
                               @PathVariable Long id, Model model) {
        Evidence evidence = evidenceService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("evidence", evidence);
        model.addAttribute("logs", evidenceService.getVerificationLogs(id));
        return "handler/evidence-view";
    }
    
    // Verification
    @GetMapping("/evidence/{id}/verify")
    public String verifyEvidenceForm(@AuthenticationPrincipal CustomUserDetails userDetails,
                                     @PathVariable Long id, Model model) {
        Evidence evidence = evidenceService.findById(id).orElse(null);
        model.addAttribute("user", userDetails);
        model.addAttribute("evidence", evidence);
        return "handler/verify";
    }
    
    @PostMapping("/evidence/{id}/verify")
    public String verifyEvidence(@AuthenticationPrincipal CustomUserDetails userDetails,
                                 @PathVariable Long id,
                                 @RequestParam("file") MultipartFile file,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {
        if (file.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Please select a file to verify!");
            return "redirect:/handler/evidence/" + id + "/verify";
        }
        
        try {
            VerificationLog log = evidenceService.verifyEvidence(file, id, userDetails.getId());
            
            model.addAttribute("user", userDetails);
            model.addAttribute("evidence", evidenceService.findById(id).orElse(null));
            model.addAttribute("result", log);
            model.addAttribute("isAuthentic", log.getStatus() == VerificationLog.VerificationStatus.Authentic);
            
            return "handler/verify-result";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Verification failed: " + e.getMessage());
            return "redirect:/handler/evidence/" + id + "/verify";
        }
    }
    
    @GetMapping("/verifications")
    public String listVerifications(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        // Get verification logs for evidences uploaded by this handler
        model.addAttribute("logs", evidenceService.getAllVerificationLogs());
        return "handler/verifications";
    }
    
    // Chatbot
    @GetMapping("/chatbot")
    public String chatbot(@AuthenticationPrincipal CustomUserDetails userDetails, Model model) {
        model.addAttribute("user", userDetails);
        model.addAttribute("faqs", faqService.findAll());
        return "handler/chatbot";
    }
}
