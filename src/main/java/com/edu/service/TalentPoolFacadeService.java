package com.edu.service;

import com.edu.dto.admin.CandidateSearchDTO;
import com.edu.entity.CompanyJobInvitation;
import com.edu.vo.CandidateTagVO;
import com.edu.vo.JobMatchResultVO;
import com.edu.vo.SavedSearchVO;
import com.edu.vo.TalentCandidateCardVO;
import com.edu.vo.TalentPoolPageVO;
import com.edu.vo.TalentPoolVO;
import java.util.List;

public interface TalentPoolFacadeService {
    List<TalentPoolVO> pools(Integer companyId);
    List<CandidateTagVO> tags(Integer companyId);
    List<SavedSearchVO> savedSearches(Integer companyId, Integer userId);
    TalentPoolPageVO candidates(Integer companyId, CandidateSearchDTO search, Integer matchJobId);
    void createPool(Integer companyId, Integer userId, String name, String description, String poolType);
    void deletePool(Integer companyId, Long poolId);
    void addCandidateToPool(Integer companyId, Integer userId, Long poolId, Integer candidateId, Integer applicationId, String remark);
    void removeCandidateFromPool(Integer companyId, Integer userId, Long poolId, Integer candidateId);
    void saveCandidateRemark(Integer companyId, Long poolId, Integer candidateId, String remark);
    void createTag(Integer companyId, Integer userId, String name, String color);
    void deleteTag(Integer companyId, Long tagId);
    void assignTag(Integer companyId, Integer userId, Integer candidateId, Integer applicationId, Long tagId);
    void removeTag(Integer companyId, Integer userId, Integer candidateId, Long tagId);
    void saveSearch(Integer companyId, Integer userId, String name, CandidateSearchDTO search);
    void deleteSavedSearch(Integer companyId, Integer userId, Long id);
    void inviteCandidate(Integer companyId, Integer userId, Integer candidateId, Integer jobId, String content);
    List<CompanyJobInvitation> invitationsForCandidate(Integer candidateId);
    void acceptInvitation(Integer candidateId, Long invitationId);
    void declineInvitation(Integer candidateId, Long invitationId);
    JobMatchResultVO match(Integer companyId, Integer candidateId, Integer jobId);
}
