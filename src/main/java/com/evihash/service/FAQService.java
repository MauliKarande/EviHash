package com.evihash.service;

import com.evihash.entity.Admin;
import com.evihash.entity.FAQ;
import com.evihash.repository.FAQRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FAQService {
    
    @Autowired
    private FAQRepository faqRepository;
    
    public FAQ save(FAQ faq, Admin admin) {
        faq.setCreatedByAdmin(admin);
        return faqRepository.save(faq);
    }
    
    public Optional<FAQ> findById(Long id) {
        return faqRepository.findById(id);
    }
    
    public List<FAQ> findAll() {
        return faqRepository.findAllOrderByCreatedAtDesc();
    }
    
    public List<FAQ> search(String keyword) {
        return faqRepository.searchByKeyword(keyword);
    }
    
    public FAQ update(FAQ faq) throws Exception {
        FAQ existing = faqRepository.findById(faq.getId())
            .orElseThrow(() -> new Exception("FAQ not found"));
        
        existing.setQuestion(faq.getQuestion());
        existing.setAnswer(faq.getAnswer());
        
        return faqRepository.save(existing);
    }
    
    public void delete(Long id) {
        faqRepository.deleteById(id);
    }
    
    public long count() {
        return faqRepository.count();
    }
    
    /**
     * Simple chatbot response - find best matching FAQ
     */
    public String getChatbotResponse(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Please enter a question.";
        }
        
        // Search for matching FAQs
        List<FAQ> matches = faqRepository.searchByKeyword(query.trim());
        
        if (matches.isEmpty()) {
            return "I'm sorry, I couldn't find an answer to your question. Please try rephrasing or contact support for help.";
        }
        
        // Return the first match
        return matches.get(0).getAnswer();
    }
}
