package com.example.demo.service;

import com.example.demo.dto.*;
import com.example.demo.exception.BusinessException;
import com.example.demo.model.AdoptionApplication;
import com.example.demo.model.Pet;
import com.example.demo.model.enums.PetStatus;
import com.example.demo.repository.AdoptionApplicationRepository;
import com.example.demo.repository.PetRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AdoptionServiceImpl implements AdoptionService {

    @Autowired
    private AdoptionApplicationRepository applicationRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ApplicationEventPublisher eventPublisher;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long apply(AdoptionApplyRequest request, Long userId) {
        Long petId = request.getPetId();

        // 1. 检查宠物
        Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new BusinessException("宠物不存在"));


//        if (pet.getStatus().getCode() != 1) {
//            throw new BusinessException("该宠物不可领养");
//        }

//        if (pet.getOwnerId().equals(userId)) {
//            throw new BusinessException("不能领养自己的宠物");
//        }

        // 2. 检查是否已申请（使用 Repository 方法）
        if (applicationRepository.existsByPetAndUser(petId, userId)) {
            throw new BusinessException("您已申请领养该宠物，请勿重复申请");
        }

        // 3. 创建申请
        AdoptionApplication application = new AdoptionApplication();
        BeanUtils.copyProperties(request, application);
        application.setApplicantId(userId);
        application.setStatus(0);
        application.setDeleted(0);

        applicationRepository.save(application);

        // 4. 发送事件
        eventPublisher.publishEvent(new AdoptionAppliedEvent(this, application));

        return application.getApplicantId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void review(AdoptionReviewRequest request, Long handlerId) {
        AdoptionApplication application = applicationRepository.findById(request.getApplicationId())
                .orElseThrow(() -> new BusinessException("申请不存在"));

        if (application.getStatus() != 0) {
            throw new BusinessException("该申请已处理");
        }

        // 更新申请
        application.setStatus(request.getStatus());
        application.setRemark(request.getRemark());
//        application.setHandlerId(handlerId);
//        application.setHandleTime(LocalDateTime.now());

        applicationRepository.save(application);

        // 如果通过，更新宠物并拒绝其他申请
        if (request.getStatus() == 1) {
            Pet pet = petRepository.findById(application.getPetId()).orElseThrow();
            pet.setStatus(PetStatus.ADOPTED); // 已领养
            petRepository.save(pet);

            // 使用 Repository 批量更新
            applicationRepository.rejectOtherApplications(
                    application.getPetId(),
                    application.getApplicantId(),
                    handlerId,
                    LocalDateTime.now()
            );
        }

        eventPublisher.publishEvent(new AdoptionReviewedEvent(this, application));
    }

    @Override
    @Transactional
    public void cancel(Long applicationId, Long userId) {
        // 使用自定义更新语句，返回影响行数
        int updated = applicationRepository.cancelApplication(applicationId, userId);

        if (updated == 0) {
            throw new BusinessException("申请不存在或无法取消");
        }
    }

//    @Override
//    public PageResult<AdoptionApplicationVO> listMyApplications(Long userId, int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
//
//        Page<AdoptionApplication> pageResult = applicationRepository.findByApplicantId(userId, pageable);
//
//        List<AdoptionApplicationVO> voList = pageResult.getContent().stream()
//                .map(this::convertToVO)
//                .collect(Collectors.toList());
//
//        // ✅ 使用自定义 PageResult，明确指定泛型类型
//        return new PageResult<>(pageResult.getTotalElements(), voList);
//    }
//
//    @Override
//    public PageResult<AdoptionApplicationVO> listPendingApplications(int page, int size) {
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createTime").ascending());
//
//        Page<AdoptionApplication> pageResult =
//                applicationRepository.findByStatusOrderByCreateTimeAsc(0, pageable);
//
//        List<AdoptionApplicationVO> voList = pageResult.getContent().stream()
//                .map(this::convertToVO)
//                .collect(Collectors.toList());
//
//        // ✅ 明确指定泛型
//        return new PageResult<AdoptionApplicationVO>(pageResult.getTotalElements(), voList);
//    }

//    /**
//     * 使用 Specification 动态查询
//     */
//    public PageResult<AdoptionApplicationVO> searchApplications(
//            Long applicantId,
//            Integer status,
//            LocalDate startDate,
//            LocalDate endDate,
//            int page,
//            int size) {
//
//        Pageable pageable = PageRequest.of(page - 1, size, Sort.by("createTime").descending());
//
//        // 构建 Specification
//        var spec = AdoptionApplicationSpec.withConditions(
//                applicantId,
//                null,  // petId
//                status,
//                startDate != null ? startDate.atStartOfDay() : null,
//                endDate != null ? endDate.atTime(LocalTime.MAX) : null
//        );
//
//        Page<AdoptionApplication> pageResult = applicationRepository.findAll(spec, pageable);
//
//        List<AdoptionApplicationVO> voList = pageResult.getContent().stream()
//                .map(this::convertToVO)
//                .collect(Collectors.toList());
//
//        return new PageResult<>(pageResult.getTotalElements(), voList);
//    }

    /**
     * 统计今日申请
     */
    public long getTodayApplicationCount() {
        LocalDateTime today = LocalDate.now().atStartOfDay();
        return applicationRepository.countTodayApplications(today);
    }

    private AdoptionApplicationVO convertToVO(AdoptionApplication app) {
        AdoptionApplicationVO vo = new AdoptionApplicationVO();
        BeanUtils.copyProperties(app, vo);
        vo.setStatusText(getStatusText(app.getStatus()));

        // 查询宠物信息
        petRepository.findById(app.getPetId()).ifPresent(pet -> {
            vo.setPetName(pet.getPetName());
            if (pet.getPrimaryPhoto() != null && !pet.getPrimaryPhoto().isEmpty()) {
                vo.setPetPhoto(pet.getPrimaryPhoto());
            }
        });

        return vo;
    }

    private String getStatusText(Integer status) {
        return switch (status) {
            case 0 -> "待审核";
            case 1 -> "审核通过";
            case 2 -> "审核拒绝";
            case 3 -> "已取消";
            default -> "未知";
        };
    }
}