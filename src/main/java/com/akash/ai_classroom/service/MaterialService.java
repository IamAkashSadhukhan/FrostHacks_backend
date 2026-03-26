package com.akash.ai_classroom.service;

import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.akash.ai_classroom.repository.ClassroomRepository;
import com.akash.ai_classroom.repository.MaterialRepository;
import com.akash.ai_classroom.repository.StudentMaterialProgressRepository;
import com.akash.ai_classroom.repository.SubjectRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.cloudinary.Cloudinary;

import jakarta.transaction.Transactional;

@Service
public class MaterialService {
	
	@Autowired
	private StudentMaterialProgressRepository progressRepo;
    @Autowired
    private MaterialRepository materialRepository;
    @Autowired
    private VectorStore vectorStore;

    @Transactional
    public void deleteMaterial(Long id) {
        vectorStore.delete("materialId == " + id);
        progressRepo.deleteByMaterialId(id);
        materialRepository.deleteById(id);
    }
}