package com.org.software.checklist.service;

import com.org.software.audit.service.AuditService;
import com.org.software.checklist.dto.ChecklistDtos.CategoryRequest;
import com.org.software.checklist.dto.ChecklistDtos.CategoryResponse;
import com.org.software.checklist.dto.ChecklistDtos.CategoryScoreResponse;
import com.org.software.checklist.dto.ChecklistDtos.EvidenceResponse;
import com.org.software.checklist.dto.ChecklistDtos.InstanceRequest;
import com.org.software.checklist.dto.ChecklistDtos.InstanceResponse;
import com.org.software.checklist.dto.ChecklistDtos.NewVersionRequest;
import com.org.software.checklist.dto.ChecklistDtos.OptionRequest;
import com.org.software.checklist.dto.ChecklistDtos.OptionResponse;
import com.org.software.checklist.dto.ChecklistDtos.QuestionRequest;
import com.org.software.checklist.dto.ChecklistDtos.QuestionResponse;
import com.org.software.checklist.dto.ChecklistDtos.ResponseRequest;
import com.org.software.checklist.dto.ChecklistDtos.ResponseResponse;
import com.org.software.checklist.dto.ChecklistDtos.ScoreResponse;
import com.org.software.checklist.dto.ChecklistDtos.TemplateDetailResponse;
import com.org.software.checklist.dto.ChecklistDtos.TemplateRequest;
import com.org.software.checklist.dto.ChecklistDtos.TemplateResponse;
import com.org.software.checklist.dto.ChecklistDtos.TemplateVersionResponse;
import com.org.software.checklist.entity.ChecklistCategory;
import com.org.software.checklist.entity.ChecklistEvidence;
import com.org.software.checklist.entity.ChecklistInstance;
import com.org.software.checklist.entity.ChecklistOption;
import com.org.software.checklist.entity.ChecklistQuestion;
import com.org.software.checklist.entity.ChecklistResponse;
import com.org.software.checklist.entity.ChecklistTemplate;
import com.org.software.checklist.entity.ChecklistTemplateVersion;
import com.org.software.checklist.repository.ChecklistCategoryRepository;
import com.org.software.checklist.repository.ChecklistEvidenceRepository;
import com.org.software.checklist.repository.ChecklistInstanceRepository;
import com.org.software.checklist.repository.ChecklistOptionRepository;
import com.org.software.checklist.repository.ChecklistQuestionRepository;
import com.org.software.checklist.repository.ChecklistResponseRepository;
import com.org.software.checklist.repository.ChecklistTemplateRepository;
import com.org.software.checklist.repository.ChecklistTemplateVersionRepository;
import com.org.software.common.exception.BadRequestException;
import com.org.software.common.exception.ResourceNotFoundException;
import com.org.software.common.security.CurrentUserProvider;
import com.org.software.document.dto.DocumentDtos.DownloadFile;
import com.org.software.document.entity.DocumentVersion;
import com.org.software.document.service.DocumentStorageService;
import com.org.software.software.service.SoftwareLookupService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@Service
public class ChecklistService {

    private final ChecklistTemplateRepository templateRepository;
    private final ChecklistTemplateVersionRepository versionRepository;
    private final ChecklistCategoryRepository categoryRepository;
    private final ChecklistQuestionRepository questionRepository;
    private final ChecklistOptionRepository optionRepository;
    private final ChecklistInstanceRepository instanceRepository;
    private final ChecklistResponseRepository responseRepository;
    private final ChecklistEvidenceRepository evidenceRepository;
    private final DocumentStorageService documentStorageService;
    private final SoftwareLookupService softwareLookupService;
    private final AuditService auditService;
    private final CurrentUserProvider currentUserProvider;

    public ChecklistService(ChecklistTemplateRepository templateRepository,
                            ChecklistTemplateVersionRepository versionRepository,
                            ChecklistCategoryRepository categoryRepository,
                            ChecklistQuestionRepository questionRepository,
                            ChecklistOptionRepository optionRepository,
                            ChecklistInstanceRepository instanceRepository,
                            ChecklistResponseRepository responseRepository,
                            ChecklistEvidenceRepository evidenceRepository,
                            DocumentStorageService documentStorageService,
                            SoftwareLookupService softwareLookupService,
                            AuditService auditService,
                            CurrentUserProvider currentUserProvider) {
        this.templateRepository = templateRepository;
        this.versionRepository = versionRepository;
        this.categoryRepository = categoryRepository;
        this.questionRepository = questionRepository;
        this.optionRepository = optionRepository;
        this.instanceRepository = instanceRepository;
        this.responseRepository = responseRepository;
        this.evidenceRepository = evidenceRepository;
        this.documentStorageService = documentStorageService;
        this.softwareLookupService = softwareLookupService;
        this.auditService = auditService;
        this.currentUserProvider = currentUserProvider;
    }

    @Transactional(readOnly = true)
    public Page<TemplateResponse> listTemplates(int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdDate"));
        return templateRepository.findByIsActiveTrue(pageable).map(t -> new TemplateResponse(t.getId(), t.getTitle(),
                t.getDescription(), t.getVersion(), t.getIsActive(), t.getCreatedDate(), t.getLastModifiedDate()));
    }

    @Transactional
    public TemplateDetailResponse createTemplate(TemplateRequest request) {
        String username = currentUserProvider.username();
        ChecklistTemplate template = new ChecklistTemplate();
        template.setTitle(request.title());
        template.setDescription(request.description());
        template.setVersion(1);
        template.setIsActive(true);
        template.setCreatedBy(username);
        template.setLastModifiedBy(username);
        ChecklistTemplate savedTemplate = templateRepository.save(template);

        ChecklistTemplateVersion version = new ChecklistTemplateVersion();
        version.setTemplateId(savedTemplate.getId());
        version.setVersionNumber(1);
        version.setDescription(request.description());
        version.setIsActive(true);
        version.setCreatedBy(username);
        version.setLastModifiedBy(username);
        ChecklistTemplateVersion savedVersion = versionRepository.save(version);

        if (request.categories() != null) {
            createCategoriesFromRequest(savedVersion.getId(), request.categories(), username);
        }
        auditService.record("ChecklistTemplate", savedTemplate.getId(), "INSERT", null, templateAuditMap(savedTemplate));
        return toTemplateDetail(savedTemplate, savedVersion);
    }

    @Transactional(readOnly = true)
    public TemplateDetailResponse getTemplate(UUID id) {
        ChecklistTemplate template = requireTemplate(id);
        ChecklistTemplateVersion version = versionRepository
                .findFirstByTemplateIdAndIsActiveTrueOrderByVersionNumberDesc(id)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplateVersion for template", id));
        return toTemplateDetail(template, version);
    }

    @Transactional(readOnly = true)
    public List<TemplateVersionResponse> listVersions(UUID templateId) {
        requireTemplate(templateId);
        return versionRepository.findByTemplateIdOrderByVersionNumberDesc(templateId).stream()
                .map(v -> new TemplateVersionResponse(v.getId(), v.getTemplateId(), v.getVersionNumber(),
                        v.getDescription(), v.getIsActive(), v.getCreatedDate(), loadCategories(v.getId())))
                .toList();
    }

    @Transactional
    public TemplateVersionResponse createTemplateVersion(UUID templateId, NewVersionRequest request) {
        ChecklistTemplate template = requireTemplate(templateId);
        ChecklistTemplateVersion latest = versionRepository
                .findFirstByTemplateIdOrderByVersionNumberDesc(templateId)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplateVersion for template", templateId));
        Map<String, Object> oldAudit = templateAuditMap(template);
        for (ChecklistTemplateVersion existing : versionRepository.findByTemplateIdOrderByVersionNumberDesc(templateId)) {
            if (Boolean.TRUE.equals(existing.getIsActive())) {
                existing.setIsActive(false);
                existing.setLastModifiedBy(currentUserProvider.username());
                versionRepository.save(existing);
            }
        }
        String username = currentUserProvider.username();
        ChecklistTemplateVersion newVersion = new ChecklistTemplateVersion();
        newVersion.setTemplateId(templateId);
        newVersion.setVersionNumber(latest.getVersionNumber() + 1);
        newVersion.setDescription(request != null && request.description() != null
                ? request.description() : latest.getDescription());
        newVersion.setIsActive(true);
        newVersion.setCreatedBy(username);
        newVersion.setLastModifiedBy(username);
        ChecklistTemplateVersion savedVersion = versionRepository.save(newVersion);
        copyVersionData(latest.getId(), savedVersion.getId(), username);
        template.setVersion(savedVersion.getVersionNumber());
        template.setLastModifiedBy(username);
        ChecklistTemplate savedTemplate = templateRepository.save(template);
        auditService.record("ChecklistTemplate", templateId, "UPDATE", oldAudit, templateAuditMap(savedTemplate));
        return new TemplateVersionResponse(savedVersion.getId(), savedVersion.getTemplateId(),
                savedVersion.getVersionNumber(), savedVersion.getDescription(), savedVersion.getIsActive(),
                savedVersion.getCreatedDate(), loadCategories(savedVersion.getId()));
    }

    @Transactional
    public InstanceResponse createInstance(InstanceRequest request) {
        softwareLookupService.requireActive(request.softwareId());
        ChecklistTemplateVersion version = resolveVersion(request);
        ChecklistTemplate template = templateRepository.findById(version.getTemplateId())
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplate", version.getTemplateId()));
        if (!Boolean.TRUE.equals(template.getIsActive())) {
            throw new BadRequestException("قالب چک‌لیست غیرفعال است");
        }
        ChecklistInstance instance = new ChecklistInstance();
        instance.setSoftwareId(request.softwareId());
        instance.setTemplateVersionId(version.getId());
        instance.setStatus(ChecklistStatuses.NOT_STARTED);
        instance.setCreatedBy(currentUserProvider.username());
        instance.setLastModifiedBy(currentUserProvider.username());
        ChecklistInstance saved = instanceRepository.save(instance);
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("softwareId", saved.getSoftwareId());
        audit.put("templateVersionId", saved.getTemplateVersionId());
        audit.put("status", saved.getStatus());
        auditService.record("ChecklistInstance", saved.getId(), "INSERT", null, audit);
        return toInstanceResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<InstanceResponse> listInstances(UUID softwareId) {
        softwareLookupService.requireActive(softwareId);
        return instanceRepository.findBySoftwareIdOrderByCreatedDateDesc(softwareId).stream()
                .map(this::toInstanceResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ResponseResponse> listResponses(UUID instanceId) {
        requireInstance(instanceId);
        return responseRepository.findByInstanceIdOrderByCreatedDateAsc(instanceId).stream()
                .map(this::toResponseResponse).toList();
    }

    @Transactional
    public ResponseResponse upsertResponse(UUID instanceId, ResponseRequest request) {
        ChecklistInstance instance = requireInstance(instanceId);
        ChecklistQuestion question = questionRepository.findByIdAndIsActiveTrue(request.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistQuestion", request.questionId()));
        if (!Objects.equals(question.getTemplateVersionId(), instance.getTemplateVersionId())) {
            throw new BadRequestException("سؤال انتخاب‌شده به نسخه قالب این نمونه تعلق ندارد");
        }
        ChecklistResponse response = responseRepository.findByInstanceIdAndQuestionId(instanceId, request.questionId())
                .orElseGet(() -> {
                    ChecklistResponse created = new ChecklistResponse();
                    created.setInstanceId(instanceId);
                    created.setQuestionId(request.questionId());
                    created.setCreatedBy(currentUserProvider.username());
                    return created;
                });
        Map<String, Object> oldAudit = response.getId() == null ? null : responseAuditMap(response);
        String username = currentUserProvider.username();
        response.setAnswerText(request.answerText());
        response.setAnswerFile(request.answerFile());
        String status = request.status() != null && !request.status().isBlank()
                ? request.status()
                : (request.answerText() != null && !request.answerText().isBlank()
                ? ChecklistStatuses.COMPLETED : ChecklistStatuses.NOT_STARTED);
        if (!ChecklistStatuses.ALLOWED.contains(status)) {
            throw new BadRequestException("وضعیت پاسخ نامعتبر است: " + status);
        }
        response.setStatus(status);
        response.setScore(request.score() != null ? request.score() : deriveScore(question, request.answerText()));
        response.setAssessedBy(username);
        response.setAssessedDate(LocalDateTime.now());
        response.setLastModifiedBy(username);
        ChecklistResponse saved = responseRepository.save(response);
        auditService.record("ChecklistResponse", saved.getId(), oldAudit == null ? "INSERT" : "UPDATE",
                oldAudit, responseAuditMap(saved));
        recomputeScore(instance, true);
        return toResponseResponse(saved);
    }

    @Transactional
    public EvidenceResponse uploadEvidence(UUID responseId, MultipartFile file, String description) {
        ChecklistResponse response = responseRepository.findById(responseId)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistResponse", responseId));
        if (file == null || file.isEmpty()) {
            throw new BadRequestException("فایل شاهد الزامی است");
        }
        String originalName = file.getOriginalFilename() == null ? "evidence" : file.getOriginalFilename();
        String extension = documentStorageService.validateFile(originalName, file.getSize());
        DocumentVersion version = documentStorageService.storeStandaloneFile(originalName, extension, bytes(file));
        String username = currentUserProvider.username();
        ChecklistEvidence evidence = new ChecklistEvidence();
        evidence.setResponseId(responseId);
        evidence.setDocumentVersionId(version.getId());
        evidence.setDescription(description);
        evidence.setUploadedBy(username);
        evidence.setUploadedDate(LocalDateTime.now());
        evidence.setCreatedBy(username);
        evidence.setLastModifiedBy(username);
        ChecklistEvidence saved = evidenceRepository.save(evidence);
        response.setAnswerFile(originalName);
        response.setLastModifiedBy(username);
        responseRepository.save(response);
        Map<String, Object> audit = new LinkedHashMap<>();
        audit.put("responseId", responseId);
        audit.put("documentVersionId", version.getId());
        audit.put("fileName", version.getFileName());
        auditService.record("ChecklistEvidence", saved.getId(), "INSERT", null, audit);
        return new EvidenceResponse(saved.getId(), saved.getResponseId(), saved.getDocumentVersionId(),
                version.getFileName(), version.getFileType(), version.getFileSize(), saved.getDescription(),
                saved.getUploadedBy(), saved.getUploadedDate());
    }

    @Transactional(readOnly = true)
    public DownloadFile getEvidenceFile(UUID evidenceId) {
        ChecklistEvidence evidence = evidenceRepository.findById(evidenceId)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistEvidence", evidenceId));
        DocumentVersion version = documentStorageService.requireVersion(evidence.getDocumentVersionId());
        return new DownloadFile(version.getFileData(), version.getFileName(), version.getFileType(),
                version.getFileSize());
    }

    @Transactional(readOnly = true)
    public ScoreResponse getScore(UUID instanceId) {
        ChecklistInstance instance = requireInstance(instanceId);
        return recomputeScore(instance, false);
    }

    private ChecklistTemplate requireTemplate(UUID id) {
        return templateRepository.findByIdAndIsActiveTrue(id)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplate", id));
    }

    private ChecklistInstance requireInstance(UUID id) {
        return instanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistInstance", id));
    }

    private ChecklistTemplateVersion resolveVersion(InstanceRequest request) {
        UUID versionId = request.templateVersionId();
        if (versionId == null) {
            if (request.templateId() == null) {
                throw new BadRequestException("شناسه قالب یا نسخه قالب الزامی است");
            }
            ChecklistTemplate template = requireTemplate(request.templateId());
            ChecklistTemplateVersion activeVersion = versionRepository
                    .findFirstByTemplateIdAndIsActiveTrueOrderByVersionNumberDesc(template.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplateVersion for template",
                            template.getId()));
            versionId = activeVersion.getId();
        }
        final UUID resolvedVersionId = versionId;
        return versionRepository.findById(resolvedVersionId)
                .orElseThrow(() -> new ResourceNotFoundException("ChecklistTemplateVersion", resolvedVersionId));
    }

    private void createCategoriesFromRequest(UUID versionId, List<CategoryRequest> categories, String username) {
        int categoryIndex = 0;
        for (CategoryRequest categoryRequest : categories) {
            ChecklistCategory category = new ChecklistCategory();
            category.setTemplateVersionId(versionId);
            category.setCode(categoryRequest.code());
            category.setTitle(categoryRequest.title());
            category.setDescription(categoryRequest.description());
            category.setDisplayOrder(categoryRequest.displayOrder() != null
                    ? categoryRequest.displayOrder() : categoryIndex);
            category.setIsActive(true);
            category.setCreatedBy(username);
            category.setLastModifiedBy(username);
            ChecklistCategory savedCategory = categoryRepository.save(category);
            if (categoryRequest.questions() != null) {
                int questionIndex = 0;
                for (QuestionRequest questionRequest : categoryRequest.questions()) {
                    ChecklistQuestion question = new ChecklistQuestion();
                    question.setTemplateVersionId(versionId);
                    question.setCategoryId(savedCategory.getId());
                    question.setQuestionText(questionRequest.questionText());
                    question.setAnswerType(questionRequest.answerType());
                    question.setIsRequired(questionRequest.isRequired() == null || questionRequest.isRequired());
                    question.setWeight(questionRequest.weight() != null ? questionRequest.weight() : BigDecimal.ONE);
                    question.setAcceptanceCriteria(questionRequest.acceptanceCriteria());
                    question.setResponsibleRole(questionRequest.responsibleRole());
                    question.setDependsOnQuestionId(questionRequest.dependsOnQuestionId());
                    question.setDisplayOrder(questionRequest.displayOrder() != null
                            ? questionRequest.displayOrder() : questionIndex);
                    question.setIsActive(true);
                    question.setCreatedBy(username);
                    question.setLastModifiedBy(username);
                    ChecklistQuestion savedQuestion = questionRepository.save(question);
                    saveOptions(savedQuestion.getId(), questionRequest.options(), username);
                    questionIndex++;
                }
            }
            categoryIndex++;
        }
    }

    private void saveOptions(UUID questionId, List<OptionRequest> options, String username) {
        if (options == null) {
            return;
        }
        int index = 0;
        for (OptionRequest optionRequest : options) {
            ChecklistOption option = new ChecklistOption();
            option.setQuestionId(questionId);
            option.setOptionText(optionRequest.optionText());
            option.setScore(optionRequest.score());
            option.setDisplayOrder(optionRequest.displayOrder() != null ? optionRequest.displayOrder() : index);
            option.setIsActive(true);
            option.setCreatedBy(username);
            option.setLastModifiedBy(username);
            optionRepository.save(option);
            index++;
        }
    }

    private void copyVersionData(UUID oldVersionId, UUID newVersionId, String username) {
        Map<UUID, UUID> categoryMap = new HashMap<>();
        Map<UUID, UUID> questionMap = new HashMap<>();
        Map<UUID, UUID> pendingDependencies = new LinkedHashMap<>();
        for (ChecklistCategory oldCategory :
                categoryRepository.findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(oldVersionId)) {
            ChecklistCategory newCategory = new ChecklistCategory();
            newCategory.setTemplateVersionId(newVersionId);
            newCategory.setCode(oldCategory.getCode());
            newCategory.setTitle(oldCategory.getTitle());
            newCategory.setDescription(oldCategory.getDescription());
            newCategory.setDisplayOrder(oldCategory.getDisplayOrder());
            newCategory.setIsActive(true);
            newCategory.setCreatedBy(username);
            newCategory.setLastModifiedBy(username);
            categoryMap.put(oldCategory.getId(), categoryRepository.save(newCategory).getId());
        }
        for (ChecklistQuestion oldQuestion :
                questionRepository.findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(oldVersionId)) {
            ChecklistQuestion newQuestion = new ChecklistQuestion();
            newQuestion.setTemplateVersionId(newVersionId);
            newQuestion.setCategoryId(categoryMap.get(oldQuestion.getCategoryId()));
            newQuestion.setQuestionText(oldQuestion.getQuestionText());
            newQuestion.setAnswerType(oldQuestion.getAnswerType());
            newQuestion.setIsRequired(oldQuestion.getIsRequired());
            newQuestion.setWeight(oldQuestion.getWeight());
            newQuestion.setAcceptanceCriteria(oldQuestion.getAcceptanceCriteria());
            newQuestion.setResponsibleRole(oldQuestion.getResponsibleRole());
            newQuestion.setDisplayOrder(oldQuestion.getDisplayOrder());
            newQuestion.setIsActive(true);
            newQuestion.setCreatedBy(username);
            newQuestion.setLastModifiedBy(username);
            ChecklistQuestion savedQuestion = questionRepository.save(newQuestion);
            questionMap.put(oldQuestion.getId(), savedQuestion.getId());
            if (oldQuestion.getDependsOnQuestionId() != null) {
                pendingDependencies.put(savedQuestion.getId(), oldQuestion.getDependsOnQuestionId());
            }
            for (ChecklistOption oldOption :
                    optionRepository.findByQuestionIdAndIsActiveTrueOrderByDisplayOrderAsc(oldQuestion.getId())) {
                ChecklistOption newOption = new ChecklistOption();
                newOption.setQuestionId(savedQuestion.getId());
                newOption.setOptionText(oldOption.getOptionText());
                newOption.setScore(oldOption.getScore());
                newOption.setDisplayOrder(oldOption.getDisplayOrder());
                newOption.setIsActive(true);
                newOption.setCreatedBy(username);
                newOption.setLastModifiedBy(username);
                optionRepository.save(newOption);
            }
        }
        for (Map.Entry<UUID, UUID> dependency : pendingDependencies.entrySet()) {
            UUID mapped = questionMap.get(dependency.getValue());
            if (mapped != null) {
                ChecklistQuestion question = questionRepository.findById(dependency.getKey()).orElse(null);
                if (question != null) {
                    question.setDependsOnQuestionId(mapped);
                    questionRepository.save(question);
                }
            }
        }
    }

    private TemplateDetailResponse toTemplateDetail(ChecklistTemplate template, ChecklistTemplateVersion version) {
        return new TemplateDetailResponse(template.getId(), version.getId(), version.getVersionNumber(),
                template.getTitle(),
                version.getDescription() != null ? version.getDescription() : template.getDescription(),
                version.getIsActive(), version.getCreatedDate(), loadCategories(version.getId()));
    }

    private List<CategoryResponse> loadCategories(UUID versionId) {
        List<CategoryResponse> result = new ArrayList<>();
        for (ChecklistCategory category :
                categoryRepository.findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(versionId)) {
            List<QuestionResponse> questions = questionRepository
                    .findByCategoryIdAndIsActiveTrueOrderByDisplayOrderAsc(category.getId()).stream()
                    .map(q -> new QuestionResponse(q.getId(), q.getCategoryId(), q.getQuestionText(),
                            q.getAnswerType(), q.getIsRequired(), q.getWeight(), q.getAcceptanceCriteria(),
                            q.getResponsibleRole(), q.getDependsOnQuestionId(), q.getDisplayOrder(),
                            optionRepository.findByQuestionIdAndIsActiveTrueOrderByDisplayOrderAsc(q.getId())
                                    .stream().map(o -> new OptionResponse(o.getId(), o.getOptionText(),
                                            o.getScore(), o.getDisplayOrder())).toList()))
                    .toList();
            result.add(new CategoryResponse(category.getId(), category.getCode(), category.getTitle(),
                    category.getDescription(), category.getDisplayOrder(), questions));
        }
        return result;
    }

    private ScoreResponse recomputeScore(ChecklistInstance instance, boolean persist) {
        UUID versionId = instance.getTemplateVersionId();
        List<ChecklistCategory> categories =
                categoryRepository.findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(versionId);
        List<ChecklistQuestion> questions =
                questionRepository.findByTemplateVersionIdAndIsActiveTrueOrderByDisplayOrderAsc(versionId);
        List<ChecklistResponse> responses = responseRepository.findByInstanceIdOrderByCreatedDateAsc(instance.getId());
        Map<UUID, ChecklistResponse> responseByQuestion = new HashMap<>();
        for (ChecklistResponse response : responses) {
            responseByQuestion.put(response.getQuestionId(), response);
        }

        BigDecimal overallSum = BigDecimal.ZERO;
        BigDecimal overallWeight = BigDecimal.ZERO;
        Map<UUID, BigDecimal> categorySums = new HashMap<>();
        Map<UUID, BigDecimal> categoryWeights = new HashMap<>();
        Map<UUID, Integer> categoryCounts = new HashMap<>();

        for (ChecklistQuestion question : questions) {
            ChecklistResponse response = responseByQuestion.get(question.getId());
            if (response != null && ChecklistStatuses.IRRELEVANT.equals(response.getStatus())) {
                continue;
            }
            BigDecimal weight = question.getWeight() != null ? question.getWeight() : BigDecimal.ONE;
            BigDecimal score = response != null && response.getScore() != null ? response.getScore() : BigDecimal.ZERO;
            BigDecimal weighted = score.multiply(weight);
            overallSum = overallSum.add(weighted);
            overallWeight = overallWeight.add(weight);
            UUID categoryId = question.getCategoryId();
            categorySums.merge(categoryId, weighted, BigDecimal::add);
            categoryWeights.merge(categoryId, weight, BigDecimal::add);
            categoryCounts.merge(categoryId, 1, Integer::sum);
        }

        List<CategoryScoreResponse> categoryScores = new ArrayList<>();
        for (ChecklistCategory category : categories) {
            BigDecimal weight = categoryWeights.getOrDefault(category.getId(), BigDecimal.ZERO);
            BigDecimal sum = categorySums.getOrDefault(category.getId(), BigDecimal.ZERO);
            BigDecimal score = weight.compareTo(BigDecimal.ZERO) == 0
                    ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                    : sum.divide(weight, 2, RoundingMode.HALF_UP);
            categoryScores.add(new CategoryScoreResponse(category.getId(), category.getCode(), category.getTitle(),
                    score, weight, categoryCounts.getOrDefault(category.getId(), 0)));
        }

        BigDecimal overallScore = overallWeight.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP)
                : overallSum.divide(overallWeight, 2, RoundingMode.HALF_UP);

        List<ChecklistQuestion> requiredQuestions = questions.stream()
                .filter(q -> Boolean.TRUE.equals(q.getIsRequired())).toList();
        boolean allRequiredDone = requiredQuestions.stream().allMatch(q -> {
            ChecklistResponse response = responseByQuestion.get(q.getId());
            return response != null && response.getStatus() != null
                    && ChecklistStatuses.DONE_STATUSES.contains(response.getStatus());
        });
        String status;
        if (responses.isEmpty()) {
            status = ChecklistStatuses.NOT_STARTED;
        } else if (allRequiredDone) {
            status = ChecklistStatuses.COMPLETED;
        } else {
            status = ChecklistStatuses.IN_PROGRESS;
        }

        if (persist) {
            Map<String, Object> oldAudit = instanceAuditMap(instance);
            instance.setTotalScore(overallScore);
            instance.setStatus(status);
            if (!responses.isEmpty()) {
                instance.setAssessedBy(currentUserProvider.username());
                instance.setAssessedDate(LocalDateTime.now());
            }
            instance.setLastModifiedBy(currentUserProvider.username());
            ChecklistInstance savedInstance = instanceRepository.save(instance);
            auditService.record("ChecklistInstance", savedInstance.getId(), "UPDATE", oldAudit,
                    instanceAuditMap(savedInstance));
        }
        return new ScoreResponse(instance.getId(), overallScore, overallWeight, status, categoryScores);
    }

    private BigDecimal deriveScore(ChecklistQuestion question, String answerText) {
        if (answerText == null || answerText.isBlank()) {
            return null;
        }
        String type = question.getAnswerType() == null ? "" : question.getAnswerType().toLowerCase();
        String answer = answerText.trim();
        switch (type) {
            case "boolean" -> {
                if (answer.equalsIgnoreCase("true") || answer.equalsIgnoreCase("yes")
                        || answer.equals("بله") || answer.equals("1")) {
                    return new BigDecimal("100");
                }
                return BigDecimal.ZERO;
            }
            case "choice", "select", "multiple_choice" -> {
                return optionRepository.findByQuestionIdAndIsActiveTrueOrderByDisplayOrderAsc(question.getId())
                        .stream()
                        .filter(o -> o.getOptionText() != null && o.getOptionText().equalsIgnoreCase(answer))
                        .map(ChecklistOption::getScore)
                        .filter(Objects::nonNull)
                        .findFirst().orElse(null);
            }
            case "score", "number" -> {
                try {
                    return new BigDecimal(answer);
                } catch (NumberFormatException ex) {
                    return null;
                }
            }
            default -> {
                return null;
            }
        }
    }

    private byte[] bytes(MultipartFile file) {
        try {
            return file.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("خطا در خواندن فایل بارگذاری‌شده", ex);
        }
    }

    private InstanceResponse toInstanceResponse(ChecklistInstance instance) {
        ChecklistTemplateVersion version = versionRepository.findById(instance.getTemplateVersionId()).orElse(null);
        return new InstanceResponse(instance.getId(), instance.getSoftwareId(),
                version == null ? null : version.getTemplateId(), instance.getTemplateVersionId(),
                version == null ? null : version.getVersionNumber(), instance.getStatus(),
                instance.getTotalScore(), instance.getAssessedBy(), instance.getAssessedDate(),
                instance.getApprovedBy(), instance.getApprovedDate(), instance.getCreatedDate(),
                instance.getLastModifiedDate());
    }

    private ResponseResponse toResponseResponse(ChecklistResponse response) {
        return new ResponseResponse(response.getId(), response.getInstanceId(), response.getQuestionId(),
                response.getAnswerText(), response.getAnswerFile(), response.getStatus(), response.getScore(),
                response.getAssessedBy(), response.getAssessedDate(), response.getCreatedDate(),
                response.getLastModifiedDate());
    }

    private Map<String, Object> templateAuditMap(ChecklistTemplate template) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("title", template.getTitle());
        map.put("version", template.getVersion());
        map.put("isActive", template.getIsActive());
        return map;
    }

    private Map<String, Object> instanceAuditMap(ChecklistInstance instance) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("softwareId", instance.getSoftwareId());
        map.put("templateVersionId", instance.getTemplateVersionId());
        map.put("status", instance.getStatus());
        map.put("totalScore", instance.getTotalScore());
        return map;
    }

    private Map<String, Object> responseAuditMap(ChecklistResponse response) {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("instanceId", response.getInstanceId());
        map.put("questionId", response.getQuestionId());
        map.put("status", response.getStatus());
        map.put("score", response.getScore());
        map.put("answerText", response.getAnswerText());
        return map;
    }
}
