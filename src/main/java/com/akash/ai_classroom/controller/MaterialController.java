package com.akash.ai_classroom.controller;

import java.io.File;
import java.net.URL;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.ai.document.Document;
import org.springframework.ai.reader.pdf.PagePdfDocumentReader;
import org.springframework.ai.reader.pdf.config.PdfDocumentReaderConfig;
import org.springframework.ai.transformer.splitter.TokenTextSplitter;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.FileSystemResource;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import com.akash.ai_classroom.dto.MaterialResponse;
import com.akash.ai_classroom.entity.Classroom;
import com.akash.ai_classroom.entity.Material;
import com.akash.ai_classroom.entity.Subject;
import com.akash.ai_classroom.entity.User;
import com.akash.ai_classroom.repository.ClassroomRepository;
import com.akash.ai_classroom.repository.MaterialRepository;

import com.akash.ai_classroom.repository.StudentMaterialProgressRepository;
import com.akash.ai_classroom.repository.SubjectRepository;
import com.akash.ai_classroom.repository.UserRepository;
import com.akash.ai_classroom.service.ActivityService;
import com.akash.ai_classroom.service.MaterialService;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import jakarta.transaction.Transactional;

@RestController
@RequestMapping("/materials")
public class MaterialController {
	
	
	
	@Autowired
	private StudentMaterialProgressRepository progressRepo;

    @Autowired
    private MaterialRepository materialRepository;

    @Autowired
    private UserRepository userRepo;

    @Autowired
    private ClassroomRepository classroomRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private Cloudinary cloudinary;

    @Autowired
    private VectorStore vectorStore;
    
    @Autowired
    private MaterialService  materialService;
    
    @Autowired
    private ActivityService activityService;

    // 🚀 UPLOAD MATERIAL
    @PostMapping("/upload")
    public Material uploadMaterial(
            @RequestParam String title,
            @RequestParam(required = false) String content,
            @RequestParam(required = false) MultipartFile file,
            @RequestParam Long classroomId,
            @RequestParam Long subjectId) throws Exception {

        // 🔐 Auth user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        User user = userRepo.findByEmail(email).orElseThrow();

        Classroom classroom = classroomRepository.findById(classroomId).orElseThrow();
        Subject subject = subjectRepository.findById(subjectId).orElseThrow();

        Material material = new Material();
        material.setTitle(title);
        material.setDescription(content);
        material.setUploadedBy(user.getId());
        material.setClassroom(classroom);
        material.setSubject(subject);

        List<Document> docs = null;
        String fileName = null;

        // 📄 FILE UPLOAD
        if (file != null && !file.isEmpty()) {

            fileName = file.getOriginalFilename();

            // ☁️ Upload to Cloudinary
            Map uploadResult = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "resource_type", "raw",
                            "use_filename", true,
                            "unique_filename", false
                    )
            );

            String fileUrl = uploadResult.get("secure_url").toString();
            material.setFileUrl(fileUrl);

            // 📄 TEMP FILE FOR PDF READING
            File tempFile = File.createTempFile("upload-", ".pdf");
            file.transferTo(tempFile);

            PagePdfDocumentReader reader = new PagePdfDocumentReader(
                    new FileSystemResource(tempFile),
                    PdfDocumentReaderConfig.builder()
                            .withPagesPerDocument(1)
                            .build()
            );

            docs = reader.read();

            // 🧾 Extract text
            StringBuilder extractedText = new StringBuilder();
            for (Document d : docs) {
                extractedText.append(d.getText()).append("\n");
            }
            material.setExtractedText(extractedText.toString());

            tempFile.delete();
        }

        // 💾 SAVE MATERIAL
        material = materialRepository.save(material);
        
        activityService.logActivity(
        	    "MATERIAL_UPLOAD",
        	    fileName != null ? fileName + " uploaded" : title + " created",
        	    user.getId(),
        	    classroom.getId()
        	);

        // 🧠 VECTOR STORE
        if (docs != null && !docs.isEmpty()) {

            TokenTextSplitter splitter = new TokenTextSplitter();
            int pageNumber = 1;

            for (Document pageDoc : docs) {

                String text = pageDoc.getText();

                if (text == null || text.trim().isEmpty()) {
                    pageNumber++;
                    continue;
                }

                // 🔥 CLEAN TEXT (IMPORTANT)
                text = text.replaceAll("-\\s+", "");       // fix hyphen words
                text = text.replaceAll("\\n+", " ");       // remove new lines
                text = text.replaceAll("\\s+", " ");       // normalize spaces
                text = text.replaceAll("(\\d)([A-Za-z])", "$1 $2");
                text = text.replaceAll("([A-Za-z])(\\d)", "$1 $2");
                text = text.toLowerCase().trim();

                Document baseDoc = new Document(text);

                List<Document> chunks = splitter.split(List.of(baseDoc));

                for (Document chunkDoc : chunks) {

                    String chunkText = chunkDoc.getText();

                    if (chunkText == null || chunkText.trim().isEmpty()) continue;

                    Map<String, Object> metadata = new HashMap<>();
                    metadata.put("materialId", material.getId());
                    metadata.put("subjectId", subject.getId());
                    metadata.put("classroomId", classroom.getId());
                    metadata.put("page", pageNumber);

                    if (fileName != null) {
                        metadata.put("fileName", fileName);
                    }

                    Document vectorDoc = new Document(chunkText, metadata);
                    vectorStore.add(List.of(vectorDoc));
                }

                pageNumber++;
            }
        }

        return material;
    }

    // 📚 GET MATERIALS
    @GetMapping("/classroom/{id}")
    public List<MaterialResponse> getMaterials(@PathVariable Long id) {
        List<Material> materials = materialRepository.findByClassroom_IdOrderByIdDesc(id);

        return materials.stream().map(m -> {
            MaterialResponse dto = new MaterialResponse();
            dto.setId(m.getId());
            dto.setTitle(m.getTitle());
            dto.setDescription(m.getDescription());
            dto.setFileUrl(m.getFileUrl());
            dto.setSubjectId(m.getSubject().getId());
            return dto;
        }).toList();
    }

    // ❌ DELETE MATERIAL (FIXED)
   @DeleteMapping("/{id}")
public String deleteMaterial(@PathVariable Long id) {
    materialService.deleteMaterial(id);
    return "Material deleted";
}

    // 📄 GET SINGLE MATERIAL
    @GetMapping("/{id}")
    public Material getMaterial(@PathVariable Long id) {
        return materialRepository.findById(id).orElseThrow();
    }
}