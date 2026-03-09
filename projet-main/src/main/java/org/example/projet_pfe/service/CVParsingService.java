package org.example.projet_pfe.service;

import org.example.projet_pfe.entity.Skill;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface CVParsingService {
    List<Skill> parseCV(MultipartFile cvFile);
    String extractTextFromPDF(MultipartFile file);
    List<String> detectSkills(String text);
}