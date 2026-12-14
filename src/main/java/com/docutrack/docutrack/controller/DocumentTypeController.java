package com.docutrack.docutrack.controller;

import com.docutrack.docutrack.dto.DocumentTypeForm;
import com.docutrack.docutrack.model.DocumentType;
import com.docutrack.docutrack.repository.DocumentRequestRepository;
import com.docutrack.docutrack.repository.DocumentTypeRepository;
import com.docutrack.docutrack.service.ActivityLogService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/admin/documents")
public class DocumentTypeController {

    private final DocumentTypeRepository documentTypeRepository;
    private final DocumentRequestRepository requestRepository;
    private final ActivityLogService activityLog;

    public DocumentTypeController(DocumentTypeRepository documentTypeRepository,
                                  DocumentRequestRepository requestRepository,
                                  ActivityLogService activityLog) {
        this.documentTypeRepository = documentTypeRepository;
        this.requestRepository = requestRepository;
        this.activityLog = activityLog;
    }

    private DocumentType find(Long id) {
        return documentTypeRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String clean(String text) {
        return text == null ? "" : text.trim();
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("form", new DocumentTypeForm());
        model.addAttribute("documents", documentTypeRepository.findAll(Sort.by("name")));
        return "admin/documents";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("form") DocumentTypeForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        String name = clean(form.getName());
        if (!result.hasFieldErrors("name") && documentTypeRepository.findByNameIgnoreCase(name).isPresent()) {
            result.rejectValue("name", "duplicate", "A document with this name already exists");
        }
        if (result.hasErrors()) {
            model.addAttribute("documents", documentTypeRepository.findAll(Sort.by("name")));
            return "admin/documents";
        }

        documentTypeRepository.save(new DocumentType(name, form.getFee(), clean(form.getDescription())));
        activityLog.log("Document type added", null, name + " at PHP " + form.getFee() + " per copy");

        ra.addFlashAttribute("success", "Document type added.");
        return "redirect:/admin/documents";
    }

    @GetMapping("/{id}/edit")
    public String edit(@PathVariable Long id, Model model) {
        DocumentType type = find(id);
        DocumentTypeForm form = new DocumentTypeForm();
        form.setName(type.getName());
        form.setFee(type.getFee());
        form.setDescription(type.getDescription());
        model.addAttribute("form", form);
        model.addAttribute("documentId", id);
        return "admin/document-edit";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("form") DocumentTypeForm form,
                         BindingResult result,
                         Model model,
                         RedirectAttributes ra) {
        DocumentType type = find(id);
        String name = clean(form.getName());

        if (!result.hasFieldErrors("name")) {
            Optional<DocumentType> same = documentTypeRepository.findByNameIgnoreCase(name);
            if (same.isPresent() && !same.get().getId().equals(id)) {
                result.rejectValue("name", "duplicate", "A document with this name already exists");
            }
        }
        if (result.hasErrors()) {
            model.addAttribute("documentId", id);
            return "admin/document-edit";
        }

        String before = type.getName() + " at PHP " + type.getFee();
        type.setName(name);
        type.setFee(form.getFee());
        type.setDescription(clean(form.getDescription()));
        documentTypeRepository.save(type);
        activityLog.log("Document type edited", null, before + " -> " + name + " at PHP " + form.getFee());

        ra.addFlashAttribute("success", "Document type updated. Existing requests keep the fee they were made with.");
        return "redirect:/admin/documents";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes ra) {
        DocumentType type = find(id);
        if (requestRepository.existsByDocumentType(type)) {
            ra.addFlashAttribute("error",
                    "\"" + type.getName() + "\" already has requests, so it can't be removed. Edit it instead.");
        } else {
            documentTypeRepository.delete(type);
            activityLog.log("Document type removed", null, type.getName());
            ra.addFlashAttribute("success", "Document type removed.");
        }
        return "redirect:/admin/documents";
    }
}