package com.edu.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.edu.dto.admin.CandidateSearchDTO;
import com.edu.entity.CompanyCandidateSavedSearch;
import com.edu.entity.CompanyCandidateTag;
import com.edu.entity.CompanyCandidateTagRelation;
import com.edu.entity.CompanyJobInvitation;
import com.edu.entity.CompanyTalentPool;
import com.edu.entity.CompanyTalentPoolCandidate;
import com.edu.entity.RecruitmentActivity;
import com.edu.entity.TbApplicant;
import com.edu.entity.TbCompany;
import com.edu.entity.TbJob;
import com.edu.entity.TbJobapply;
import com.edu.entity.TbResumeBasicinfo;
import com.edu.enums.RecruitmentStage;
import com.edu.service.CompanyCandidateSavedSearchService;
import com.edu.service.CompanyCandidateTagRelationService;
import com.edu.service.CompanyCandidateTagService;
import com.edu.service.CompanyJobInvitationService;
import com.edu.service.CompanyTalentPoolCandidateService;
import com.edu.service.CompanyTalentPoolService;
import com.edu.service.RecruitmentActivityService;
import com.edu.service.TalentPoolFacadeService;
import com.edu.service.TbApplicantService;
import com.edu.service.TbCompanyService;
import com.edu.service.TbJobService;
import com.edu.service.TbJobapplyService;
import com.edu.service.TbResumeBasicinfoService;
import com.edu.vo.CandidateTagVO;
import com.edu.vo.JobMatchResultVO;
import com.edu.vo.SavedSearchVO;
import com.edu.vo.TalentCandidateCardVO;
import com.edu.vo.TalentPoolPageVO;
import com.edu.vo.TalentPoolVO;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TalentPoolFacadeServiceImpl implements TalentPoolFacadeService {
    private static final Set<String> TAG_COLORS = Set.of("mint", "blue", "amber", "rose", "slate");

    private final CompanyTalentPoolService poolService;
    private final CompanyTalentPoolCandidateService poolCandidateService;
    private final CompanyCandidateTagService tagService;
    private final CompanyCandidateTagRelationService tagRelationService;
    private final CompanyCandidateSavedSearchService savedSearchService;
    private final CompanyJobInvitationService invitationService;
    private final RecruitmentActivityService activityService;
    private final TbJobapplyService jobapplyService;
    private final TbJobService jobService;
    private final TbCompanyService companyService;
    private final TbApplicantService applicantService;
    private final TbResumeBasicinfoService resumeService;
    private final ObjectMapper objectMapper;

    public TalentPoolFacadeServiceImpl(CompanyTalentPoolService poolService,
                                       CompanyTalentPoolCandidateService poolCandidateService,
                                       CompanyCandidateTagService tagService,
                                       CompanyCandidateTagRelationService tagRelationService,
                                       CompanyCandidateSavedSearchService savedSearchService,
                                       CompanyJobInvitationService invitationService,
                                       RecruitmentActivityService activityService,
                                       TbJobapplyService jobapplyService,
                                       TbJobService jobService,
                                       TbCompanyService companyService,
                                       TbApplicantService applicantService,
                                       TbResumeBasicinfoService resumeService,
                                       ObjectMapper objectMapper) {
        this.poolService = poolService;
        this.poolCandidateService = poolCandidateService;
        this.tagService = tagService;
        this.tagRelationService = tagRelationService;
        this.savedSearchService = savedSearchService;
        this.invitationService = invitationService;
        this.activityService = activityService;
        this.jobapplyService = jobapplyService;
        this.jobService = jobService;
        this.companyService = companyService;
        this.applicantService = applicantService;
        this.resumeService = resumeService;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<TalentPoolVO> pools(Integer companyId) {
        requireCompany(companyId);
        Map<Long, Long> counts = poolCandidateService.list(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                        .eq(CompanyTalentPoolCandidate::getCompanyId, companyId)
                        .eq(CompanyTalentPoolCandidate::getDeleted, 0))
                .stream().collect(Collectors.groupingBy(CompanyTalentPoolCandidate::getPoolId, Collectors.counting()));
        return poolService.list(Wrappers.<CompanyTalentPool>lambdaQuery()
                        .eq(CompanyTalentPool::getCompanyId, companyId)
                        .eq(CompanyTalentPool::getDeleted, 0)
                        .orderByDesc(CompanyTalentPool::getUpdatedAt))
                .stream().map(pool -> poolVo(pool, counts.getOrDefault(pool.getId(), 0L))).toList();
    }

    @Override
    public List<CandidateTagVO> tags(Integer companyId) {
        requireCompany(companyId);
        return tagService.list(Wrappers.<CompanyCandidateTag>lambdaQuery()
                        .eq(CompanyCandidateTag::getCompanyId, companyId)
                        .eq(CompanyCandidateTag::getDeleted, 0)
                        .orderByAsc(CompanyCandidateTag::getName))
                .stream().map(this::tagVo).toList();
    }

    @Override
    public List<SavedSearchVO> savedSearches(Integer companyId, Integer userId) {
        requireCompany(companyId);
        return savedSearchService.list(Wrappers.<CompanyCandidateSavedSearch>lambdaQuery()
                        .eq(CompanyCandidateSavedSearch::getCompanyId, companyId)
                        .eq(CompanyCandidateSavedSearch::getUserId, userId)
                        .eq(CompanyCandidateSavedSearch::getDeleted, 0)
                        .orderByDesc(CompanyCandidateSavedSearch::getUpdatedAt))
                .stream().map(this::savedSearchVo).toList();
    }

    @Override
    public TalentPoolPageVO candidates(Integer companyId, CandidateSearchDTO search, Integer matchJobId) {
        requireCompany(companyId);
        CandidateSearchDTO safeSearch = search == null ? new CandidateSearchDTO() : search;
        TalentData data = loadTalentData(companyId);
        Set<Integer> poolCandidateIds = poolCandidateIds(companyId, safeSearch.getPoolId());
        Set<Integer> tagCandidateIds = tagCandidateIds(companyId, safeSearch.getTagId());
        TbJob matchJob = matchJobId == null ? null : requireCompanyJob(companyId, matchJobId);
        List<TalentCandidateCardVO> all = data.latestApplications().values().stream()
                .map(apply -> cardOf(companyId, apply, data, matchJob))
                .filter(card -> matches(card, safeSearch, poolCandidateIds, tagCandidateIds))
                .sorted(Comparator.comparing(TalentCandidateCardVO::getLatestApplyDate, Comparator.nullsLast(Date::compareTo)).reversed())
                .toList();
        int page = safeSearch.getPage();
        int size = safeSearch.getSize();
        int from = Math.min((page - 1) * size, all.size());
        int to = Math.min(from + size, all.size());
        TalentPoolPageVO vo = new TalentPoolPageVO();
        vo.setRecords(all.subList(from, to));
        vo.setTotal(all.size());
        vo.setPage(page);
        vo.setSize(size);
        vo.setPages(all.isEmpty() ? 1 : (int) Math.ceil(all.size() * 1.0 / size));
        return vo;
    }

    @Override
    @Transactional
    public void createPool(Integer companyId, Integer userId, String name, String description, String poolType) {
        requireCompany(companyId);
        String poolName = required(name, "请填写人才库名称", 120);
        long duplicate = poolService.count(Wrappers.<CompanyTalentPool>lambdaQuery()
                .eq(CompanyTalentPool::getCompanyId, companyId)
                .eq(CompanyTalentPool::getName, poolName)
                .eq(CompanyTalentPool::getDeleted, 0));
        if (duplicate > 0) throw new IllegalArgumentException("同名人才库已存在");
        CompanyTalentPool pool = new CompanyTalentPool();
        pool.setCompanyId(companyId);
        pool.setName(poolName);
        pool.setDescription(limit(description, 1000));
        pool.setPoolType("DYNAMIC".equalsIgnoreCase(poolType) ? "DYNAMIC" : "STATIC");
        pool.setCreatedBy(userId);
        pool.setDeleted(0);
        poolService.save(pool);
    }

    @Override
    @Transactional
    public void deletePool(Integer companyId, Long poolId) {
        CompanyTalentPool pool = requirePool(companyId, poolId);
        pool.setDeleted(1);
        poolService.updateById(pool);
        poolCandidateService.list(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                .eq(CompanyTalentPoolCandidate::getPoolId, poolId)
                .eq(CompanyTalentPoolCandidate::getDeleted, 0)).forEach(item -> {
            item.setDeleted(1);
            poolCandidateService.updateById(item);
        });
    }

    @Override
    @Transactional
    public void addCandidateToPool(Integer companyId, Integer userId, Long poolId, Integer candidateId, Integer applicationId, String remark) {
        CompanyTalentPool pool = requirePool(companyId, poolId);
        TbJobapply apply = requireCompanyCandidate(companyId, candidateId, applicationId);
        CompanyTalentPoolCandidate relation = poolCandidateService.getOne(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                .eq(CompanyTalentPoolCandidate::getPoolId, pool.getId())
                .eq(CompanyTalentPoolCandidate::getCandidateId, candidateId)
                .last("LIMIT 1"));
        if (relation != null && Integer.valueOf(0).equals(relation.getDeleted())) {
            throw new IllegalArgumentException("该候选人已在此人才库中");
        }
        if (relation == null) {
            relation = new CompanyTalentPoolCandidate();
            relation.setPoolId(poolId);
            relation.setCandidateId(candidateId);
            relation.setCompanyId(companyId);
            relation.setCreatedAt(new Date());
        }
        relation.setApplicationId(apply.getApplyId());
        relation.setAddedBy(userId);
        relation.setRemark(limit(remark, 1000));
        relation.setDeleted(0);
        try {
            poolCandidateService.saveOrUpdate(relation);
        } catch (DuplicateKeyException ex) {
            throw new IllegalArgumentException("该候选人已在此人才库中", ex);
        }
        addActivity(companyId, apply, userId, "TALENT_POOL_ADDED", "加入人才库：" + pool.getName());
    }

    @Override
    @Transactional
    public void removeCandidateFromPool(Integer companyId, Integer userId, Long poolId, Integer candidateId) {
        CompanyTalentPool pool = requirePool(companyId, poolId);
        CompanyTalentPoolCandidate relation = poolCandidateService.getOne(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                .eq(CompanyTalentPoolCandidate::getPoolId, poolId)
                .eq(CompanyTalentPoolCandidate::getCandidateId, candidateId)
                .eq(CompanyTalentPoolCandidate::getDeleted, 0)
                .last("LIMIT 1"));
        if (relation == null) throw new IllegalArgumentException("候选人不在该人才库中");
        relation.setDeleted(1);
        poolCandidateService.updateById(relation);
        TbJobapply apply = requireCompanyCandidate(companyId, candidateId, relation.getApplicationId());
        addActivity(companyId, apply, userId, "TALENT_POOL_REMOVED", "移出人才库：" + pool.getName());
    }

    @Override
    @Transactional
    public void saveCandidateRemark(Integer companyId, Long poolId, Integer candidateId, String remark) {
        requirePool(companyId, poolId);
        CompanyTalentPoolCandidate relation = poolCandidateService.getOne(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                .eq(CompanyTalentPoolCandidate::getPoolId, poolId)
                .eq(CompanyTalentPoolCandidate::getCandidateId, candidateId)
                .eq(CompanyTalentPoolCandidate::getDeleted, 0)
                .last("LIMIT 1"));
        if (relation == null) throw new IllegalArgumentException("候选人不在该人才库中");
        relation.setRemark(limit(remark, 1000));
        poolCandidateService.updateById(relation);
    }

    @Override
    @Transactional
    public void createTag(Integer companyId, Integer userId, String name, String color) {
        requireCompany(companyId);
        String tagName = required(name, "请填写标签名称", 60);
        long duplicate = tagService.count(Wrappers.<CompanyCandidateTag>lambdaQuery()
                .eq(CompanyCandidateTag::getCompanyId, companyId)
                .eq(CompanyCandidateTag::getName, tagName)
                .eq(CompanyCandidateTag::getDeleted, 0));
        if (duplicate > 0) throw new IllegalArgumentException("同名标签已存在");
        CompanyCandidateTag tag = new CompanyCandidateTag();
        tag.setCompanyId(companyId);
        tag.setName(tagName);
        tag.setColor(TAG_COLORS.contains(color) ? color : "mint");
        tag.setCreatedBy(userId);
        tag.setDeleted(0);
        tagService.save(tag);
    }

    @Override
    @Transactional
    public void deleteTag(Integer companyId, Long tagId) {
        CompanyCandidateTag tag = requireTag(companyId, tagId);
        tag.setDeleted(1);
        tagService.updateById(tag);
        tagRelationService.list(Wrappers.<CompanyCandidateTagRelation>lambdaQuery()
                .eq(CompanyCandidateTagRelation::getCompanyId, companyId)
                .eq(CompanyCandidateTagRelation::getTagId, tagId)
                .eq(CompanyCandidateTagRelation::getDeleted, 0)).forEach(relation -> {
            relation.setDeleted(1);
            tagRelationService.updateById(relation);
        });
    }

    @Override
    @Transactional
    public void assignTag(Integer companyId, Integer userId, Integer candidateId, Integer applicationId, Long tagId) {
        CompanyCandidateTag tag = requireTag(companyId, tagId);
        TbJobapply apply = requireCompanyCandidate(companyId, candidateId, applicationId);
        long duplicate = tagRelationService.count(Wrappers.<CompanyCandidateTagRelation>lambdaQuery()
                .eq(CompanyCandidateTagRelation::getCompanyId, companyId)
                .eq(CompanyCandidateTagRelation::getCandidateId, candidateId)
                .eq(CompanyCandidateTagRelation::getTagId, tagId)
                .eq(CompanyCandidateTagRelation::getDeleted, 0));
        if (duplicate > 0) throw new IllegalArgumentException("该候选人已拥有此标签");
        CompanyCandidateTagRelation relation = new CompanyCandidateTagRelation();
        relation.setCompanyId(companyId);
        relation.setCandidateId(candidateId);
        relation.setTagId(tagId);
        relation.setApplicationId(apply.getApplyId());
        relation.setCreatedBy(userId);
        relation.setDeleted(0);
        tagRelationService.save(relation);
        addActivity(companyId, apply, userId, "TAG_ADDED", "添加标签：" + tag.getName());
    }

    @Override
    @Transactional
    public void removeTag(Integer companyId, Integer userId, Integer candidateId, Long tagId) {
        CompanyCandidateTag tag = requireTag(companyId, tagId);
        CompanyCandidateTagRelation relation = tagRelationService.getOne(Wrappers.<CompanyCandidateTagRelation>lambdaQuery()
                .eq(CompanyCandidateTagRelation::getCompanyId, companyId)
                .eq(CompanyCandidateTagRelation::getCandidateId, candidateId)
                .eq(CompanyCandidateTagRelation::getTagId, tagId)
                .eq(CompanyCandidateTagRelation::getDeleted, 0)
                .last("LIMIT 1"));
        if (relation == null) throw new IllegalArgumentException("候选人没有此标签");
        relation.setDeleted(1);
        tagRelationService.updateById(relation);
        TbJobapply apply = requireCompanyCandidate(companyId, candidateId, relation.getApplicationId());
        addActivity(companyId, apply, userId, "TAG_REMOVED", "移除标签：" + tag.getName());
    }

    @Override
    @Transactional
    public void saveSearch(Integer companyId, Integer userId, String name, CandidateSearchDTO search) {
        requireCompany(companyId);
        String searchName = required(name, "请填写搜索名称", 120);
        CandidateSearchDTO safe = search == null ? new CandidateSearchDTO() : search;
        safe.setPage(1);
        String json;
        try {
            json = objectMapper.writeValueAsString(safe);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("筛选条件保存失败", e);
        }
        long duplicate = savedSearchService.count(Wrappers.<CompanyCandidateSavedSearch>lambdaQuery()
                .eq(CompanyCandidateSavedSearch::getCompanyId, companyId)
                .eq(CompanyCandidateSavedSearch::getUserId, userId)
                .eq(CompanyCandidateSavedSearch::getName, searchName)
                .eq(CompanyCandidateSavedSearch::getDeleted, 0));
        if (duplicate > 0) throw new IllegalArgumentException("同名保存搜索已存在");
        CompanyCandidateSavedSearch saved = new CompanyCandidateSavedSearch();
        saved.setCompanyId(companyId);
        saved.setUserId(userId);
        saved.setName(searchName);
        saved.setSearchConditions(json);
        saved.setDeleted(0);
        savedSearchService.save(saved);
    }

    @Override
    @Transactional
    public void deleteSavedSearch(Integer companyId, Integer userId, Long id) {
        CompanyCandidateSavedSearch saved = savedSearchService.getById(id);
        if (saved == null || !companyId.equals(saved.getCompanyId()) || !userId.equals(saved.getUserId())) {
            throw new IllegalArgumentException("保存搜索不存在或无权删除");
        }
        saved.setDeleted(1);
        savedSearchService.updateById(saved);
    }

    @Override
    @Transactional
    public void inviteCandidate(Integer companyId, Integer userId, Integer candidateId, Integer jobId, String content) {
        TbJob job = requireCompanyJob(companyId, jobId);
        TbJobapply apply = requireCompanyCandidate(companyId, candidateId, null);
        long duplicate = invitationService.count(Wrappers.<CompanyJobInvitation>lambdaQuery()
                .eq(CompanyJobInvitation::getCompanyId, companyId)
                .eq(CompanyJobInvitation::getCandidateId, candidateId)
                .eq(CompanyJobInvitation::getJobId, jobId)
                .eq(CompanyJobInvitation::getStatus, "PENDING"));
        if (duplicate > 0) throw new IllegalArgumentException("该职位已有未处理邀请");
        TbCompany company = companyService.getById(companyId);
        CompanyJobInvitation invitation = new CompanyJobInvitation();
        invitation.setCompanyId(companyId);
        invitation.setCandidateId(candidateId);
        invitation.setJobId(jobId);
        invitation.setSenderUserId(userId);
        invitation.setTitle((company == null ? "企业" : company.getCompanyName()) + " 邀请你投递 " + job.getJobName());
        invitation.setContent(limit(content, 1000));
        invitation.setStatus("PENDING");
        invitation.setIsRead(0);
        invitation.setCreatedAt(new Date());
        invitationService.save(invitation);
        addActivity(companyId, apply, userId, "JOB_INVITATION_SENT", "发送职位邀请：" + job.getJobName());
    }

    @Override
    public List<CompanyJobInvitation> invitationsForCandidate(Integer candidateId) {
        return invitationService.list(Wrappers.<CompanyJobInvitation>lambdaQuery()
                .eq(CompanyJobInvitation::getCandidateId, candidateId)
                .orderByDesc(CompanyJobInvitation::getCreatedAt));
    }

    @Override
    @Transactional
    public void acceptInvitation(Integer candidateId, Long invitationId) {
        CompanyJobInvitation invitation = requireInvitation(candidateId, invitationId);
        if (!"PENDING".equals(invitation.getStatus())) throw new IllegalArgumentException("邀请已处理");
        jobapplyService.submitApplication(candidateId, invitation.getJobId(), invitation.getContent());
        invitation.setStatus("ACCEPTED");
        invitation.setIsRead(1);
        invitation.setRespondedAt(new Date());
        invitationService.updateById(invitation);
    }

    @Override
    @Transactional
    public void declineInvitation(Integer candidateId, Long invitationId) {
        CompanyJobInvitation invitation = requireInvitation(candidateId, invitationId);
        if (!"PENDING".equals(invitation.getStatus())) throw new IllegalArgumentException("邀请已处理");
        invitation.setStatus("DECLINED");
        invitation.setIsRead(1);
        invitation.setRespondedAt(new Date());
        invitationService.updateById(invitation);
    }

    @Override
    public JobMatchResultVO match(Integer companyId, Integer candidateId, Integer jobId) {
        TbJob job = requireCompanyJob(companyId, jobId);
        TbResumeBasicinfo resume = resumeService.findByApplicantId(candidateId);
        if (resume == null) throw new IllegalArgumentException("候选人简历不存在");
        return matchResult(job, resume);
    }

    private TalentData loadTalentData(Integer companyId) {
        List<TbJob> jobs = jobService.list(Wrappers.<TbJob>lambdaQuery().eq(TbJob::getCompanyId, companyId));
        Map<Integer, TbJob> jobMap = jobs.stream().collect(Collectors.toMap(TbJob::getJobId, Function.identity(), (a, b) -> a));
        List<Integer> jobIds = jobMap.keySet().stream().toList();
        List<TbJobapply> applies = jobIds.isEmpty() ? List.of() : jobapplyService.list(Wrappers.<TbJobapply>lambdaQuery()
                .in(TbJobapply::getJobId, jobIds).orderByDesc(TbJobapply::getApplyDate));
        Map<Integer, TbJobapply> latest = new LinkedHashMap<>();
        for (TbJobapply apply : applies) {
            latest.putIfAbsent(apply.getApplicantId(), apply);
        }
        List<Integer> candidateIds = latest.keySet().stream().toList();
        Map<Integer, TbApplicant> applicants = candidateIds.isEmpty() ? Map.of() : applicantService.listByIds(candidateIds).stream()
                .collect(Collectors.toMap(TbApplicant::getApplicantId, Function.identity(), (a, b) -> a));
        Map<Integer, TbResumeBasicinfo> resumes = candidateIds.isEmpty() ? Map.of() : resumeService.list(Wrappers.<TbResumeBasicinfo>lambdaQuery()
                .in(TbResumeBasicinfo::getApplicantId, candidateIds)).stream()
                .collect(Collectors.toMap(TbResumeBasicinfo::getApplicantId, Function.identity(), (a, b) -> a));
        Map<Integer, List<CompanyCandidateTagRelation>> tagRelations = tagRelationService.list(Wrappers.<CompanyCandidateTagRelation>lambdaQuery()
                        .eq(CompanyCandidateTagRelation::getCompanyId, companyId).eq(CompanyCandidateTagRelation::getDeleted, 0))
                .stream().collect(Collectors.groupingBy(CompanyCandidateTagRelation::getCandidateId));
        Map<Long, CompanyCandidateTag> tags = tagService.list(Wrappers.<CompanyCandidateTag>lambdaQuery()
                        .eq(CompanyCandidateTag::getCompanyId, companyId).eq(CompanyCandidateTag::getDeleted, 0))
                .stream().collect(Collectors.toMap(CompanyCandidateTag::getId, Function.identity(), (a, b) -> a));
        List<CompanyTalentPool> pools = poolService.list(Wrappers.<CompanyTalentPool>lambdaQuery()
                .eq(CompanyTalentPool::getCompanyId, companyId).eq(CompanyTalentPool::getDeleted, 0));
        Map<Long, CompanyTalentPool> poolMap = pools.stream().collect(Collectors.toMap(CompanyTalentPool::getId, Function.identity(), (a, b) -> a));
        Map<Integer, List<CompanyTalentPoolCandidate>> poolRelations = poolCandidateService.list(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                        .eq(CompanyTalentPoolCandidate::getCompanyId, companyId).eq(CompanyTalentPoolCandidate::getDeleted, 0))
                .stream().collect(Collectors.groupingBy(CompanyTalentPoolCandidate::getCandidateId));
        return new TalentData(latest, jobMap, applicants, resumes, tagRelations, tags, poolRelations, poolMap);
    }

    private TalentCandidateCardVO cardOf(Integer companyId, TbJobapply apply, TalentData data, TbJob matchJob) {
        TbApplicant applicant = data.applicants().get(apply.getApplicantId());
        TbResumeBasicinfo resume = data.resumes().get(apply.getApplicantId());
        TbJob job = data.jobs().get(apply.getJobId());
        RecruitmentStage stage = stageOf(apply);
        TalentCandidateCardVO card = new TalentCandidateCardVO();
        card.setCandidateId(apply.getApplicantId());
        card.setLatestApplicationId(apply.getApplyId());
        card.setEmail(applicant == null ? "" : applicant.getApplicantEmail());
        card.setName(resume == null || blank(resume.getRealname()) ? "未填写姓名" : resume.getRealname());
        card.setTelephone(resume == null ? "" : resume.getTelephone());
        card.setAvatarUrl(resume == null || blank(resume.getHeadShot()) ? null : "/applicant/avatar/" + resume.getHeadShot());
        card.setSchool(resume == null ? "" : resume.getEducationSchool());
        card.setMajor(resume == null ? "" : resume.getEducationMajor());
        card.setEducationLevel(resume == null ? "" : resume.getEducationLevel());
        card.setCity(resume == null ? "" : firstNonBlank(resume.getCurrentLoc(), resume.getResidentLoc()));
        card.setAdvantage(resume == null ? "" : resume.getPersonalAdvantage());
        card.setLatestJobName(job == null ? "职位已删除" : job.getJobName());
        card.setLatestStageCode(stage.getCode());
        card.setLatestStageLabel(stage.getLabel());
        card.setLatestApplyDate(apply.getApplyDate());
        card.setLatestContactAt(apply.getStageUpdatedAt() == null ? apply.getApplyDate() : apply.getStageUpdatedAt());
        List<CandidateTagVO> tagVos = data.tagRelations().getOrDefault(apply.getApplicantId(), List.of()).stream()
                .map(relation -> data.tags().get(relation.getTagId()))
                .filter(Objects::nonNull).map(this::tagVo).toList();
        card.setTags(tagVos);
        List<CompanyTalentPoolCandidate> poolItems = data.poolRelations().getOrDefault(apply.getApplicantId(), List.of());
        card.setPoolNames(poolItems.stream().map(item -> data.pools().get(item.getPoolId())).filter(Objects::nonNull)
                .map(CompanyTalentPool::getName).distinct().collect(Collectors.joining("、")));
        card.setPoolRemark(poolItems.stream().map(CompanyTalentPoolCandidate::getRemark).filter(value -> !blank(value)).findFirst().orElse(""));
        if (matchJob != null && resume != null) {
            card.setMatchResult(matchResult(matchJob, resume));
        }
        return card;
    }

    private boolean matches(TalentCandidateCardVO card, CandidateSearchDTO search, Set<Integer> poolIds, Set<Integer> tagIds) {
        if (search.getPoolId() != null && !poolIds.contains(card.getCandidateId())) return false;
        if (search.getTagId() != null && !tagIds.contains(card.getCandidateId())) return false;
        if (!containsAny(card, search.getKeyword())) return false;
        if (!blank(search.getEducationLevel()) && !contains(card.getEducationLevel(), search.getEducationLevel())) return false;
        if (!blank(search.getCity()) && !contains(card.getCity(), search.getCity())) return false;
        if (!blank(search.getMajor()) && !contains(card.getMajor(), search.getMajor())) return false;
        if (!blank(search.getStage()) && !search.getStage().equals(card.getLatestStageCode())) return false;
        return true;
    }

    private JobMatchResultVO matchResult(TbJob job, TbResumeBasicinfo resume) {
        JobMatchResultVO vo = new JobMatchResultVO();
        int totalWeight = 0;
        int score = 0;
        score += scoreField(vo, "技能", 40, resume.getPersonalAdvantage(), job.getJobDesc(), true); totalWeight += available(resume.getPersonalAdvantage(), job.getJobDesc()) ? 40 : 0;
        score += scoreField(vo, "学历", 15, resume.getEducationLevel(), job.getJobDesc(), false); totalWeight += available(resume.getEducationLevel(), job.getJobDesc()) ? 15 : 0;
        score += scoreField(vo, "专业", 15, resume.getEducationMajor(), job.getJobName() + " " + job.getJobDesc(), false); totalWeight += available(resume.getEducationMajor(), job.getJobName(), job.getJobDesc()) ? 15 : 0;
        score += scoreField(vo, "工作经验", 15, resume.getJobExperience(), job.getJobDesc(), false); totalWeight += available(resume.getJobExperience(), job.getJobDesc()) ? 15 : 0;
        score += scoreField(vo, "城市", 10, firstNonBlank(resume.getCurrentLoc(), resume.getResidentLoc()), job.getJobArea(), false); totalWeight += available(firstNonBlank(resume.getCurrentLoc(), resume.getResidentLoc()), job.getJobArea()) ? 10 : 0;
        score += scoreField(vo, "薪资", 5, resume.getJobIntension(), job.getJobSalary(), false); totalWeight += available(resume.getJobIntension(), job.getJobSalary()) ? 5 : 0;
        vo.setScore(totalWeight == 0 ? 0 : Math.min(100, Math.round(score * 100f / totalWeight)));
        return vo;
    }

    private int scoreField(JobMatchResultVO vo, String label, int weight, String a, String b, boolean tokenMode) {
        if (!available(a, b)) {
            vo.getMissing().add(label + "信息不足");
            return 0;
        }
        boolean matched = tokenMode ? tokenMatch(a, b) : containsEither(a, b);
        if (matched) {
            vo.getMatched().add(label + "匹配");
            return weight;
        }
        vo.getUnmatched().add(label + "暂未匹配");
        return 0;
    }

    private boolean tokenMatch(String resumeText, String jobText) {
        String lower = value(jobText).toLowerCase(Locale.ROOT);
        for (String token : value(resumeText).split("[,，、;；\\s]+")) {
            if (token.length() >= 2 && lower.contains(token.toLowerCase(Locale.ROOT))) return true;
        }
        return false;
    }

    private boolean containsEither(String a, String b) {
        String left = value(a).toLowerCase(Locale.ROOT);
        String right = value(b).toLowerCase(Locale.ROOT);
        return left.length() >= 2 && right.contains(left) || right.length() >= 2 && left.contains(right);
    }

    private Set<Integer> poolCandidateIds(Integer companyId, Long poolId) {
        if (poolId == null) return Set.of();
        requirePool(companyId, poolId);
        return poolCandidateService.list(Wrappers.<CompanyTalentPoolCandidate>lambdaQuery()
                        .eq(CompanyTalentPoolCandidate::getPoolId, poolId)
                        .eq(CompanyTalentPoolCandidate::getDeleted, 0))
                .stream().map(CompanyTalentPoolCandidate::getCandidateId).collect(Collectors.toSet());
    }

    private Set<Integer> tagCandidateIds(Integer companyId, Long tagId) {
        if (tagId == null) return Set.of();
        requireTag(companyId, tagId);
        return tagRelationService.list(Wrappers.<CompanyCandidateTagRelation>lambdaQuery()
                        .eq(CompanyCandidateTagRelation::getCompanyId, companyId)
                        .eq(CompanyCandidateTagRelation::getTagId, tagId)
                        .eq(CompanyCandidateTagRelation::getDeleted, 0))
                .stream().map(CompanyCandidateTagRelation::getCandidateId).collect(Collectors.toSet());
    }

    private TbJobapply requireCompanyCandidate(Integer companyId, Integer candidateId, Integer applicationId) {
        if (candidateId == null) throw new IllegalArgumentException("候选人不能为空");
        List<TbJob> jobs = jobService.list(Wrappers.<TbJob>lambdaQuery().eq(TbJob::getCompanyId, companyId));
        List<Integer> jobIds = jobs.stream().map(TbJob::getJobId).toList();
        if (jobIds.isEmpty()) throw new IllegalArgumentException("当前企业没有可关联职位");
        var wrapper = Wrappers.<TbJobapply>lambdaQuery().eq(TbJobapply::getApplicantId, candidateId).in(TbJobapply::getJobId, jobIds);
        if (applicationId != null) wrapper.eq(TbJobapply::getApplyId, applicationId);
        TbJobapply apply = jobapplyService.list(wrapper.orderByDesc(TbJobapply::getApplyDate)).stream().findFirst().orElse(null);
        if (apply == null) throw new IllegalArgumentException("该候选人与当前企业没有合法招聘关系");
        return apply;
    }

    private TbJob requireCompanyJob(Integer companyId, Integer jobId) {
        TbJob job = jobId == null ? null : jobService.getById(jobId);
        if (job == null || !companyId.equals(job.getCompanyId())) {
            throw new IllegalArgumentException("职位不存在或不属于当前企业");
        }
        if (!Integer.valueOf(0).equals(job.getJobState())) {
            throw new IllegalArgumentException("只能邀请投递开放职位");
        }
        return job;
    }

    private CompanyTalentPool requirePool(Integer companyId, Long poolId) {
        CompanyTalentPool pool = poolId == null ? null : poolService.getById(poolId);
        if (pool == null || !companyId.equals(pool.getCompanyId()) || !Integer.valueOf(0).equals(pool.getDeleted())) {
            throw new IllegalArgumentException("人才库不存在或无权访问");
        }
        return pool;
    }

    private CompanyCandidateTag requireTag(Integer companyId, Long tagId) {
        CompanyCandidateTag tag = tagId == null ? null : tagService.getById(tagId);
        if (tag == null || !companyId.equals(tag.getCompanyId()) || !Integer.valueOf(0).equals(tag.getDeleted())) {
            throw new IllegalArgumentException("标签不存在或无权访问");
        }
        return tag;
    }

    private CompanyJobInvitation requireInvitation(Integer candidateId, Long invitationId) {
        CompanyJobInvitation invitation = invitationId == null ? null : invitationService.getById(invitationId);
        if (invitation == null || !candidateId.equals(invitation.getCandidateId())) {
            throw new IllegalArgumentException("邀请不存在或无权访问");
        }
        return invitation;
    }

    private void addActivity(Integer companyId, TbJobapply apply, Integer userId, String type, String content) {
        RecruitmentActivity activity = new RecruitmentActivity();
        activity.setApplyId(apply.getApplyId());
        activity.setApplicantId(apply.getApplicantId());
        activity.setJobId(apply.getJobId());
        activity.setCompanyId(companyId);
        activity.setActorUserId(userId);
        activity.setActivityType(type);
        activity.setContent(limit(content, 1000));
        activity.setCreatedAt(new Date());
        activityService.save(activity);
    }

    private TalentPoolVO poolVo(CompanyTalentPool pool, long count) {
        TalentPoolVO vo = new TalentPoolVO();
        vo.setId(pool.getId());
        vo.setName(pool.getName());
        vo.setDescription(pool.getDescription());
        vo.setPoolType(pool.getPoolType());
        vo.setCandidateCount(count);
        return vo;
    }

    private CandidateTagVO tagVo(CompanyCandidateTag tag) {
        CandidateTagVO vo = new CandidateTagVO();
        vo.setId(tag.getId());
        vo.setName(tag.getName());
        vo.setColor(tag.getColor());
        return vo;
    }

    private SavedSearchVO savedSearchVo(CompanyCandidateSavedSearch saved) {
        SavedSearchVO vo = new SavedSearchVO();
        vo.setId(saved.getId());
        vo.setName(saved.getName());
        try {
            CandidateSearchDTO dto = objectMapper.readValue(saved.getSearchConditions(), CandidateSearchDTO.class);
            vo.setQueryString(queryString(dto));
        } catch (Exception e) {
            vo.setQueryString("");
        }
        return vo;
    }

    private String queryString(CandidateSearchDTO dto) {
        List<String> parts = new ArrayList<>();
        add(parts, "poolId", dto.getPoolId());
        add(parts, "keyword", dto.getKeyword());
        add(parts, "educationLevel", dto.getEducationLevel());
        add(parts, "city", dto.getCity());
        add(parts, "major", dto.getMajor());
        add(parts, "tagId", dto.getTagId());
        add(parts, "stage", dto.getStage());
        return String.join("&", parts);
    }

    private void add(List<String> parts, String key, Object value) {
        if (value == null || blank(String.valueOf(value))) return;
        parts.add(key + "=" + URLEncoder.encode(String.valueOf(value), StandardCharsets.UTF_8));
    }

    private RecruitmentStage stageOf(TbJobapply apply) {
        if (apply.getRecruitmentStage() != null && !apply.getRecruitmentStage().isBlank()) {
            return RecruitmentStage.fromCode(apply.getRecruitmentStage());
        }
        return RecruitmentStage.fromLegacyState(apply.getApplyState());
    }

    private boolean containsAny(TalentCandidateCardVO card, String keyword) {
        if (blank(keyword)) return true;
        String joined = String.join(" ", value(card.getName()), value(card.getEmail()), value(card.getTelephone()),
                value(card.getSchool()), value(card.getMajor()), value(card.getCity()), value(card.getLatestJobName()),
                value(card.getAdvantage()));
        return contains(joined, keyword);
    }

    private boolean contains(String source, String needle) {
        return value(source).toLowerCase(Locale.ROOT).contains(value(needle).toLowerCase(Locale.ROOT));
    }

    private boolean available(String... values) {
        if (values == null || values.length == 0) return false;
        for (String value : values) {
            if (blank(value)) return false;
        }
        return true;
    }

    private void requireCompany(Integer companyId) {
        if (companyId == null || companyId <= 0) throw new IllegalArgumentException("当前账号未绑定企业");
    }

    private String required(String value, String message, int max) {
        if (blank(value)) throw new IllegalArgumentException(message);
        return limit(value, max);
    }

    private String limit(String value, int max) {
        if (blank(value)) return null;
        String trimmed = value.trim();
        return trimmed.length() > max ? trimmed.substring(0, max) : trimmed;
    }

    private boolean blank(String value) {
        return value == null || value.isBlank();
    }

    private String value(String value) {
        return value == null ? "" : value;
    }

    private String firstNonBlank(String a, String b) {
        return blank(a) ? value(b) : a;
    }

    private record TalentData(Map<Integer, TbJobapply> latestApplications,
                              Map<Integer, TbJob> jobs,
                              Map<Integer, TbApplicant> applicants,
                              Map<Integer, TbResumeBasicinfo> resumes,
                              Map<Integer, List<CompanyCandidateTagRelation>> tagRelations,
                              Map<Long, CompanyCandidateTag> tags,
                              Map<Integer, List<CompanyTalentPoolCandidate>> poolRelations,
                              Map<Long, CompanyTalentPool> pools) {
    }
}
